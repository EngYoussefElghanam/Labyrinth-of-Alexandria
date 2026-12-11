
import * as THREE from 'three';
import { PlayerController } from './player/player_controler';

export type CameraMode = 'isometric' | 'third-person' | 'top';

export class CameraController {

    private modes: CameraMode[] = [
        'isometric',
        'third-person',
        'top'
    ];

    private currentIndex = 0;

    private mazeSize: number;

    private targetPosition = new THREE.Vector3();
    private lookAtTarget = new THREE.Vector3();

    constructor(
        private camera: THREE.PerspectiveCamera,
        private mazeGroup: THREE.Group,
        private playerController: PlayerController,
        mazeRows: number,
        mazeCols: number
    ) {
        this.mazeSize = Math.max(mazeRows, mazeCols) * 2;

        this.setIsometricPosition();
    }

    get currentMode(): CameraMode {
        return this.modes[this.currentIndex];
    }

    nextMode(): void {
        this.currentIndex =
            (this.currentIndex + 1) % this.modes.length;
    }

    update(delta: number): void {

        switch (this.currentMode) {

            case 'isometric':
                this.setIsometricPosition();
                break;

            case 'third-person':
                this.setThirdPersonPosition();
                break;

            case 'top':
                this.setTopPosition();
                break;
        }

        const smoothFactor = 1 - Math.exp(-5 * delta);

        this.camera.position.lerp(
            this.targetPosition,
            smoothFactor
        );

        // Adjust camera orientation for each mode.
        if (this.currentMode === 'top') {
            this.camera.up.set(0, 0, -1);
        } else {
            this.camera.up.set(0, 1, 0);
        }

        this.camera.lookAt(this.lookAtTarget);
    }

    private getMazeCenter(): THREE.Vector3 {

        return this.mazeGroup.localToWorld(
            new THREE.Vector3(
                this.mazeSize / 2,
                0,
                this.mazeSize / 2
            )
        );
    }
    private setIsometricPosition(): void {

        const center = this.getMazeCenter();

        const distance = this.mazeSize * 1.5;
        const angle = THREE.MathUtils.degToRad(35);

        // Shift camera focus toward the tower (North)
        this.lookAtTarget.set(
            center.x,
            center.y,
            center.z - this.mazeSize * 0.3
        );

        this.targetPosition.set(
            this.lookAtTarget.x,
            this.lookAtTarget.y + distance * Math.sin(angle),
            this.lookAtTarget.z + distance * Math.cos(angle)
        );
    }


    private setTopPosition(): void {

        const center = this.getMazeCenter();

        this.targetPosition.set(
            center.x,
            this.mazeSize * 1.8,
            center.z
        );

        this.lookAtTarget.copy(center);
    }

    private setThirdPersonPosition(): void {

        const player = this.playerController.player;

        if (!player) {
            this.setIsometricPosition();
            return;
        }

        const playerPosition = player.getWorldPosition(
            new THREE.Vector3()
        );

        // Player's forward direction.
        const forward = new THREE.Vector3(0, 0, 1)
            .applyQuaternion(player.getWorldQuaternion(new THREE.Quaternion()))
            .normalize();

        // Camera stays behind the player.
        this.targetPosition.copy(playerPosition)
            .addScaledVector(forward, -5);

        this.targetPosition.y += 2.5;

        this.lookAtTarget.copy(playerPosition);
        this.lookAtTarget.y += 1.2;
    }
}
