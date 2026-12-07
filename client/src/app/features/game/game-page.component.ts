import {
  Component,
  ViewChild
} from '@angular/core';

import { StartScreenComponent } from './start-screen/start-screen';
import { IntroVideoComponent } from './intro-video/intro-video';
import { MainMenuComponent } from './main-menu/main-menu';

import { GameBoardComponent } from './game-board/game-board.component';
import { HudComponent } from './hud/hud.component';

type GameScreen = 'start' | 'intro' | 'menu' | 'game';

@Component({
  selector: 'app-game-page',
  standalone: true,
  imports: [
    StartScreenComponent,
    IntroVideoComponent,
    MainMenuComponent,
    GameBoardComponent,
    HudComponent
  ],
  templateUrl: './game-page.component.html',
})
export class GamePageComponent {

  currentScreen: GameScreen = 'start';
  selectedCharacterPath = '/models/hero1.glb';
  @ViewChild(IntroVideoComponent)
  private introVideo!: IntroVideoComponent;

  onEnter(): void {
    this.currentScreen = 'intro';

    this.introVideo.play();
  }

  onIntroFinished(): void {
    this.currentScreen = 'menu';
  }

  onStartGame(modelPath: string): void {
    this.selectedCharacterPath = modelPath;
    this.currentScreen = 'game';
  }
}