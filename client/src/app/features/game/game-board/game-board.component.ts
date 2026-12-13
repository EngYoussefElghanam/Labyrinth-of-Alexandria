
import {
  Component,
  ElementRef,
  ViewChild,
  AfterViewInit,
  OnDestroy,
  HostListener,
  Input,
  inject,
  Output, EventEmitter
} from '@angular/core';

import * as THREE from 'three';
import { GameControllerService } from '../../../services/game-controller-service';
import { HudStoreService } from '../../../services/hud-store-service';
import { GameSessionService } from '../../../services/game-session-service';
import { CameraController } from './camera_controller';
import { MazeBuilder } from './environment/maze_builder';
import { LightingManager } from './environment/lighting_manager';
import { EnemyDefeat, MoveDirection, PositionDto } from '../../../models/game.models';
import { EntityRenderer } from './environment/entity_renderer';
import {
  AlexandriaEnvironmentBuilder
} from './environment/alexandria_environment_builder';

import { PlayerController } from './player/player_controler';
import { KeyboardController } from './controls/keyboard_controller';

import { TorchBuilder } from './environment/torch_builder';
import { PillarBuilder } from './environment/pillar_builder';
import { SymbolBuilder } from './environment/symbol_builder';
import { AmphoraBuilder } from './environment/amphora-builder';


@Component({
  selector: 'app-game-board',
  standalone: true,
  templateUrl: './game-board.component.html',
  styleUrl: './game-board.component.css'
})
export class GameBoardComponent implements AfterViewInit, OnDestroy {

  @Input() modelPath = '/models/hero1.glb';
  private fightSoundEnabled = true;

  @Input() set soundEnabled(enabled: boolean) {
    this.fightSoundEnabled = enabled;
    this.entities?.setFightAudioAllowed(enabled && !this.gameController.isPaused());
  }


  /** Emitted once the hero stops walking after the server ended the game. */
  @Output() gameFinished = new EventEmitter<'WON' | 'LOST'>();

  private finishedEmitted = false;
  private finishTimer?: ReturnType<typeof setTimeout>;

  @ViewChild('rendererContainer')
  private rendererContainer!: ElementRef<HTMLDivElement>;

  private scene!: THREE.Scene;
  private camera!: THREE.PerspectiveCamera;
  private renderer!: THREE.WebGLRenderer;
  private cameraController!: CameraController;
  private clock = new THREE.Clock();
  private gameController = inject(GameControllerService);
  private hudStore = inject(HudStoreService);
  private session = inject(GameSessionService);

  private wasPaused = false;
  private timerAccumulator = 0;
  private playerController!: PlayerController;
  private keyboardController!: KeyboardController;

  private environmentBuilder!: AlexandriaEnvironmentBuilder;
  private torchBuilder!: TorchBuilder;
  private entities!: EntityRenderer;

