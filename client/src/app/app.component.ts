import { Component } from '@angular/core';
import { GamePageComponent } from './features/game/game-page.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [GamePageComponent],
  template: '<app-game-page />',
})
export class AppComponent {}
