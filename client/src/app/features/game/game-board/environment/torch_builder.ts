
import * as THREE from 'three';

export class TorchBuilder {

    private torches: THREE.Group[] = [];

    constructor(
        private scene: THREE.Scene,
        private maze: number[][]
    ) { }

    createTorches(): void {

        const rows = this.maze.length;
        const cols = this.maze[0].length;
        const cellSize = 2;

        const positions = [
            { x: -1.5, z: -1.5 },
            { x: cols * cellSize - 0.5, z: -1.5 },
            { x: -1.5, z: rows * cellSize - 0.5 },
            { x: cols * cellSize - 0.5, z: rows * cellSize - 0.5 }
        ];

        const holderMaterial = new THREE.MeshStandardMaterial({
            color: 0x49331f,
            roughness: 0.8,
            metalness: 0.2
        });

        const flameMaterial = new THREE.MeshStandardMaterial({
            color: 0xff5a00,
            emissive: 0xff3300,
            emissiveIntensity: 3,
            roughness: 0.3
        });

        const innerFlameMaterial = new THREE.MeshStandardMaterial({
            color: 0xffe066,
            emissive: 0xffaa00,
            emissiveIntensity: 4
        });

        positions.forEach((position) => {

            const torch = new THREE.Group();

            // Torch holder
            const holder = new THREE.Mesh(
                new THREE.CylinderGeometry(0.12, 0.18, 0.65, 8),
                holderMaterial
            );

            holder.position.y = 3.95;
            holder.castShadow = true;

            torch.add(holder);

            // Outer flame
            const flame = new THREE.Mesh(
                new THREE.ConeGeometry(0.3, 0.8, 8),
                flameMaterial
            );

            flame.position.y = 4.65;
            flame.castShadow = true;

            torch.add(flame);

            // Inner flame
            const innerFlame = new THREE.Mesh(
                new THREE.ConeGeometry(0.14, 0.5, 8),
                innerFlameMaterial
            );

            innerFlame.position.y = 4.55;

            torch.add(innerFlame);

            // Fire light
            const fireLight = new THREE.PointLight(
                0xff8c32,
                4,
                14
            );

            fireLight.position.y = 4.5;
            fireLight.castShadow = false;

            torch.add(fireLight);

            // Position torch above the pillar
            torch.position.set(
                position.x,
                0,
                position.z
            );

            this.scene.add(torch);
            this.torches.push(torch);
        });
    }
}
