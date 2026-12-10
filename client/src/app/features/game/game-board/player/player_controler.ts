import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { MoveDirection } from '../../../../models/game.models';

/**
 * Renders the hero and animates it between grid cells.
 * The server decides where the hero really is; this class only asks the server
 * to move (through `moveHandler`) and reconciles the prediction with the server.
 */
export class PlayerController {

    private loader = new GLTFLoader();

    private mixer?: THREE.AnimationMixer;

    private actions: Record<string, THREE.AnimationAction> = {};

    private currentAction?: THREE.AnimationAction;

    // Speed in world units per second (one cell = cellSize units).
    movementSpeed = 4;
    runSpeed = 7;
    currentSpeed = 4;
    isRunning = false;

    private cellSize = 2;

    private targetPosition = new THREE.Vector3();

    private targetRotationY = 0;

    /** True while the hero is walking toward a confirmed cell. */
    isMoving = false;

    /** True while a move request is in flight to the server. */
    private awaitingServer = false;

    // Keyboard direction
    heldDirection: {
        row: number;
        col: number;
    } | null = null;

    player!: THREE.Group;

    /** Cell the hero is on (or walking to). */
    private gridRow: number;
    private gridCol: number;

    /** Where the hero must end the turn (after a respawn or portal teleport). */
    private finalCell: { row: number; col: number } | null = null;

    /** Sends the move and returns the server-confirmed destination. */
    moveHandler?: (direction: MoveDirection) => Promise<{
        accepted: boolean;
        row: number;
        col: number;
        finalRow: number;
        finalCol: number;
    } | null>;

    /** Called each time the hero stops on its final cell. */
    onArrived?: () => void;

    constructor(
        private scene: THREE.Group,
        private maze: number[][],
        private modelPath: string,
        startRow = 1,
        startCol = 1
    ) {
        this.gridRow = startRow;
        this.gridCol = startCol;
    }

    createPlayer(): void {

        this.loader.load(this.modelPath, (gltf) => {

            this.player = gltf.scene;

            this.player.position.set(
                this.gridCol * this.cellSize,
                0,
                this.gridRow * this.cellSize
            );

            this.player.scale.set(1, 1, 1);

            this.scene.add(this.player);

            this.mixer = new THREE.AnimationMixer(this.player);

            // Store all available animations
            gltf.animations.forEach((clip) => {

                const action = this.mixer!.clipAction(clip);

                if (clip.name === 'Walk' || clip.name === 'Run') {
                    action.setLoop(THREE.LoopRepeat, Infinity);
                }

                this.actions[clip.name] = action;
            });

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

    private isWall(row: number, col: number): boolean {
        return (
            row < 0 ||
            row >= this.maze.length ||
            col < 0 ||
            col >= this.maze[0].length ||
            this.maze[row][col] === 1
        );
    }

    private face(rowOffset: number, colOffset: number): void {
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
    }

    /**
     * Requests one cell of movement. Returns true when a request was sent;
     * the walk itself starts only after the server confirms it (see walkTo).
     */
    movePlayer(rowOffset: number, colOffset: number): boolean {

        if (this.isMoving || this.awaitingServer || !this.player || !this.moveHandler) {
            return false;
        }

        this.face(rowOffset, colOffset);

        // Cheap pre-check so bumping into a wall costs no network call.
        // The server stays the authority and rejects illegal moves anyway.
        if (this.isWall(this.gridRow + rowOffset, this.gridCol + colOffset)) {
            return false;
        }

        const direction: MoveDirection =
            rowOffset === -1 ? 'UP' :
                rowOffset === 1 ? 'DOWN' :
                    colOffset === -1 ? 'LEFT' : 'RIGHT';

        const fromRow = this.gridRow;
        const fromCol = this.gridCol;
        const predictedRow = fromRow + rowOffset;
        const predictedCol = fromCol + colOffset;

        // Start the animation immediately; reconcile it when the server replies.
        this.walkTo(predictedRow, predictedCol);
        this.awaitingServer = true;
        void this.moveHandler(direction).then((result) => {
            this.awaitingServer = false;
            if (!result || !result.accepted) {
                this.heldDirection = null;
                this.snapTo(fromRow, fromCol);
                return;
            }

            if (result.row !== predictedRow || result.col !== predictedCol ||
                result.finalRow !== result.row || result.finalCol !== result.col) {
                this.walkTo(result.row, result.col, result.finalRow, result.finalCol);
            }
            // If the predicted step finished while the request was pending, resume
            // a held key now that the server can accept the next turn.
            if (!this.isMoving && this.heldDirection) {
                this.movePlayer(this.heldDirection.row, this.heldDirection.col);
            }
        }).catch(() => {
            this.awaitingServer = false;
            this.heldDirection = null;
            this.snapTo(fromRow, fromCol);
        });

        return true;
    }

    /**
     * Walks to a server-confirmed cell. finalRow/finalCol is where the hero really
     * ends the turn (differs after a portal teleport or a respawn at the entrance).
     */
    walkTo(row: number, col: number, finalRow = row, finalCol = col): void {

        this.face(row - this.gridRow, col - this.gridCol);

        this.targetPosition.set(col * this.cellSize, 0, row * this.cellSize);

        this.gridRow = row;
        this.gridCol = col;

        this.finalCell = (finalRow !== row || finalCol !== col)
            ? { row: finalRow, col: finalCol }
            : null;

        this.isMoving = true;

        this.playAnimation(this.isRunning ? 'Run' : 'Walk');
    }

    /** Instantly places the hero on a cell (respawn, teleport or restart). */
    snapTo(row: number, col: number): void {

        this.gridRow = row;
        this.gridCol = col;
        this.finalCell = null;
        this.isMoving = false;
        this.heldDirection = null;

        if (this.player) {
            this.player.position.set(col * this.cellSize, 0, row * this.cellSize);
            this.playAnimation('Idle');
        }
    }

    update(delta: number): void {

        this.mixer?.update(delta);

        if (this.isMoving && this.player) {

            const distance = this.player.position.distanceTo(
                this.targetPosition
            );

            const step = this.currentSpeed * delta;

            if (distance <= step) {

                this.player.position.copy(this.targetPosition);

                this.isMoving = false;

                // Respawn at the entrance or teleport through a loophole.
                if (this.finalCell) {
                    this.snapTo(this.finalCell.row, this.finalCell.col);
                }

                this.onArrived?.();

                // Keep walking if a direction key is still held.
                if (this.heldDirection && !this.awaitingServer) {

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

                } else if (!this.heldDirection) {
                    this.playAnimation('Idle');
                }

            } else {

                this.player.position.add(
                    this.targetPosition
                        .clone()
                        .sub(this.player.position)
                        .normalize()
                        .multiplyScalar(step)
                );

            }

            const rotationDifference = THREE.MathUtils.euclideanModulo(
                this.targetRotationY - this.player.rotation.y + Math.PI,
                Math.PI * 2
            ) - Math.PI;

            this.player.rotation.y += rotationDifference * Math.min(delta * 10, 1);
        }
    }
}
