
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
})
export class GameBoardComponent implements AfterViewInit, OnDestroy {

  @ViewChild('rendererContainer')
  private rendererContainer!: ElementRef<HTMLDivElement>;

  private scene!: THREE.Scene;
  private camera!: THREE.PerspectiveCamera;
  private renderer!: THREE.WebGLRenderer;

  private clock = new THREE.Clock();

  private playerController!: PlayerController;
  private keyboardController!: KeyboardController;

  private animationId = 0;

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
    this.camera = new THREE.PerspectiveCamera(
      60,
      window.innerWidth / window.innerHeight,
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

    this.renderer.setSize(
      window.innerWidth,
      window.innerHeight
    );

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

    this.keyboardController?.onKeyDown(event);
  }

  @HostListener('window:keyup', ['$event'])
  onKeyUp(event: KeyboardEvent): void {

    this.keyboardController?.onKeyUp(event);
  }

  ngOnDestroy(): void {

    cancelAnimationFrame(this.animationId);

    this.renderer?.dispose();
  }
}
