import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { GameApiService } from './game-api-service';
import { HudStoreService } from './hud-store-service'
import {
    GameStateDto,
    GameStatus,
    MazeLayoutDto,
    MoveDirection,
    TurnResultDto,
    toWallGrid
} from '../models/game.models';

@Injectable({ providedIn: 'root' })
export class GameSessionService {
    private readonly api = inject(GameApiService);
    private readonly hud = inject(HudStoreService);
    private level: 'EASY' | 'MEDIUM' | 'HARD' = 'MEDIUM';
    readonly layout = signal<MazeLayoutDto | null>(null);
    readonly state = signal<GameStateDto | null>(null);
    readonly error = signal<string | null>(null);

    readonly wallGrid = computed(() => {
        const layout = this.layout();
        return layout ? toWallGrid(layout) : [];
    });

    readonly status = computed<GameStatus>(() => this.state()?.status ?? 'IN_PROGRESS');

    get gameId(): string | null {
        return this.state()?.id ?? null;
    }

    async start(mazeId: string, levelId: "EASY" | "MEDIUM" | "HARD"): Promise<boolean> {
        this.error.set(null);
        try {
            const [layout, game] = await Promise.all([
                firstValueFrom(this.api.getMaze(mazeId)),
                firstValueFrom(this.api.createGame(mazeId, levelId))
            ]);
            this.layout.set(layout);
            this.state.set(game);
            this.level = levelId;
            this.hud.startNew(game, levelId);
            await this.refreshHud();
            return true;
        } catch (e) {
            this.error.set(this.describeStartError(e));
            return false;
        }
    }

    private describeStartError(error: unknown): string {
        if (!(error instanceof HttpErrorResponse)) {
            return error instanceof Error ? error.message : 'Could not start the game.';
        }

        if (error.status === 0) {
            return 'Cannot reach the game server. Make sure the backend is running on port 8080.';
        }

        const body = error.error;
        if (typeof body === 'string' && body.trim()) {
            return `Server error (${error.status}): ${body}`;
        }
        if (body && typeof body === 'object') {
            const detail = body.message ?? body.error ?? body.detail;
            if (typeof detail === 'string' && detail.trim()) {
                return `Server error (${error.status}): ${detail}`;
            }
        }

        return `Server error (${error.status})${error.statusText ? `: ${error.statusText}` : '.'}`;
    }

    async move(direction: MoveDirection): Promise<TurnResultDto | null> {
        const id = this.gameId;
        if (!id || this.status() !== 'IN_PROGRESS') return null;
        try {
            const result = await firstValueFrom(this.api.move(id, direction));
            const previous = this.state();
            if (!previous || previous.id !== id) return null;
            const updated: GameStateDto = { ...previous, ...result.state };
            this.state.set(updated);
            this.hud.applyGameState(updated);
            this.hud.applyHud(result.hud);
            return result;
        } catch {
            return null;
        }
    }

    async restart(): Promise<void> {
        const id = this.gameId;
        if (!id) return;
        const game = await firstValueFrom(this.api.restart(id));
        this.state.set(game);
        this.hud.startNew(game, this.level);
        await this.refreshHud();
    }

    async discard(): Promise<void> {
        const id = this.gameId;
        this.state.set(null);
        this.layout.set(null);
        if (id) await firstValueFrom(this.api.deleteGame(id)).catch(() => { });
    }
    /** Fetches the compass bearing; HUD values were already set from the game state. */
    private async refreshHud(): Promise<void> {
        const id = this.gameId;
        if (!id) return;
        try {
            this.hud.applyHud(await firstValueFrom(this.api.getHud(id)));
        } catch {
            // The compass stays stale until the next turn.
        }
    }
}
