
import {
  Component,
  ElementRef,
  ViewChild,
  AfterViewInit,
  OnDestroy,
  HostListener
} from '@angular/core';

import * as THREE from 'three';

import { MOCK_MAZE } from '../../../models/maze-data';

import { MazeBuilder } from './environment/maze_builder';
import { LightingManager } from './environment/lighting_manager';

import { PlayerController } from './player/player_controler';
import { KeyboardController } from './controls/keyboard_controller';

import { TorchBuilder } from './environment/torch_builder';
import { PillarBuilder } from './environment/pillar_builder';
import { SymbolBuilder } from './environment/symbol_builder';
import { AmphoraBuilder } from './environment/amphora-builder';
const current_maze = MOCK_MAZE;

@Component({
  selector: 'app-game-board',
  standalone: true,
  templateUrl: './game-board.component.html',
  styleUrl: './game-board.component.css'
})
export class GameBoardComponent implements AfterViewInit, OnDestroy {

  @ViewChild('rendererContainer')
  private rendererContainer!: ElementRef<HTMLDivElement>;

  @ViewChild('introVideo')
  private introVideo!: ElementRef<HTMLVideoElement>;


  private scene!: THREE.Scene;
  private camera!: THREE.PerspectiveCamera;
  private renderer!: THREE.WebGLRenderer;

  private clock = new THREE.Clock();

  private playerController!: PlayerController;
  private keyboardController!: KeyboardController;

  private animationId = 0;

  showStartScreen = true;
  showIntro = false;
  showMainMenu = false;
  gameStarted = false;
  ngAfterViewInit(): void {

    this.initScene();

    const mazeBuilder = new MazeBuilder(
      this.scene,
      current_maze
    );

    mazeBuilder.createMaze();
    // Alexandria decorations

    const amphoraBuilder = new AmphoraBuilder(
      this.scene,
      current_maze
    );
    amphoraBuilder.createAmphoras();



    const pillarBuilder = new PillarBuilder(
      this.scene,
      current_maze
    );

    pillarBuilder.createPillars();

    const torchBuilder = new TorchBuilder(
      this.scene,
      current_maze
    );

    torchBuilder.createTorches();

    const symbolBuilder = new SymbolBuilder(
      this.scene,
      current_maze
    );

    symbolBuilder.createSymbols();


    const lightingManager = new LightingManager(
      this.scene
    );

    lightingManager.setup();

    this.playerController = new PlayerController(
      this.scene,
      current_maze
    );

    this.keyboardController = new KeyboardController(
      this.playerController
    );

    this.playerController.createPlayer();

    this.animate();
  }

  private initScene(): void {

    // 1. Create the Scene
    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color(0x151b2b);

    // 2. Create the Camera
    const container = this.rendererContainer.nativeElement;

    const width = container.clientWidth;
    const height = container.clientHeight;

    this.camera = new THREE.PerspectiveCamera(
      60,
      width / height,
      0.1,
      1000
    );

    const mazeSize = current_maze.length * 2;

    this.camera.position.set(
      mazeSize / 2,
      mazeSize * 0.9,
      mazeSize * 1.1
    );

    this.camera.lookAt(
      mazeSize / 2,
      0,
      mazeSize / 2
    );

    // 3. Create the Renderer
    this.renderer = new THREE.WebGLRenderer({
      antialias: true
    });

    this.renderer.setSize(width, height);

    this.renderer.setPixelRatio(
      Math.min(window.devicePixelRatio, 2)
    );

    this.rendererContainer.nativeElement.appendChild(
      this.renderer.domElement
    );

    this.renderer.shadowMap.enabled = true;
    this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  }

  private animate = (): void => {

    this.animationId = requestAnimationFrame(this.animate);

    const delta = this.clock.getDelta();

    this.playerController?.update(delta);

    // Render scene
    this.renderer.render(
      this.scene,
      this.camera
    );
  };

  @HostListener('window:keydown', ['$event'])
  onKeyDown(event: KeyboardEvent): void {

    // Space skips the intro
    if (event.code === 'Space' && this.showIntro) {
      event.preventDefault();
      this.skipIntro();
      return;
    }

    // Normal game keyboard controls
    if (this.gameStarted) {
      this.keyboardController?.onKeyDown(event);
    }
  }

  @HostListener('window:keyup', ['$event'])
  onKeyUp(event: KeyboardEvent): void {

    this.keyboardController?.onKeyUp(event);
  }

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

  onIntroEnded(): void {
    this.finishIntro();
  }

  skipIntro(): void {
    this.finishIntro();
  }

  private finishIntro(): void {
    const video = this.introVideo.nativeElement;

    video.pause();

    this.showIntro = false;
    this.showMainMenu = true;
  }
  onVideoReady(): void {
    console.log('Intro video is ready');
  }

  onVideoError(event: Event): void {
    const video = event.target as HTMLVideoElement;
    console.error('Video error:', video.error);
  }
  startGame(): void {
    this.showMainMenu = false;
    this.gameStarted = true;
  }
  onEnter(): void {
    this.showStartScreen = false;
    this.showIntro = true;

    const video = this.introVideo.nativeElement;

    video.currentTime = 0;
    video.muted = false;
    video.volume = 1;

    video.play().catch(error => {
      console.error('Video playback failed:', error);
    });
  }
  ngOnDestroy(): void {

    cancelAnimationFrame(this.animationId);

    this.renderer?.dispose();
  }
}
