import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { getFightAssets } from '../environment/fight-assets';
import { MoveDirection, PositionDto } from '../../../../models/game.models';

/**
 * Renders the hero and animates it between grid cells.
 * The server decides where the hero really is; this class only asks the server
 * to move (through `moveHandler`) and reconciles the prediction with the server.
 */
export class PlayerController {

    private loader = new GLTFLoader();

    private static readonly FIGHT_ASSETS: Record<string, { path: string; clipName: string }> = {
        '/models/hero1.glb': { path: '/models/fight/hero1-fight.glb', clipName: 'HeroFight' },
        '/models/hero2.glb': { path: '/models/fight/hero2-fight.glb', clipName: 'Fight' },
        '/models/hero4.glb': { path: '/models/fight/hero4-fight.glb', clipName: 'HeroFight' }
    };

    private mixer?: THREE.AnimationMixer;

    private actions: Record<string, THREE.AnimationAction> = {};

    private currentAction?: THREE.AnimationAction;
    private fightAction?: THREE.AnimationAction;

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
    private death?: {
        at: PositionDto;
        destination: PositionDto;
        elapsed: number;
        phase: 'approach' | 'fight' | 'fall';
        fightDuration: number;
        visualOffset: THREE.Vector3;
    };
    private terminal = false;
    private hiddenByDeath = false;
    private cameraAllowsHero = true;
    private requestVersion = 0;
    private deathScale?: THREE.Vector3;
    private deathRotationZ = 0;
    private readonly deathDuration = 0.45;

    get busy(): boolean {
        return this.isMoving || this.awaitingServer || !!this.death;
    }

    canRequestMove?: () => boolean;
    onDeathProgress?: (progress: number) => void;
    onDeathFinished?: () => void;
    onFightStart?: (
        forward: THREE.Vector3,
        heroModelPath: string,
        allowLegacyFight: boolean
    ) => boolean | number;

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
        collisionPosition?: PositionDto;
        terminal: boolean;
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
            this.applyVisibility();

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

            const fightAsset = PlayerController.FIGHT_ASSETS[this.modelPath];

