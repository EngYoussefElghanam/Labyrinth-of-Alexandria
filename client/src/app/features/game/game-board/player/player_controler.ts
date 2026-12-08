
import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';

export class PlayerController {

    private loader = new GLTFLoader();

    private mixer?: THREE.AnimationMixer;

    private actions: Record<string, THREE.AnimationAction> = {};

    private currentAction?: THREE.AnimationAction;

    private playerRadius = 0.27;


    // Movement speed
    movementSpeed = 2;
    runSpeed = 4;
    currentSpeed = 2;
    isRunning = false;
    // Distance covered by one movement command
    private movementStep = 1;

    private cellSize = 2;
    // Movement target
    private targetPosition = new THREE.Vector3();

    private targetRotationY = 0;

    isMoving = false;
    // Keyboard direction
    heldDirection: {
        row: number;
        col: number;
    } | null = null;

    player!: THREE.Group;

    constructor(
        private scene: THREE.Group,
        private maze: number[][],
        private modelPath: string
    ) { }

    createPlayer(): void {

        this.loader.load(this.modelPath, (gltf) => {

            this.player = gltf.scene;

            const cellSize = this.cellSize;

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

    playAnimation(name: string): void {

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

    pause(): void {
        // Clear any queued keyboard direction.
        this.heldDirection = null;
    }

    private canMoveTo(x: number, z: number): boolean {

        const radius = this.playerRadius;

        const checkPoints = [
            { x: x - radius, z: z - radius },
            { x: x + radius, z: z - radius },
            { x: x - radius, z: z + radius },
            { x: x + radius, z: z + radius },

            { x: x - radius, z },
            { x: x + radius, z },
            { x, z: z - radius },
            { x, z: z + radius }
        ];

        for (const point of checkPoints) {

            const col = Math.floor((point.x + this.cellSize / 2) / this.cellSize);
            const row = Math.floor((point.z + this.cellSize / 2) / this.cellSize);

            if (
                row < 0 ||
                row >= this.maze.length ||
                col < 0 ||
                col >= this.maze[0].length
            ) {
                return false;
            }

            if (this.maze[row][col] === 1) {
                return false;
            }
        }

        return true;
    }
    movePlayer(rowOffset: number, colOffset: number): boolean {

        if (this.isMoving || !this.player) {
            return false;
        }

        // Calculate a smaller movement from current position
        const nextX =
            this.player.position.x + colOffset * this.movementStep;

        const nextZ =
            this.player.position.z + rowOffset * this.movementStep;

        if (!this.canMoveTo(nextX, nextZ)) {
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

        // Set smaller target position
        this.targetPosition.set(
            nextX,
            0,
            nextZ
        );

        this.isMoving = true;

        return true;
    }

    update(delta: number): void {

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
    }
}
