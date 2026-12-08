
// - Lives
// - Turns
// - Gems
// - Time
// - Position
// - Level
import { Injectable, signal } from '@angular/core';

export interface HudState {
  gemsCollected: number;
  maxGems: number;

  timeSpent: number;

  turns: number;

  livesRemaining: number;
  maxLives: number;

  position: {
    row: number;
    col: number;
  };

  level: 'EASY' | 'MEDIUM' | 'HARD';

}

@Injectable({
  providedIn: 'root'
})
export class HudStoreService {

  private readonly initialState: HudState = {
    gemsCollected: 2,
    maxGems: 5,

    timeSpent: 0,

    turns: 12,

    livesRemaining: 3,
    maxLives: 3,

    position: {
      row: 3,
      col: 7
    },

    level: 'MEDIUM',

  };

  readonly state = signal<HudState>({ ...this.initialState });

  update(patch: Partial<HudState>): void {
    this.state.update(current => ({
      ...current,
      ...patch
    }));
  }



  reset(): void {
    this.state.set({ ...this.initialState });
  }
}
