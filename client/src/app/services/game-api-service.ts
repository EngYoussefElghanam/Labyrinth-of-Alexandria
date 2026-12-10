import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  GameStateDto,
  HudDto,
  MoveDirection,
  TurnResultDto,
  MazeLayoutDto,
  MazeSummaryDto
} from '../models/game.models';

@Injectable({ providedIn: 'root' })
export class GameApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api';

  createGame(mazeId: string, levelId: string): Observable<GameStateDto> {
    return this.http.post<GameStateDto>(`${this.base}/games`, { mazeId, levelId });
  }

  move(id: string, direction: MoveDirection): Observable<TurnResultDto> {
    return this.http.post<TurnResultDto>(`${this.base}/games/${id}/moves`, { direction });
  }

  getHud(id: string): Observable<HudDto> {
    return this.http.get<HudDto>(`${this.base}/games/${id}/hud`);
  }

  restart(id: string): Observable<GameStateDto> {
    return this.http.post<GameStateDto>(`${this.base}/games/${id}/restart`, {});
  }

  deleteGame(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/games/${id}`);
  }

  getMaze(mazeId: string): Observable<MazeLayoutDto> {
    return this.http.get<MazeLayoutDto>(`${this.base}/mazes/${encodeURIComponent(mazeId)}`);
  }

  listMazes(): Observable<MazeSummaryDto[]> {
    return this.http.get<MazeSummaryDto[]>(`${this.base}/mazes`);
  }
}