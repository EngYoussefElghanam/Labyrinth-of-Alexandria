
import * as THREE from 'three';

export class PillarBuilder {

    private pillars: THREE.Group[] = [];

    constructor(
        private scene: THREE.Scene,
        private maze: number[][]
    ) { }

    createPillars(): void {

        const rows = this.maze.length;
        const cols = this.maze[0].length;
        const cellSize = 2;

        const positions = [
            { x: -1.5, z: -1.5 },
            { x: cols * cellSize - 0.5, z: -1.5 },
            { x: -1.5, z: rows * cellSize - 0.5 },
            { x: cols * cellSize - 0.5, z: rows * cellSize - 0.5 }
        ];

        const stoneMaterial = new THREE.MeshStandardMaterial({
            color: 0x9b896c,
            roughness: 0.85
        });

        const detailMaterial = new THREE.MeshStandardMaterial({
            color: 0x55452f,
            roughness: 0.8
        });

        positions.forEach((position) => {

            const pillar = new THREE.Group();

            // Base
            const base = new THREE.Mesh(
                new THREE.CylinderGeometry(0.8, 0.9, 0.35, 8),
                detailMaterial
            );

            base.position.y = 0.175;
            base.castShadow = true;
            base.receiveShadow = true;

            pillar.add(base);

            // Main body
            const body = new THREE.Mesh(
                new THREE.CylinderGeometry(0.55, 0.65, 3, 8),
                stoneMaterial
            );

            body.position.y = 1.85;
            body.castShadow = true;
            body.receiveShadow = true;

            pillar.add(body);

            // Top capital
            const capital = new THREE.Mesh(
                new THREE.CylinderGeometry(0.8, 0.65, 0.4, 8),
                detailMaterial
            );

            capital.position.y = 3.55;
            capital.castShadow = true;
            capital.receiveShadow = true;

            pillar.add(capital);

            // Position the pillar outside the maze
            pillar.position.set(
                position.x,
                0,
                position.z
            );

            this.scene.add(pillar);
            this.pillars.push(pillar);
        });
    }
}
