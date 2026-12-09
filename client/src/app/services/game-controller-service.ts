// - isPaused
// - pauseGame()
// - resumeGame()
// - restartGame()


import { Injectable, signal } from '@angular/core';

export type GameStatus = 'playing' | 'paused';

@Injectable({
  providedIn: 'root'
})
export class GameControllerService {

  readonly status = signal<GameStatus>('playing');

  readonly isPaused = () => this.status() === 'paused';

  pauseGame(): void {
    this.status.set('paused');
  }

  resumeGame(): void {
    this.status.set('playing');
  }

  restartGame(): void {
    this.status.set('playing');
  }
}

