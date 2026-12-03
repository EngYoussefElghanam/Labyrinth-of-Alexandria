
import {
  Component,
  ElementRef,
  ViewChild,
  AfterViewInit,
  OnDestroy,
  HostListener

} from '@angular/core';

import * as THREE from 'three';

// mock maze data
import { MOCK_MAZE } from '../../../models/maze-data';
const current_maze = MOCK_MAZE;


// hero player model
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';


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
  private loader = new GLTFLoader();
  private mixer?: THREE.AnimationMixer;
  private clock = new THREE.Clock();
  private actions: Record<string, THREE.AnimationAction> = {};
  private currentAction?: THREE.AnimationAction;
  private playerRow = 1;
  private playerCol = 1;

  // Speed of player movement (world units per second)
  private movementSpeed = 2;
  private runSpeed = 4;
  private currentSpeed = 2;
  private isRunning = false;

  // Target position that the player moves toward
  private targetPosition = new THREE.Vector3();

  // Target rotation in radians
  private targetRotationY = 0;

  // Is the player currently moving?
  private isMoving = false;

  // key hold
  private heldDirection: {
    row: number;
    col: number;
  } | null = null;

  private pressedKeys = new Set<string>();

  private player!: THREE.Group;

  private animationId = 0;

  ngAfterViewInit(): void {
    this.initScene();
    this.createMaze();
    this.createPlayer();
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

    // 3. Create the Renderer (scene to visble image)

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

    // 4. Add Lighting
    const ambientLight = new THREE.AmbientLight(
      0xffffff,
      1.5
    );

    this.scene.add(ambientLight);

    const directionalLight = new THREE.DirectionalLight(
      0xffffff,
      2
    );

    directionalLight.position.set(5, 10, 5);

    this.scene.add(directionalLight);


  }

  // maze creation  
  private createMaze(): void {
    const rows = current_maze.length;
    const cols = current_maze[0].length;

    const cellSize = 2;
    const wallHeight = 2;

    const floorGeometry = new THREE.BoxGeometry(
      cellSize,
      0.2,
      cellSize
    );

    const floorMaterial = new THREE.MeshStandardMaterial({
      color: 0xc6a77b
    });

    const wallGeometry = new THREE.BoxGeometry(
      cellSize,
      wallHeight,
      cellSize
    );

    const wallMaterial = new THREE.MeshStandardMaterial({
      color: 0x77716a
    });

    for (let row = 0; row < rows; row++) {
      for (let col = 0; col < cols; col++) {
        const cell = current_maze[row][col];

        const geometry = cell === 1
          ? wallGeometry
          : floorGeometry;

        const material = cell === 1
          ? wallMaterial
          : floorMaterial;

        const mesh = new THREE.Mesh(geometry, material);

        mesh.position.set(
          col * cellSize,
          cell === 1 ? wallHeight / 2 : -0.1,
          row * cellSize
        );

        this.scene.add(mesh);
      }
    }
  }

  private createPlayer(): void {
    this.loader.load('/models/hero.glb', (gltf) => {

      this.player = gltf.scene;

      const cellSize = 2;

      const startRow = 1;
      const startCol = 1;

      this.player.position.set(
        startCol * cellSize,
        0,
        startRow * cellSize
      );

      this.player.scale.set(1, 1, 1);

      this.scene.add(this.player);

      this.mixer = new THREE.AnimationMixer(this.player);

      // Store all available animations
      gltf.animations.forEach((clip) => {

        const action = this.mixer!.clipAction(clip);

        // Make movement animations repeat continuously
        if (clip.name === 'Walk' || clip.name === 'Run') {
          action.setLoop(THREE.LoopRepeat, Infinity);
        }

        this.actions[clip.name] = action;
      });

      // Start with Idle animation
      this.playAnimation('Idle');

    },
      undefined,
      (error) => {
        console.error('Error loading hero model:', error);
      });
  }

  private playAnimation(name: string): void {

    const nextAction = this.actions[name];

    if (!nextAction) {
      console.warn(`Animation not found: ${name}`);
      return;
    }

    if (this.currentAction === nextAction) {
      return;
    }

    nextAction.reset();
    nextAction.fadeIn(0.2);
    nextAction.play();

    this.currentAction?.fadeOut(0.2);

    this.currentAction = nextAction;
  }
  private movePlayer(rowOffset: number, colOffset: number): boolean {

    // Prevent starting another move while the player is moving
    if (this.isMoving || !this.player) {
      return false;
    }

    const nextRow = this.playerRow + rowOffset;
    const nextCol = this.playerCol + colOffset;

    // Check maze boundaries
    if (
      nextRow < 0 ||
      nextRow >= current_maze.length ||
      nextCol < 0 ||
      nextCol >= current_maze[0].length
    ) {
      return false;
    }

    // Check if the next cell is a wall
    if (current_maze[nextRow][nextCol] === 1) {
      return false;
    }

    // Set target rotation
    if (rowOffset === -1) {
      this.targetRotationY = Math.PI;
    }
    else if (rowOffset === 1) {
      this.targetRotationY = 0;
    }
    else if (colOffset === 1) {
      this.targetRotationY = Math.PI / 2;
    }
    else if (colOffset === -1) {
      this.targetRotationY = -Math.PI / 2;
    }

    // Calculate target position
    const cellSize = 2;

    this.targetPosition.set(
      nextCol * cellSize,
      0,
      nextRow * cellSize
    );

    // Update logical grid position
    this.playerRow = nextRow;
    this.playerCol = nextCol;

    // Start movement
    this.isMoving = true;

    return true;
  }
  private animate = (): void => {

    this.animationId = requestAnimationFrame(this.animate);

    const delta = this.clock.getDelta();

    // Update character animations
    this.mixer?.update(delta);

    // Smooth movement
    if (this.isMoving && this.player) {

      const distance = this.player.position.distanceTo(
        this.targetPosition
      );

      const step = this.currentSpeed * delta;

      // If the player is close enough to the target position, snap to it and stop moving
      if (distance <= step) {

        // Snap to final position
        this.player.position.copy(this.targetPosition);

        this.isMoving = false;

        // Check if another direction is waiting
        if (this.heldDirection) {

          const moved = this.movePlayer(
            this.heldDirection.row,
            this.heldDirection.col
          );

          if (moved) {
            this.playAnimation(this.isRunning ? 'Run' : 'Walk');
          } else {
            this.heldDirection = null;
            this.playAnimation('Idle');
          }

        } else {
          this.playAnimation('Idle');
        }

      } else {

        // Move toward target position
        this.player.position.add(
          this.targetPosition
            .clone()
            .sub(this.player.position)
            .normalize()
            .multiplyScalar(step)
        );

      }

      // Smooth rotation
      const rotationDifference = THREE.MathUtils.euclideanModulo(
        this.targetRotationY - this.player.rotation.y + Math.PI,
        Math.PI * 2
      ) - Math.PI;

      this.player.rotation.y += rotationDifference * Math.min(delta * 10, 1);
    }

    // Render scene
    this.renderer.render(
      this.scene,
      this.camera
    );
  };

  @HostListener('window:keydown', ['$event'])
  onKeyDown(event: KeyboardEvent): void {

    const key = event.key.toLowerCase();

    let rowOffset = 0;
    let colOffset = 0;

    switch (key) {
      case 'w':
      case 'arrowup':
        rowOffset = -1;
        break;

      case 's':
      case 'arrowdown':
        rowOffset = 1;
        break;

      case 'a':
      case 'arrowleft':
        colOffset = -1;
        break;

      case 'd':
      case 'arrowright':
        colOffset = 1;
        break;

      default:
        return;
    }

    event.preventDefault();

    // Store the pressed key
    this.pressedKeys.add(key);

    // Update the requested direction
    this.heldDirection = {
      row: rowOffset,
      col: colOffset
    };

    // Update movement mode
    this.isRunning = event.shiftKey;

    this.currentSpeed = this.isRunning
      ? this.runSpeed
      : this.movementSpeed;

    // Start movement if the player is currently idle
    if (!this.isMoving) {

      const moved = this.movePlayer(rowOffset, colOffset);

      if (moved) {
        this.playAnimation(this.isRunning ? 'Run' : 'Walk');
      }
    }
  }
  @HostListener('window:keyup', ['$event'])
  onKeyUp(event: KeyboardEvent): void {

    const key = event.key.toLowerCase();

    const movementKeys = [
      'w', 'a', 's', 'd',
      'arrowup', 'arrowdown',
      'arrowleft', 'arrowright'
    ];

    // Ignore keys that are not movement keys
    if (!movementKeys.includes(key)) {
      return;
    }

    // Remove the released key from the pressed keys set
    this.pressedKeys.delete(key);

    // Get the remaining pressed movement keys
    const remainingKeys = [...this.pressedKeys].filter(
      pressedKey => movementKeys.includes(pressedKey)
    );

    // No movement keys are being held
    if (remainingKeys.length === 0) {

      this.heldDirection = null;

      if (!this.isMoving) {
        this.playAnimation('Idle');
      }

      return;
    }

    // Get the most recently pressed remaining direction
    const lastKey = remainingKeys[remainingKeys.length - 1];

    const directions: Record<string, { row: number; col: number }> = {
      w: { row: -1, col: 0 },
      arrowup: { row: -1, col: 0 },
      s: { row: 1, col: 0 },
      arrowdown: { row: 1, col: 0 },
      a: { row: 0, col: -1 },
      arrowleft: { row: 0, col: -1 },
      d: { row: 0, col: 1 },
      arrowright: { row: 0, col: 1 }
    };

    this.heldDirection = directions[lastKey];
  }
  ngOnDestroy(): void {
    cancelAnimationFrame(this.animationId);

    this.renderer?.dispose();
  }
}
