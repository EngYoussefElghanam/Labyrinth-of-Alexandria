
import * as THREE from 'three';

export class LightingManager {

    constructor(private scene: THREE.Scene) { }

    setup(): void {

        const ambientLight = new THREE.AmbientLight(
            0xffffff,
            0.8
        );

        this.scene.add(ambientLight);

        const directionalLight = new THREE.DirectionalLight(
            0xffe0b5,
            2
        );

        directionalLight.position.set(10, 20, 10);

        directionalLight.castShadow = true;

        directionalLight.shadow.mapSize.set(2048, 2048);

        directionalLight.shadow.camera.near = 0.5;
        directionalLight.shadow.camera.far = 100;

        directionalLight.shadow.camera.left = -30;
        directionalLight.shadow.camera.right = 30;
        directionalLight.shadow.camera.top = 30;
        directionalLight.shadow.camera.bottom = -30;

        // Improve shadow quality
        directionalLight.shadow.bias = -0.001;
        directionalLight.shadow.normalBias = 0.02;
        directionalLight.shadow.radius = 4;

        this.scene.add(directionalLight);
    }
}
