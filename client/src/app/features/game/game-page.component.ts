
import {
  Component,
  ViewChild,
  inject
} from '@angular/core';

import { StartScreenComponent } from './start-screen/start-screen';
import { IntroVideoComponent } from './intro-video/intro-video';
import { MainMenuComponent } from './main-menu/main-menu';

import { GameBoardComponent } from './game-board/game-board.component';
import { HudComponent } from './hud/hud.component';
import { PauseScreenComponent } from './pause-screen/pause-screen';
import { HudStoreService } from '../../services/hud-store-service';
import { GameControllerService } from '../../services/game-controller-service';

type GameScreen = 'start' | 'intro' | 'menu' | 'game';

@Component({
  selector: 'app-game-page',
  standalone: true,
  imports: [
    StartScreenComponent,
    IntroVideoComponent,
    MainMenuComponent,
    GameBoardComponent,
    HudComponent,
    PauseScreenComponent
  ],
  templateUrl: './game-page.component.html',
})
export class GamePageComponent {

  currentScreen: GameScreen = 'start';

  selectedCharacterPath = '/models/hero1.glb';

  gameController = inject(GameControllerService);
  hudStore = inject(HudStoreService);
  @ViewChild(IntroVideoComponent)
  private introVideo!: IntroVideoComponent;
  @ViewChild(GameBoardComponent)
  private gameBoard?: GameBoardComponent;

  onCameraChange(): void {
    this.gameBoard?.nextCameraMode();
  }
  onEnter(): void {
    this.currentScreen = 'intro';
    this.introVideo.play();
  }

  onIntroFinished(): void {
    this.currentScreen = 'menu';
  }

  onStartGame(modelPath: string): void {
    this.selectedCharacterPath = modelPath;

    this.gameController.resumeGame();

    this.currentScreen = 'game';
  }

  onResume(): void {
    this.gameController.resumeGame();
  }

  onMainMenu(): void {
    this.gameController.resumeGame();

    this.currentScreen = 'menu';
    this.hudStore.reset();

  }
}
