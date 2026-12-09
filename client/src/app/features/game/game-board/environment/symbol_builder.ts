
import * as THREE from 'three';

export class SymbolBuilder {
    constructor(
        private scene: THREE.Group,
        private maze: number[][]
    ) { }

    createSymbols(): void {
        const rows = this.maze.length;
        const cols = this.maze[0].length;
        const cellSize = 2;

        const positions = [
            { x: -1.5, z: -1.5 },
            { x: cols * cellSize - 0.5, z: -1.5 },
            { x: -1.5, z: rows * cellSize - 0.5 },
            { x: cols * cellSize - 0.5, z: rows * cellSize - 0.5 }
        ];

        positions.forEach((position) => {
            const lotus = this.createLotus();

            lotus.position.set(position.x, 3.78, position.z);
            lotus.rotation.y = Math.PI / 4;

            this.scene.add(lotus);
        });
    }


    private createLotus(): THREE.Group {
        const lotus = new THREE.Group();

        const gold = new THREE.MeshStandardMaterial({
            color: 0xffc857,
            metalness: 0.55,
            roughness: 0.3,
            emissive: 0x4a2800,
            emissiveIntensity: 0.25
        });

        const darkGold = new THREE.MeshStandardMaterial({
            color: 0x80551c,
            metalness: 0.5,
            roughness: 0.4
        });

        // Circular base
        const base = new THREE.Mesh(
            new THREE.CylinderGeometry(0.65, 0.75, 0.18, 16),
            darkGold
        );
        base.position.y = 0.09;
        base.castShadow = true;
        base.receiveShadow = true;
        lotus.add(base);

        // Central flower bud
        const center = new THREE.Mesh(
            new THREE.SphereGeometry(0.22, 16, 12),
            gold
        );
        center.scale.set(0.8, 1.7, 0.8);
        center.position.y = 0.55;
        center.castShadow = true;
        lotus.add(center);

        // Petals arranged around the center
        for (let i = 0; i < 8; i++) {
            const angle = (i / 8) * Math.PI * 2;

            const petal = new THREE.Mesh(
                new THREE.SphereGeometry(0.22, 12, 12),
                gold
            );

            petal.scale.set(0.8, 2.4, 0.65);
            petal.position.set(
                Math.cos(angle) * 0.32,
                0.48,
                Math.sin(angle) * 0.32
            );

            // Point each petal outward and upward
            petal.rotation.z = Math.cos(angle) * -0.45;
            petal.rotation.x = Math.sin(angle) * 0.45;

            petal.castShadow = true;
            petal.receiveShadow = true;

            lotus.add(petal);
        }

        return lotus;
    }

}
