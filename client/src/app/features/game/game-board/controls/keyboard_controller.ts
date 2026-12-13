
import * as THREE from 'three';
import { PlayerController } from '../player/player_controler';
import { CameraMode } from '../camera_controller';

export class KeyboardController {

    private pressedKeys = new Set<string>();

    constructor(
        private playerController: PlayerController,
        private camera: THREE.PerspectiveCamera,
        private getCameraMode: () => CameraMode
    ) { }

    clearInput(): void {
        this.pressedKeys.clear();
        this.playerController.heldDirection = null;
    }

    // Convert keyboard input into a grid direction.
    private getDirection(key: string): { row: number; col: number } | null {

        // First- and third-person movement follows the camera's facing direction.
        const cameraRelative = ['first-person', 'third-person'].includes(this.getCameraMode());
        if (!cameraRelative) {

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

            return directions[key] ?? null;
        }

        // Get the horizontal direction relative to the camera.
        const direction = new THREE.Vector3();

        switch (key) {

            case 'w':
            case 'arrowup':
                this.camera.getWorldDirection(direction);
                break;

            case 's':
            case 'arrowdown':
                this.camera.getWorldDirection(direction);
                direction.negate();
                break;

            case 'd':
            case 'arrowright':
                direction.set(1, 0, 0)
                    .applyQuaternion(this.camera.quaternion);
                break;

            case 'a':
            case 'arrowleft':
                direction.set(1, 0, 0)
                    .applyQuaternion(this.camera.quaternion);
                direction.negate();
                break;

            default:
                return null;
        }

        // Ignore the vertical component.
        direction.y = 0;

        if (direction.lengthSq() < 0.0001) {
            return null;
        }

        direction.normalize();

        // Convert the camera direction into one grid direction.
        if (Math.abs(direction.x) > Math.abs(direction.z)) {

            return {
                row: 0,
                col: direction.x > 0 ? 1 : -1
            };

        } else {

            return {
                row: direction.z > 0 ? 1 : -1,
                col: 0
            };
        }
    }

    onKeyDown(event: KeyboardEvent): void {

        const key = event.key.toLowerCase();

        const direction = this.getDirection(key);

        if (!direction) {
            return;
        }

        event.preventDefault();

        this.pressedKeys.add(key);

        this.playerController.heldDirection = direction;

        this.playerController.isRunning = event.shiftKey;

        this.playerController.currentSpeed =
            this.playerController.isRunning
                ? this.playerController.runSpeed
                : this.playerController.movementSpeed;

        if (!this.playerController.isMoving) {

            const moved = this.playerController.movePlayer(
                direction.row,
                direction.col
            );

            if (moved) {
                this.playerController.playAnimation(
                    this.playerController.isRunning ? 'Run' : 'Walk'
                );
            }
        }
    }

    onKeyUp(event: KeyboardEvent): void {

        const key = event.key.toLowerCase();

        const movementKeys = [
            'w', 'a', 's', 'd',
            'arrowup', 'arrowdown',
            'arrowleft', 'arrowright'
        ];

        if (!movementKeys.includes(key)) {
            return;
        }

        this.pressedKeys.delete(key);

        const remainingKeys = [...this.pressedKeys];

        if (remainingKeys.length === 0) {

            this.playerController.heldDirection = null;

            if (!this.playerController.isMoving) {
                this.playerController.playAnimation('Idle');
            }

            return;
        }

        const lastKey = remainingKeys[remainingKeys.length - 1];

        this.playerController.heldDirection =
            this.getDirection(lastKey);
    }
}
