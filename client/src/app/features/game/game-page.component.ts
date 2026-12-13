
import {
  Component,
  ViewChild,
  inject,
  signal
} from '@angular/core';

import { GameSessionService } from '../../services/game-session-service';

import { StartScreenComponent } from './start-screen/start-screen';
import { IntroVideoComponent } from './intro-video/intro-video';
import { GameSelection, MainMenuComponent } from './main-menu/main-menu';
import { FinishScreenComponent, GameResult } from '../../finish-screen/finish-screen'; import { GameBoardComponent } from './game-board/game-board.component';
import { HudComponent } from './hud/hud.component';
import { PauseScreenComponent } from './pause-screen/pause-screen';
import { HudStoreService } from '../../services/hud-store-service';
import { GameControllerService } from '../../services/game-controller-service';
import { ResultVideoComponent } from '../../finish-screen/result-video';
type GameScreen = 'start' | 'intro' | 'menu' | 'game' | 'finish-video' | 'finish'; @Component({
  selector: 'app-game-page',
  standalone: true,
  imports: [
    StartScreenComponent,
    IntroVideoComponent,
    MainMenuComponent,
    GameBoardComponent,
    HudComponent,
    PauseScreenComponent,
    FinishScreenComponent,
    ResultVideoComponent


  ],
  templateUrl: './game-page.component.html',
})
export class GamePageComponent {

  private static readonly TEMPLE_FACTS = [
    'Alexandria was founded by Alexander the Great in 331 BCE.',
    'The Rosetta Stone carries the same decree in hieroglyphic, Demotic, and Greek scripts.',
    'The ancient Egyptian calendar used 12 months of 30 days, plus five extra days.',
    'The Lighthouse of Alexandria stood on the island of Pharos and was counted among the Seven Wonders.'
  ];

  readonly currentScreen = signal<GameScreen>('start');
  selectedCharacterPath = '/models/hero1.glb';
  /** True while the server game is being created. */
  readonly loading = signal(false);
  readonly loadingFact = signal(GamePageComponent.TEMPLE_FACTS[0]);
  private nextFactIndex = 0;

  readonly result = signal<GameResult>('WON');

  private ambience = new Audio('/audio/labyrinth_ambience.ogg');
  soundEnabled = true;

  gameController = inject(GameControllerService);
  hudStore = inject(HudStoreService);
  session = inject(GameSessionService);
  @ViewChild(IntroVideoComponent)
  private introVideo!: IntroVideoComponent;
  @ViewChild(GameBoardComponent)
  private gameBoard?: GameBoardComponent;

  onCameraChange(): void {
    this.gameBoard?.nextCameraMode();
  }
  onEnter(): void {
    this.currentScreen.set('intro');
    this.introVideo.play();
  }

  onIntroFinished(): void {
    this.currentScreen.set('menu');
  }

  async onStartGame(selection: GameSelection): Promise<void> {
    if (this.loading()) return;

    this.selectedCharacterPath = selection.modelPath;
    const facts = GamePageComponent.TEMPLE_FACTS;
    // Rotate facts in a predictable order instead of using randomness.
    this.loadingFact.set(facts[this.nextFactIndex]);
    this.nextFactIndex = (this.nextFactIndex + 1) % facts.length;
    this.loading.set(true);

    const loadingStartedAt = Date.now();
    let ok = false;
    try {
      ok = await this.session.start(selection.mazeId ?? 'karnak-the-sun-court', selection.levelId);
    } finally {
      // Keep the fact card readable even when the server responds immediately.
      const remaining = Math.max(0, 2200 - (Date.now() - loadingStartedAt));
      if (remaining > 0) await new Promise(resolve => setTimeout(resolve, remaining));
      this.loading.set(false);
    }

    // On failure the error message stays visible on the menu.
    if (!ok) return;

    this.gameController.resumeGame();
    this.currentScreen.set('game');

    void this.playAmbience();
  }

  async onRestart(): Promise<void> {
    await this.session.restart();

    this.gameController.resumeGame();
    this.currentScreen.set('game');

    // If the board still exists (restart from pause) re-align it with the new state.
    setTimeout(() => this.gameBoard?.resync());

    if (this.soundEnabled) void this.playAmbience();
  }

  onGameFinished(status: 'WON' | 'LOST'): void {
    this.result.set(status === 'WON' ? 'WON' : 'GAME_OVER');
    this.stopAmbience();

    // Play the win / game-over cinematic first; the stats screen follows it.
    this.currentScreen.set('finish-video');
  }

  onResultVideoFinished(): void {
    this.currentScreen.set('finish');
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
    void this.session.discard();
    this.currentScreen.set('menu');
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

    if (this.soundEnabled && this.currentScreen() === 'game'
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
