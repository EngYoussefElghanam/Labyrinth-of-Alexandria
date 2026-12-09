
import { HudStoreService } from '../../../services/hud-store-service';
import { GameControllerService } from '../../../services/game-controller-service';
import { Component, inject, Output, EventEmitter, Input } from '@angular/core';
@Component({
  selector: 'app-hud',
  standalone: true,
  templateUrl: './hud.component.html',
  styleUrl: './hud.component.css'
})
export class HudComponent {

  readonly hudStore = inject(HudStoreService);
  readonly gameController = inject(GameControllerService);

  get formattedTime(): string {

    const totalSeconds = this.hudStore.state().timeSpent;

    const minutes = Math.floor(totalSeconds / 60);
    const seconds = totalSeconds % 60;

    return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
  }

  onPause(): void {
    this.gameController.pauseGame();
  }

  @Output() cameraChange = new EventEmitter<void>();

  onCameraChange(): void {
    this.cameraChange.emit();
  }

  @Output() soundToggle = new EventEmitter<void>();

  onSoundToggle(): void {
    this.soundToggle.emit();
  }
  @Input() soundEnabled = true;
}