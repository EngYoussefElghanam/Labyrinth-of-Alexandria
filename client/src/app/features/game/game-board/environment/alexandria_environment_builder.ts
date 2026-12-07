
import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { Water } from 'three/addons/objects/Water.js';

export class AlexandriaEnvironmentBuilder {

    private loader = new GLTFLoader();
    private water?: Water;

    constructor(
        private scene: THREE.Scene,
        private maze: number[][]
    ) { }

    // =====================================
    // CREATE ENVIRONMENT
    // =====================================

    createEnvironment(): void {

        const rows = this.maze.length;
        const cols = this.maze[0].length;

        const cellSize = 2;

        const mazeWidth = cols * cellSize;
        const mazeDepth = rows * cellSize;

        const centerX = ((cols - 1) * cellSize) / 2;
        const centerZ = ((rows - 1) * cellSize) / 2;

        const islandSize = Math.max(
            mazeWidth,
            mazeDepth
        ) + 30;

        // Mediterranean Sea
        this.createSea(centerX, centerZ, islandSize);

        // Old sandy island with surrounding rocks
        this.createIsland(
            centerX,
            centerZ,
            islandSize
        );

        // Arabian dhow
        this.loadDhow(
            centerX,
            centerZ,
            islandSize
        );

        // Lighthouse of Alexandria
        this.loadLighthouse(
            centerX,
            centerZ - mazeDepth / 2 - 8
        );
        // Desert palm trees
        this.loadPalmTrees(
            centerX,
            centerZ,
            islandSize
        );
    }

    // =====================================
    // MEDITERRANEAN SEA
    // =====================================

    private createSea(
        centerX: number,
        centerZ: number,
        islandSize: number
    ): void {

        const textureLoader = new THREE.TextureLoader();

        const waterNormals = textureLoader.load(
            '/textures/water/waternormals.jpg'
        );

        waterNormals.wrapS = THREE.RepeatWrapping;
        waterNormals.wrapT = THREE.RepeatWrapping;

        const seaSize = islandSize + 220;

        const waterGeometry = new THREE.PlaneGeometry(
            seaSize,
            seaSize
        );

        this.water = new Water(
            waterGeometry,
            {
                textureWidth: 512,
                textureHeight: 512,

                waterNormals,

                sunDirection: new THREE.Vector3(
                    -1,
                    0.5,
                    -0.5
                ).normalize(),

                sunColor: 0xffd18a,
                waterColor: 0x173b58,

                distortionScale: 3.2,

                fog: this.scene.fog !== undefined
            }
        );

        this.water.rotation.x = -Math.PI / 2;

        this.water.position.set(
            centerX,
            -1.2,
            centerZ
        );

        this.scene.add(this.water);
    }

    // =====================================
    // UPDATE SEA ANIMATION
    // =====================================

    update(delta: number): void {

        if (!this.water) return;

        this.water.material.uniforms['time'].value += delta;
    }

    // =====================================
    // CREATE OLD SANDY ISLAND
    // =====================================

    private createIsland(
        centerX: number,
        centerZ: number,
        size: number
    ): void {

        // Sandy island ground
        const sandGeometry = new THREE.BoxGeometry(
            size,
            1,
            size
        );

        const sandMaterial = new THREE.MeshStandardMaterial({
            color: 0xc2a078,
            roughness: 0.95,
            metalness: 0
        });

        const island = new THREE.Mesh(
            sandGeometry,
            sandMaterial
        );

        island.position.set(
            centerX,
            -0.5,
            centerZ
        );

        island.castShadow = true;
        island.receiveShadow = true;

        this.scene.add(island);

        // Surrounding rocks
        this.createIslandRocks(
            centerX,
            centerZ,
            size
        );
    }

    // =====================================
    // CREATE ISLAND ROCKS
    // =====================================

    private createIslandRocks(
        centerX: number,
        centerZ: number,
        size: number
    ): void {

        const rockGeometry = new THREE.DodecahedronGeometry(
            1,
            1
        );

        const rockMaterial = new THREE.MeshStandardMaterial({
            color: 0x625348,
            roughness: 0.96,
            flatShading: true
        });

        const halfSize = size / 2;

        const rocksPerSide = Math.ceil(size / 3);

        for (let i = 0; i <= rocksPerSide; i++) {

            const t = -halfSize +
                (i / rocksPerSide) * size;

            // North side
            this.addIslandRock(
                centerX + t,
                centerZ - halfSize,
                i,
                rockGeometry,
                rockMaterial
            );

            // South side
            this.addIslandRock(
                centerX + t,
                centerZ + halfSize,
                i + 100,
                rockGeometry,
                rockMaterial
            );

            // West side
            this.addIslandRock(
                centerX - halfSize,
                centerZ + t,
                i + 200,
                rockGeometry,
                rockMaterial
            );

            // East side
            this.addIslandRock(
                centerX + halfSize,
                centerZ + t,
                i + 300,
                rockGeometry,
                rockMaterial
            );
        }
    }

    // =====================================
    // CREATE ONE ROCK
    // =====================================