            if (fightAsset) {
                this.loader.load(fightAsset.path, (fightGltf) => {
                    // Combined assets must never bind their two rigs to the regular hero.
                    if (fightGltf.scene.getObjectByName('Mummy_MummyRig')) return;
                    const clip = fightGltf.animations.find(animation => animation.name === fightAsset.clipName);
                    if (!clip || !this.mixer) return;
                    this.fightAction = this.mixer.clipAction(clip);
                    this.fightAction.setLoop(THREE.LoopOnce, 1);
                    this.fightAction.clampWhenFinished = true;
                }, undefined, error => console.error('Error loading hero fight animation:', error));
            }

        },
            undefined,
            (error) => {
                console.error('Error loading hero model:', error);
            });
    }

    /** Camera visibility must never override a fight or terminal death. */
    setCameraVisibility(visible: boolean): void {
        this.cameraAllowsHero = visible;
        this.applyVisibility();
    }

    private applyVisibility(): void {
        if (this.player) this.player.visible = this.cameraAllowsHero && !this.hiddenByDeath;
    }

    playAnimation(name: string): void {

        if (this.hiddenByDeath || this.death?.phase === 'fight') return;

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
     * the walk starts optimistically and is reconciled with the server reply.
     */
    movePlayer(rowOffset: number, colOffset: number): boolean {

        if (this.busy || this.terminal || !this.player || !this.moveHandler || this.canRequestMove?.() === false) {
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
        const version = ++this.requestVersion;
        void this.moveHandler(direction).then((result) => {
            if (version !== this.requestVersion) return;
            this.awaitingServer = false;
            if (!result || !result.accepted) {
                this.heldDirection = null;
                this.snapTo(fromRow, fromCol);
                return;
            }

            this.terminal = result.terminal;
            if (result.terminal) this.heldDirection = null;
            if (result.collisionPosition) {
                this.heldDirection = null;
                this.death = {
                    at: result.collisionPosition,
                    destination: { x: result.finalCol, y: result.finalRow },
                    elapsed: 0,
                    phase: 'approach',
                    fightDuration: 0,
                    visualOffset: new THREE.Vector3()
                };
                this.walkTo(result.row, result.col);
                return;
            }
            if (result.row !== predictedRow || result.col !== predictedCol ||
                result.finalRow !== result.row || result.finalCol !== result.col) {
                this.walkTo(result.row, result.col, result.finalRow, result.finalCol);
            }
            // If the predicted step finished while the request was pending, resume
            // a held key now that the server can accept the next turn.
            if (!this.isMoving) this.onArrived?.();
            if (!this.isMoving && this.heldDirection && !this.terminal) {
                this.movePlayer(this.heldDirection.row, this.heldDirection.col);
            }
        }).catch(() => {
            if (version !== this.requestVersion) return;
            this.awaitingServer = false;
            this.heldDirection = null;
            this.snapTo(fromRow, fromCol);
        });

        return true;
    }

    /** Reset visual and asynchronous state when the server starts a new session. */
    reset(row: number, col: number): void {
        this.requestVersion++;
        this.awaitingServer = false;
        this.terminal = false;
        this.mixer?.stopAllAction();
        this.currentAction = undefined;
        this.restoreDeathPose();
        if (this.death) this.onDeathFinished?.();
        this.death = undefined;
        this.hiddenByDeath = false;
        this.snapTo(row, col);
        this.applyVisibility();
    }

    private restoreDeathPose(): void {
        if (this.player && this.deathScale) {
            this.player.scale.copy(this.deathScale);
            this.player.rotation.z = this.deathRotationZ;
        }
        this.deathScale = undefined;
    }

    private updateDeath(delta: number): void {
        const death = this.death!;

        if (death.phase === 'approach') {
            const collisionCenter = new THREE.Vector3(
                death.at.x * this.cellSize,
                0,
                death.at.y * this.cellSize
            );
            this.player.position.copy(collisionCenter);

            const forward = new THREE.Vector3(
                Math.sin(this.targetRotationY),
                0,
                Math.cos(this.targetRotationY)
            );

            const allowLegacyFight = !!this.fightAction;
            const fight = (getFightAssets(this.modelPath) || allowLegacyFight)
                ? this.onFightStart?.(forward, this.modelPath, allowLegacyFight)
                : false;

            if (typeof fight === 'number' && fight > 0) {
                // The combined hero + mummy GLB supplies both characters and
                // their synchronized fight animation. Stop and hide the regular
                // hero while that scene is playing so its idle pose cannot show
                // through as a second character.
                this.mixer?.stopAllAction();
                this.currentAction = undefined;
                this.hiddenByDeath = true;
                this.applyVisibility();
                death.visualOffset.set(0, 0, 0);
                death.phase = 'fight';
                death.elapsed = 0;
                death.fightDuration = fight;
                return;
            }

            if (fight === true && this.fightAction) {
                death.visualOffset.copy(forward).multiplyScalar(-0.38);
                this.player.position.copy(collisionCenter).add(death.visualOffset);
                this.playFightAnimation();
                death.phase = 'fight';
                death.elapsed = 0;
                death.fightDuration = this.fightAction.getClip().duration;
                return;
            }

            death.phase = 'fall';
        }

        if (death.phase === 'fight') {
            death.elapsed += delta;
            if (death.elapsed < death.fightDuration) return;

            // The shared fight animation already depicts the defeat. Do not
            // reveal an idle hero or play a second fall animation afterward.
            this.completeDeath(death.destination);
            return;
        }

        if (!this.deathScale) {
            this.player.position.set(death.at.x * this.cellSize, 0, death.at.y * this.cellSize)
                .add(death.visualOffset);
            this.deathScale = this.player.scale.clone();
            this.deathRotationZ = this.player.rotation.z;
            this.playAnimation('Idle');
        }
        death.elapsed += delta;
        const progress = Math.min(1, death.elapsed / this.deathDuration);
        this.player.rotation.z = this.deathRotationZ + Math.PI / 2 * progress;
        this.player.scale.copy(this.deathScale).multiplyScalar(Math.max(0.01, 1 - progress));
        this.onDeathProgress?.(progress);
        if (progress >= 1) {
            this.completeDeath(death.destination);
        }
    }

    private completeDeath(destination: PositionDto): void {
        this.hiddenByDeath = true;
        this.applyVisibility();
        this.mixer?.stopAllAction();
        this.currentAction = undefined;
        this.restoreDeathPose();
        this.death = undefined;
        this.onDeathFinished?.();

        if (!this.terminal) {
            this.snapTo(destination.y, destination.x);
            this.hiddenByDeath = false;
            this.playAnimation('Idle');
            this.applyVisibility();
        }
        this.onArrived?.();
    }

    private playFightAnimation(): void {
        if (!this.fightAction) return;
        this.mixer?.stopAllAction();
        this.fightAction.reset().setLoop(THREE.LoopOnce, 1);
        this.fightAction.clampWhenFinished = true;
        this.fightAction.setEffectiveWeight(1).play();
        this.currentAction = this.fightAction;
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

        if (this.death && !this.isMoving && this.player) {
            this.updateDeath(delta);
            return;
        }

        if (this.isMoving && this.player) {

            const distance = this.player.position.distanceTo(
                this.targetPosition
            );

            const step = this.currentSpeed * delta;

            if (distance <= step) {

                this.player.position.copy(this.targetPosition);

                this.isMoving = false;

                if (this.death) {
                    this.updateDeath(0);
                    return;
                }

                // Respawn at the entrance or teleport through a loophole.
                if (this.finalCell) {
                    this.snapTo(this.finalCell.row, this.finalCell.col);
                }

                this.onArrived?.();

                // Keep walking if a direction key is still held.
                if (this.heldDirection && !this.awaitingServer && !this.terminal) {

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
