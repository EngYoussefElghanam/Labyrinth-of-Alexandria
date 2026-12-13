
import * as THREE from 'three';
import { SeededVisualRandom, VisualRandomSource } from '../../visual-random';

interface Spark {
    mesh: THREE.Mesh;
    velocity: THREE.Vector3;
    life: number;
    maxLife: number;
}

interface TorchEffect {
    flame: THREE.Mesh;
    innerFlame: THREE.Mesh;
    light: THREE.PointLight;
    phase: number;
    sparks: Spark[];
}

export class TorchBuilder {

    private torches: THREE.Group[] = [];
    private effects: TorchEffect[] = [];

    private sparkGeometry = new THREE.SphereGeometry(0.035, 5, 5);

    constructor(
        private scene: THREE.Group,
        private maze: number[][],
        private readonly random: VisualRandomSource = SeededVisualRandom.forMaze('torches', maze)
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

        positions.forEach((position, index) => {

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
            torch.add(fireLight);

            // Position torch
            torch.position.set(
                position.x,
                0,
                position.z
            );

            this.scene.add(torch);
            this.torches.push(torch);

            // Create sparks
            const sparks: Spark[] = [];

            for (let i = 0; i < 5; i++) {

                const sparkMaterial = new THREE.MeshBasicMaterial({
                    color: 0xffa533,
                    transparent: true,
                    opacity: 0
                });

                const spark = new THREE.Mesh(
                    this.sparkGeometry,
                    sparkMaterial
                );

                spark.visible = false;
                torch.add(spark);

                sparks.push({
                    mesh: spark,
                    velocity: new THREE.Vector3(),
                    life: 0,
                    maxLife: 1
                });
            }

            this.effects.push({
                flame,
                innerFlame,
                light: fireLight,
                phase: index * 1.7,
                sparks
            });
        });
    }

    // Update fire animation every frame
    update(delta: number): void {

        const time = performance.now() * 0.001;

        this.effects.forEach((effect) => {

            const { flame, innerFlame, light, phase, sparks } = effect;

            // Outer flame flickering
            const flicker = Math.sin(time * 9 + phase);
            const flicker2 = Math.sin(time * 15 + phase * 2);

            flame.scale.set(
                1 + flicker * 0.12,
                1 + flicker2 * 0.18,
                1 + flicker * 0.12
            );

            flame.rotation.z = Math.sin(time * 7 + phase) * 0.12;
            flame.rotation.x = Math.cos(time * 8 + phase) * 0.08;

            // Inner flame movement
            innerFlame.scale.set(
                1 + flicker2 * 0.15,
                1 + flicker * 0.2,
                1 + flicker2 * 0.15
            );

            innerFlame.rotation.z = -flame.rotation.z * 1.5;

            // Light intensity flickering
            light.intensity =
                3.5 +
                Math.sin(time * 12 + phase) * 0.5 +
                Math.sin(time * 19 + phase) * 0.25;

            // Update sparks
            sparks.forEach((spark) => {

                if (spark.life > 0) {

                    spark.life -= delta;

                    spark.mesh.position.addScaledVector(
                        spark.velocity,
                        delta
                    );

                    const progress = 1 - spark.life / spark.maxLife;

                    const material = spark.mesh.material as THREE.MeshBasicMaterial;
                    material.opacity = 1 - progress;

                    spark.mesh.scale.setScalar(
                        1 - progress * 0.7
                    );

                    if (spark.life <= 0) {
                        spark.mesh.visible = false;
                    }

                } else if (this.random.next() < delta * 3) {

                    // Spawn a new spark
                    spark.life = 0.5 + this.random.next() * 0.6;
                    spark.maxLife = spark.life;

                    spark.mesh.position.set(
                        (this.random.next() - 0.5) * 0.2,
                        4.6,
                        (this.random.next() - 0.5) * 0.2
                    );

                    spark.velocity.set(
                        (this.random.next() - 0.5) * 0.5,
                        0.8 + this.random.next() * 0.8,
                        (this.random.next() - 0.5) * 0.5
                    );

                    spark.mesh.visible = true;
                }
            });
        });
    }
}
