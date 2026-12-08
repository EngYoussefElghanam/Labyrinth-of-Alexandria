
import { Component, EventEmitter, Output } from '@angular/core';

@Component({
  selector: 'app-pause-screen',
  standalone: true,
  imports: [],
  templateUrl: './pause-screen.html',
  styleUrl: './pause-screen.css'
})
export class PauseScreenComponent {

  @Output() resume = new EventEmitter<void>();
  @Output() restart = new EventEmitter<void>();
  @Output() mainMenu = new EventEmitter<void>();

  onResume(): void {
    this.resume.emit();
  }

  onRestart(): void {
    this.restart.emit();
  }

  onMainMenu(): void {
    this.mainMenu.emit();
  }
}