    private addIslandRock(
        x: number,
        z: number,
        index: number,
        geometry: THREE.BufferGeometry,
        material: THREE.Material
    ): void {

        const rock = new THREE.Mesh(
            geometry,
            material
        );

        const variation = Math.sin(index * 2.4);

        const scale = 0.8 +
            (Math.sin(index * 1.7) + 1) * 0.55;

        rock.scale.set(
            scale * 1.4,
            scale * 0.8,
            scale
        );

        rock.position.set(
            x + variation * 0.6,
            -0.15,
            z + Math.cos(index * 1.8) * 0.6
        );

        rock.rotation.set(
            index * 0.3,
            index * 0.7,
            index * 0.2
        );

        rock.castShadow = true;
        rock.receiveShadow = true;

        this.scene.add(rock);
    }

    // =====================================
    // LOAD LIGHTHOUSE
    // =====================================

    private loadLighthouse(
        x: number,
        z: number
    ): void {

        this.loader.load(
            '/models/lighthouse-of-alexandria.glb',

            (gltf) => {

                const lighthouse = gltf.scene;

                const box = new THREE.Box3().setFromObject(lighthouse);
                const size = box.getSize(new THREE.Vector3());

                const targetHeight = 22;

                lighthouse.scale.setScalar(
                    targetHeight / size.y
                );

                const scaledBox = new THREE.Box3().setFromObject(lighthouse);

                lighthouse.position.set(
                    x,
                    -scaledBox.min.y,
                    z
                );

                lighthouse.traverse((child) => {

                    if (child instanceof THREE.Mesh) {
                        child.castShadow = true;
                        child.receiveShadow = true;
                    }

                });

                this.scene.add(lighthouse);

                console.log('Lighthouse loaded successfully');
            },

            undefined,

            (error) => {
                console.error('Failed to load lighthouse:', error);
            }
        );
    }

    // =====================================
    // LOAD DESERT DATE PALMS
    // =====================================

    private loadPalmTrees(
        centerX: number,
        centerZ: number,
        islandSize: number
    ): void {

        // Positions around the island
        const positions = [
            // Left side
            { x: -0.42, z: -0.30, scale: 1.0, rotation: 0.4 },
            { x: -0.42, z: 0.00, scale: 0.85, rotation: 2.1 },
            { x: -0.42, z: 0.30, scale: 0.9, rotation: 1.2 },

            // Right side
            { x: 0.42, z: -0.30, scale: 0.9, rotation: 3.0 },
            { x: 0.42, z: 0.00, scale: 1.0, rotation: 0.8 },
            { x: 0.42, z: 0.30, scale: 0.85, rotation: 2.5 },

            // Front and back
            { x: 0.00, z: -0.43, scale: 0.75, rotation: 0.8 },
            { x: 0.00, z: 0.43, scale: 0.85, rotation: 2.5 }
        ];

        this.loader.load(
            '/models/mature-date-palm-tree.glb',

            (gltf) => {

                const originalPalm = gltf.scene;

                const originalBox = new THREE.Box3().setFromObject(originalPalm);
                const originalSize = originalBox.getSize(new THREE.Vector3());

                // Target palm height
                const targetHeight = 7;

                const baseScale = targetHeight / originalSize.y;

                positions.forEach((pos) => {

                    // Clone the loaded model
                    const palm = originalPalm.clone(true);

                    palm.scale.setScalar(baseScale * pos.scale);

                    // Calculate bounds after scaling
                    const box = new THREE.Box3().setFromObject(palm);

                    // Place palm around island edges
                    const x = centerX + pos.x * islandSize;
                    const z = centerZ + pos.z * islandSize;

                    palm.position.set(
                        x,
                        -box.min.y,
                        z
                    );

                    palm.rotation.y = pos.rotation;

                    palm.traverse((child) => {

                        if (child instanceof THREE.Mesh) {
                            child.castShadow = true;
                            child.receiveShadow = true;
                        }

                    });

                    this.scene.add(palm);
                });

                console.log('Date palm trees loaded successfully');
            },

            undefined,

            (error) => {
                console.error('Failed to load date palm trees:', error);
            }
        );
    }

    // =====================================
    // LOAD ARABIAN DHOW
    // =====================================

    private loadDhow(
        centerX: number,
        centerZ: number,
        islandSize: number
    ): void {

        this.loader.load(
            '/models/arabian-dhow.glb',

            (gltf) => {

                const dhow = gltf.scene;

                // Measure original model dimensions
                const box = new THREE.Box3().setFromObject(dhow);
                const size = box.getSize(new THREE.Vector3());

                // Target boat length
                const targetLength = 14;

                const boatLength = Math.max(size.x, size.z);

                const scale = targetLength / boatLength;

                dhow.scale.setScalar(scale);

                // Recalculate bounds after scaling
                const scaledBox = new THREE.Box3().setFromObject(dhow);

                // Position outside the eastern side of the island
                const boatX = centerX - islandSize / 2 + 2;
                const boatZ = centerZ + 5;

                // Center boat horizontally and place it on water
                dhow.position.set(
                    boatX - (scaledBox.min.x + scaledBox.max.x) / 2,
                    -1.2 - scaledBox.min.y + 0.15,
                    boatZ - (scaledBox.min.z + scaledBox.max.z) / 2
                );

                // Rotate the dhow
                dhow.rotation.y = Math.PI / 2;

                dhow.traverse((child) => {

                    if (child instanceof THREE.Mesh) {
                        child.castShadow = true;
                        child.receiveShadow = true;
                    }

                });

                this.scene.add(dhow);

                console.log('Arabian dhow loaded successfully');
                console.log('Dhow dimensions:', size);
            },

            undefined,

            (error) => {
                console.error('Failed to load Arabian dhow:', error);
            }
        );
    }
}
