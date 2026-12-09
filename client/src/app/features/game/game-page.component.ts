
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

  private ambience = new Audio('/audio/labyrinth_ambience.ogg');
  soundEnabled = true;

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

    void this.playAmbience();
  }

  onResume(): void {
    this.gameController.resumeGame();

    if (this.soundEnabled) {
      void this.playAmbience();
    }
  }

  onMainMenu(): void {
    this.stopAmbience();
    this.gameController.resumeGame();
    this.hudStore.reset();
    this.currentScreen = 'menu';
  }
  private async playAmbience(): Promise<void> {
    if (!this.soundEnabled) {
      return;
    }

    this.ambience.loop = true;
    this.ambience.volume = 0.35;

    try {
      await this.ambience.play();
    } catch (error) {
      console.error('Could not play ambience:', error);
    }
  }

  private stopAmbience(): void {
    this.ambience.pause();
  }

  onSoundToggle(): void {
    this.soundEnabled = !this.soundEnabled;

    if (this.soundEnabled && this.currentScreen === 'game'
      && !this.gameController.isPaused()) {
      void this.playAmbience();
    } else {
      this.stopAmbience();
    }
  }
  ngOnDestroy(): void {
    this.ambience.pause();
    this.ambience.currentTime = 0;
  }
}
