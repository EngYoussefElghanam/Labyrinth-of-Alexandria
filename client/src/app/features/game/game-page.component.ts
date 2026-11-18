import { Component } from '@angular/core';
import { GameBoardComponent } from './game-board/game-board.component';
import { HudComponent } from './hud/hud.component';

@Component({
  selector: 'app-game-page',
  standalone: true,
  imports: [GameBoardComponent, HudComponent],
  templateUrl: './game-page.component.html',
})
export class GamePageComponent {
  // TODO: connect controller, board view, and HUD view.
}