  private animationId = 0;
  private mazeGroup!: THREE.Group;
  private mazeBuilder?: MazeBuilder;
  ngAfterViewInit(): void {
    const state = this.session.state();

    // The server game must exist before the board is created.
    if (!this.session.layout() || !state) {
      console.error('Game board opened without an active server game.');
      return;
    }

    // 1 = wall, 0 = walkable, built from the server maze layout.
    const current_maze = this.session.wallGrid();
    this.initScene();

    // Create the maze group once
    this.mazeGroup = new THREE.Group();
    this.mazeGroup.position.z = 6;

    this.scene.add(this.mazeGroup);

    // Keep static geometry and moving models in separate groups under the same origin.
    const staticGroup = new THREE.Group();
    staticGroup.name = 'maze-static';
    const dynamicGroup = new THREE.Group();
    dynamicGroup.name = 'maze-entities';
    this.mazeGroup.add(staticGroup, dynamicGroup);

    this.mazeBuilder = new MazeBuilder(staticGroup, current_maze);
    this.mazeBuilder.createMaze();

    // Alexandria environment
    this.environmentBuilder =
      new AlexandriaEnvironmentBuilder(
        this.scene,
        current_maze
      );

    this.environmentBuilder.createEnvironment();

    // Amphoras
    const amphoraBuilder = new AmphoraBuilder(
      staticGroup,
      current_maze
    );

    amphoraBuilder.createAmphoras();

    // Pillars
    const pillarBuilder = new PillarBuilder(
      staticGroup,
      current_maze
    );

    pillarBuilder.createPillars();

    // Torches
    this.torchBuilder = new TorchBuilder(
      this.mazeGroup,
      current_maze
    );

    this.torchBuilder.createTorches();

    // Symbols
    const symbolBuilder = new SymbolBuilder(
      staticGroup,
      current_maze
    );

    symbolBuilder.createSymbols();

    // Lighting
    const lightingManager = new LightingManager(
      this.scene
    );

    lightingManager.setup();

    // Player
    this.playerController = new PlayerController(
      dynamicGroup,
      current_maze,
      this.modelPath,
      state.heroPosition.y,
      state.heroPosition.x
    );

    this.playerController.moveHandler = (direction) => this.handleMove(direction);

    this.playerController.onArrived = () => this.checkFinished();

    // Enemies, gems and special cells (exit, well, loophole, entrance)
    this.entities = new EntityRenderer(dynamicGroup, this.session.layout()!, staticGroup);
    this.entities.setFightAudioAllowed(this.fightSoundEnabled && !this.gameController.isPaused());
    this.entities.init(this.modelPath);
    this.playerController.canRequestMove = () => this.entities.readyForMoves;
    this.entities.sync(state, true);
    this.playerController.onDeathProgress = progress => this.entities.animateDefeat(progress);
    this.playerController.onDeathFinished = () => this.entities.finishDefeat();
    this.playerController.onFightStart = (forward, heroModelPath, allowLegacyFight) =>
      this.entities.startFight(forward, heroModelPath, allowLegacyFight);

    // camera controller
    this.cameraController = new CameraController(
      this.camera,
      this.mazeGroup,
      this.playerController,
      current_maze.length,
      current_maze[0].length
    );


    this.keyboardController = new KeyboardController(
      this.playerController,
      this.camera,
      () => this.cameraController.currentMode
    );

    this.playerController.createPlayer();

    this.animate();
  }
  private checkFinished(): void {

    const status = this.session.status();

    if (status === 'IN_PROGRESS' || this.finishedEmitted || this.playerController.busy) return;

    this.finishedEmitted = true;

    // Loss cinematic begins as soon as the death animation finishes.
    // Keep the brief victory pause so the exit step is visible.
    this.finishTimer = setTimeout(() => this.gameFinished.emit(status), status === 'LOST' ? 0 : 600);
  }

  /** Re-aligns the scene with the server state after a restart. */
  resync(): void {

    const state = this.session.state();

    if (!state) return;

    clearTimeout(this.finishTimer);
    this.finishedEmitted = false;
    this.timerAccumulator = 0;
    this.keyboardController?.clearInput();
    this.playerController.reset(state.heroPosition.y, state.heroPosition.x);
    this.entities.sync(state, true);
  }


