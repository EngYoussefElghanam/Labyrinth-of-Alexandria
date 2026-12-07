
import {
  Component,
  ElementRef,
  ViewChild,
  AfterViewInit,
  OnDestroy,
  HostListener,
  Input
} from '@angular/core';

import * as THREE from 'three';

import { MOCK_MAZE } from '../../../models/maze-data';

import { MazeBuilder } from './environment/maze_builder';
import { LightingManager } from './environment/lighting_manager';

import {
  AlexandriaEnvironmentBuilder
} from './environment/alexandria_environment_builder';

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

  @Input() modelPath = '/models/hero1.glb';

  @ViewChild('rendererContainer')
  private rendererContainer!: ElementRef<HTMLDivElement>;

  private scene!: THREE.Scene;
  private camera!: THREE.PerspectiveCamera;
  private renderer!: THREE.WebGLRenderer;

  private clock = new THREE.Clock();

  private playerController!: PlayerController;
  private keyboardController!: KeyboardController;

  private environmentBuilder!: AlexandriaEnvironmentBuilder;
  private torchBuilder!: TorchBuilder;

  private animationId = 0;
  private mazeGroup!: THREE.Group;
  ngAfterViewInit(): void {

    this.initScene();

    // Create the maze group once
    this.mazeGroup = new THREE.Group();
    this.mazeGroup.position.z = 6;

    this.scene.add(this.mazeGroup);

    const mazeBuilder = new MazeBuilder(
      this.mazeGroup,
      current_maze
    );

    mazeBuilder.createMaze();

    // Alexandria environment
    this.environmentBuilder =
      new AlexandriaEnvironmentBuilder(
        this.scene,
        current_maze
      );

    this.environmentBuilder.createEnvironment();

    // Amphoras
    const amphoraBuilder = new AmphoraBuilder(
      this.mazeGroup,
      current_maze
    );

    amphoraBuilder.createAmphoras();

    // Pillars
    const pillarBuilder = new PillarBuilder(
      this.mazeGroup,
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
      this.mazeGroup,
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
      this.mazeGroup,
      current_maze,
      this.modelPath
    );

    this.keyboardController = new KeyboardController(
      this.playerController
    );

    this.playerController.createPlayer();

    this.animate();
  }

  // =====================================
  // INITIALIZE SCENE
  // =====================================

  private initScene(): void {

    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color(0x151b2b);

    const container = this.rendererContainer.nativeElement;

    const width = container.clientWidth;
    const height = container.clientHeight;

    const mazeSize = current_maze.length * 2;

    this.camera = new THREE.PerspectiveCamera(
      50,
      width / height,
      0.1,
      1000
    );

    // Camera target: center of the maze
    const target = new THREE.Vector3(
      mazeSize / 2,
      0,
      mazeSize / 2
    );

    // Camera position
    this.camera.position.set(
      target.x + mazeSize * 0.85,
      mazeSize * 1.15,
      target.z + mazeSize * 1.25
    );

    this.camera.lookAt(target);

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

    this.playerController?.update(delta);

    this.torchBuilder?.update(delta);

    this.environmentBuilder?.update(delta);

    this.renderer.render(
      this.scene,
      this.camera
    );
  };

  // =====================================
  // KEYBOARD
  // =====================================

  @HostListener('window:keydown', ['$event'])
  onKeyDown(event: KeyboardEvent): void {

    this.keyboardController?.onKeyDown(event);
  }

  @HostListener('window:keyup', ['$event'])
  onKeyUp(event: KeyboardEvent): void {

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

    cancelAnimationFrame(this.animationId);

    this.renderer?.dispose();
  }
}
