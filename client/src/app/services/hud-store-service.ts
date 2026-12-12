import { Injectable, signal } from '@angular/core';
import { GameStateDto, HudDto, TurnResultDto } from '../models/game.models';
export interface HudState {
  gemsCollected: number;
  timeSpent: number;
  turns: number;
  livesRemaining: number;
  /** Server-side life cap (Hero.maxNumOfLives). */
  maxLives: number;
  position: {
    row: number;
    col: number;
  };
  level: 'EASY' | 'MEDIUM' | 'HARD';
  /** Bearing to the nearest exit: N, NE, E, SE, S, SW, W, NW or HERE. */
  compass: string;
}

@Injectable({
  providedIn: 'root'
})
export class HudStoreService {

  private readonly initialState: HudState = {
    gemsCollected: 0,
    timeSpent: 0,
    turns: 0,
    livesRemaining: 3,
    maxLives: 5,
    position: { row: 0, col: 0 },
    level: 'MEDIUM',
    compass: 'N'
  };

  readonly state = signal<HudState>({ ...this.initialState });

  update(patch: Partial<HudState>): void {
    this.state.update(current => ({
      ...current,
      ...patch
    }));
  }

  /** Copies the authoritative server state into the HUD. */
  applyGameState(game: GameStateDto): void {
    this.update({
      livesRemaining: game.lives,
      gemsCollected: game.gemsCollected,
      turns: game.turnCount,
      position: { row: game.heroPosition.y, col: game.heroPosition.x }
    });
  }

  /** Applies the server HUD projection (move response or initial HUD request). */
  applyHud(hud: HudDto): void {
    this.update({ compass: hud.compass });
  }

  /** Called when a game is created or restarted. */
  startNew(game: GameStateDto, level: 'EASY' | 'MEDIUM' | 'HARD'): void {
    this.state.set({ ...this.initialState, level });
    this.applyGameState(game);
  }

  reset(): void {
    this.state.set({ ...this.initialState });
  }

  applyMoveResult(result: TurnResultDto): void {
    if (!result.accepted) return;

    this.update({
      livesRemaining: result.state.lives,
      gemsCollected: result.state.gemsCollected,
      turns: result.state.turnCount,
      position: {
        row: result.state.heroPosition.y,
        col: result.state.heroPosition.x
      },
      compass: result.hud.compass
    });
  }
}