  // =====================================
  // INITIALIZE SCENE
  // =====================================
  // camera controller
  nextCameraMode(): void {
    this.cameraController?.nextMode();
  }
  private initScene(): void {

    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color(0x151b2b);

    const container = this.rendererContainer.nativeElement;

    const width = container.clientWidth;
    const height = container.clientHeight;

    this.camera = new THREE.PerspectiveCamera(
      50,
      width / height,
      0.1,
      1000
    );

    this.renderer = new THREE.WebGLRenderer({
      antialias: true
    });

    this.renderer.setSize(width, height);
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));

    this.rendererContainer.nativeElement.appendChild(
      this.renderer.domElement
    );

    this.renderer.shadowMap.enabled = true;
    this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  }
  // =====================================
  // ANIMATION LOOP
  // =====================================


  private animate = (): void => {

    this.animationId = requestAnimationFrame(this.animate);

    const delta = this.clock.getDelta();

    const paused = this.gameController.isPaused();
    this.entities?.setFightAudioAllowed(this.fightSoundEnabled && !paused);

    if (paused) {

      // Execute pause logic only once.
      if (!this.wasPaused) {

        this.keyboardController?.clearInput();

        this.playerController?.pause();

        this.wasPaused = true;
      }

    } else {

      this.wasPaused = false;

      // Advance the shared fight mixer before checking its completion in
      // the player controller. A newly started fight starts at time zero.
      this.entities?.update(delta);
      this.playerController?.update(delta);

      // Update environment animations.
      this.torchBuilder?.update(delta);

      this.environmentBuilder?.update(delta);

      // Update game timer.
      this.timerAccumulator += delta;

      if (this.timerAccumulator >= 1 && this.session.status() === 'IN_PROGRESS') {

        const elapsedSeconds = Math.floor(this.timerAccumulator);

        this.timerAccumulator -= elapsedSeconds;

        this.hudStore.update({
          timeSpent:
            this.hudStore.state().timeSpent + elapsedSeconds
        });
      }
    }

    // Apply camera visibility before rendering, even when paused.
    this.cameraController?.update(delta);

    // Keep rendering even while paused.
    this.renderer.render(
      this.scene,
      this.camera
    );

  };
  /** Sends one move to the server and returns its authoritative destination. */
  private async handleMove(direction: MoveDirection): Promise<{
    accepted: boolean;
    row: number;
    col: number;
    finalRow: number;
    finalCol: number;
    collisionPosition?: PositionDto;
    terminal: boolean;
  } | null> {

    const result = await this.session.move(direction);

    if (!result) return null;

    // Update HUD from the authoritative backend response.
    this.hudStore.applyMoveResult(result);

    const hero = result.state.heroPosition;
    const moved = result.events.find(e => e.type === 'HeroMoved');
    const to = (moved?.data['to'] as PositionDto | undefined) ?? hero;

    const gameState = this.session.state();
    const defeat = result.events.find(e => e.type === 'EnemyDefeated');
    const collision = defeat?.data as unknown as EnemyDefeat | undefined;
    const lifeLost = result.events.some(e => e.type === 'LifeLost');
    const teleported = result.events.find(e => e.type === 'TeleportedThroughLoophole');
    const landing = (teleported?.data['to'] as PositionDto | undefined) ?? to;
    // Wells also trigger the death path, without an enemy fight.
    const deathPosition = collision?.collisionPosition ?? (lifeLost ? landing : undefined);
    if (deathPosition) this.keyboardController.clearInput();
    if (gameState) {
      if (collision) {
        this.entities.syncDefeat(gameState, collision);
      } else {
        this.entities.sync(gameState);
      }
    }
    return {
      accepted: result.accepted,
      row: to.y,
      col: to.x,
      finalRow: hero.y,
      finalCol: hero.x,
      collisionPosition: deathPosition,
      terminal: result.state.status !== 'IN_PROGRESS'
    };
  }

  // =====================================
  // KEYBOARD
  // =====================================

  @HostListener('window:keydown', ['$event'])
  onKeyDown(event: KeyboardEvent): void {

    if (this.gameController.isPaused() || this.session.status() !== 'IN_PROGRESS') return;
    this.keyboardController?.onKeyDown(event);
  }

  @HostListener('window:keyup', ['$event'])
  onKeyUp(event: KeyboardEvent): void {

    if (this.gameController.isPaused()) return;

    this.keyboardController?.onKeyUp(event);
  }

  // =====================================
  // RESIZE
  // =====================================

  @HostListener('window:resize')
  onWindowResize(): void {

    const container = this.rendererContainer.nativeElement;

    const width = container.clientWidth;
    const height = container.clientHeight;

    if (width === 0 || height === 0) return;

    this.camera.aspect = width / height;

    this.camera.updateProjectionMatrix();

    this.renderer.setPixelRatio(
      Math.min(window.devicePixelRatio, 2)
    );

    this.renderer.setSize(width, height);
  }

  // =====================================
  // DESTROY
  // =====================================

  ngOnDestroy(): void {

    clearTimeout(this.finishTimer);
    cancelAnimationFrame(this.animationId);

    this.mazeBuilder?.dispose();
    this.renderer?.dispose();
    this.entities?.dispose();
  }
}
