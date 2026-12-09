
import { Component, Input, Output, EventEmitter } from '@angular/core';

export type GameResult = 'WON' | 'GAME_OVER';

export interface FinishStats {
  gemsCollected: number;
  timeSpent: number; // Seconds
  turns: number;
  livesRemaining: number;
}

@Component({
  selector: 'app-finish-screen',
  standalone: true,
  templateUrl: './finish-screen.html',
  styleUrl: './finish-screen.css'
})
export class FinishScreenComponent {

  @Input() result: GameResult = 'WON';

  @Input() stats: FinishStats = {
    gemsCollected: 0,
    timeSpent: 0,
    turns: 0,
    livesRemaining: 0
  };

  @Output() playAgain = new EventEmitter<void>();
  @Output() backToMenu = new EventEmitter<void>();

  get formattedTime(): string {
    const minutes = Math.floor(this.stats.timeSpent / 60);
    const seconds = this.stats.timeSpent % 60;

    return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
  }

  onPlayAgain(): void {
    this.playAgain.emit();
  }

  onBackToMenu(): void {
    this.backToMenu.emit();
  }
}
