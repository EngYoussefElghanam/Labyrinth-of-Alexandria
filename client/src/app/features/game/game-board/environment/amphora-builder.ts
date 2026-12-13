
import * as THREE from 'three';
import { SeededVisualRandom, VisualRandomSource } from '../../visual-random';

export class AmphoraBuilder {

    constructor(
        private scene: THREE.Group,
        private maze: number[][],
        private readonly random: VisualRandomSource = SeededVisualRandom.forMaze('amphoras', maze)
    ) { }


    createAmphoras(): void {

        const rows = this.maze.length;
        const cols = this.maze[0].length;

        const clay = new THREE.MeshStandardMaterial({
            color: 0x9b4930,
            roughness: 0.85
        });

        const darkClay = new THREE.MeshStandardMaterial({
            color: 0x63301f,
            roughness: 0.9
        });

        // Four maze corners
        const corners = [
            { row: 1, col: 1, x: -1, z: -1 },
            { row: 1, col: cols - 2, x: 1, z: -1 },
            { row: rows - 2, col: 1, x: -1, z: 1 },
            { row: rows - 2, col: cols - 2, x: 1, z: 1 }
        ];

        let placed = 0;

        for (const corner of corners) {

            const spot = this.findCornerSpot(
                corner.row,
                corner.col,
                corner.x,
                corner.z
            );

            if (!spot) continue;

            const pot = this.createPot(clay, darkClay);

            pot.position.set(
                spot.col * 2 + corner.x * 0.68,
                0.01,
                spot.row * 2 + corner.z * 0.68
            );

            // Slight variation in rotation
            pot.rotation.y = this.random.next() * Math.PI * 2;

            this.scene.add(pot);

            placed++;
        }

        console.log(`Amphoras placed: ${placed}/4`);
    }


    private findCornerSpot(
        startRow: number,
        startCol: number,
        x: number,
        z: number
    ): { row: number; col: number } | null {

        const rows = this.maze.length;
        const cols = this.maze[0].length;

        // Search inward from the requested maze corner
        for (let depth = 0; depth < Math.max(rows, cols); depth++) {

            for (let row = 1; row < rows - 1; row++) {
                for (let col = 1; col < cols - 1; col++) {

                    const distance =
                        Math.abs(row - startRow) +
                        Math.abs(col - startCol);

                    if (distance !== depth) continue;

                    if (this.maze[row][col] !== 0) continue;

                    const wallX = this.maze[row][col + x] === 1;
                    const wallZ = this.maze[row + z][col] === 1;

                    if (wallX && wallZ) {
                        return { row, col };
                    }
                }
            }
        }

        return null;
    }

    private createPot(
        clay: THREE.MeshStandardMaterial,
        darkClay: THREE.MeshStandardMaterial
    ): THREE.Group {

        const pot = new THREE.Group();

        const points = [
            new THREE.Vector2(0.12, 0),
            new THREE.Vector2(0.20, 0.06),
            new THREE.Vector2(0.27, 0.20),
            new THREE.Vector2(0.29, 0.32),
            new THREE.Vector2(0.23, 0.43),
            new THREE.Vector2(0.13, 0.49),
            new THREE.Vector2(0.12, 0.58),
            new THREE.Vector2(0.16, 0.60)
        ];

        const body = new THREE.Mesh(
            new THREE.LatheGeometry(points, 16),
            clay
        );

        body.castShadow = true;
        body.receiveShadow = true;

        pot.add(body);

        // Top opening rim
        const rim = new THREE.Mesh(
            new THREE.CylinderGeometry(0.17, 0.14, 0.06, 16),
            darkClay
        );

        rim.position.y = 0.59;
        rim.castShadow = true;

        pot.add(rim);

        // Two handles
        for (const side of [-1, 1]) {

            const handle = new THREE.Mesh(
                new THREE.TorusGeometry(0.12, 0.035, 8, 16),
                darkClay
            );

            handle.position.set(side * 0.23, 0.38, 0);
            handle.rotation.y = Math.PI / 2;

            handle.castShadow = true;

            pot.add(handle);
        }

        return pot;
    }
}
