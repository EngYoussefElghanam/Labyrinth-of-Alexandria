
import * as THREE from 'three';
import { PlayerController } from './player/player_controler';

export type CameraMode = 'first-person' | 'third-person' | 'isometric' | 'top';

export class CameraController {

    private modes: CameraMode[] = [
        'third-person',
        'first-person',
        'isometric',
        'top'
    ];

    private currentIndex = 0;

    private mazeSize: number;

    private targetPosition = new THREE.Vector3();
    private lookAtTarget = new THREE.Vector3();
    private previousMode?: CameraMode;
    private measuredPlayer?: THREE.Group;
    private eyeHeight = 1.6;

    constructor(
        private camera: THREE.PerspectiveCamera,
        private mazeGroup: THREE.Group,
        private playerController: PlayerController,
        mazeRows: number,
        mazeCols: number
    ) {
        this.mazeSize = Math.max(mazeRows, mazeCols) * 2;

        this.setIsometricPosition();
        this.camera.position.copy(this.targetPosition);
        this.camera.lookAt(this.lookAtTarget);
    }

    get currentMode(): CameraMode {
        return this.modes[this.currentIndex];
    }

    nextMode(): void {
        this.currentIndex =
            (this.currentIndex + 1) % this.modes.length;
    }

    update(delta: number): void {

        const mode = this.currentMode;
        if (mode !== this.previousMode) {
            this.camera.fov = mode === 'first-person' ? 70 : 50;
            this.camera.updateProjectionMatrix();
            this.previousMode = mode;
        }

        const player = this.playerController.player;
        if (player) player.visible = mode !== 'first-person';

        switch (mode) {

            case 'first-person':
                this.setFirstPersonPosition();
                break;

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
        if (mode === 'top') {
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

        // Bring the map closer so corridors and maze details are easy to read.
        this.targetPosition.set(
            center.x,
            this.mazeSize * 1.2,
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
            .addScaledVector(forward, -5.5);

        // Frame the hero from behind and above, with enough distance to see the path.
        this.targetPosition.y += 4.2;

        this.lookAtTarget.copy(playerPosition);
        this.lookAtTarget.y += 1.2;
    }

    private setFirstPersonPosition(): void {
        const player = this.playerController.player;
        if (!player) {
            this.setIsometricPosition();
            return;
        }

        const playerPosition = player.getWorldPosition(new THREE.Vector3());
        if (this.measuredPlayer !== player) {
            const bounds = new THREE.Box3().setFromObject(player);
            const modelHeight = bounds.max.y - bounds.min.y;
            const modelBase = bounds.min.y - playerPosition.y;
            this.eyeHeight = THREE.MathUtils.clamp(modelBase + modelHeight * 0.82, 1.35, 1.8);
            this.measuredPlayer = player;
        }

        this.targetPosition.copy(playerPosition);
        this.targetPosition.y += this.eyeHeight;

        const forward = new THREE.Vector3(0, 0, 1)
            .applyQuaternion(player.getWorldQuaternion(new THREE.Quaternion()));
        forward.y = 0;
        forward.normalize();

        this.lookAtTarget.copy(this.targetPosition).add(forward);
    }
}
