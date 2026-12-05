
import * as THREE from 'three';

export class MazeBuilder {

    constructor(
        private scene: THREE.Scene,
        private current_maze: number[][]
    ) { }

    createMaze(): void {

        const rows = this.current_maze.length;
        const cols = this.current_maze[0].length;

        const cellSize = 2;
        const wallHeight = 2;

        // Floor
        const floorGeometry = new THREE.BoxGeometry(
            cellSize,
            0.2,
            cellSize
        );

        // Floor materials with subtle color variations
        const floorMaterials = [
            new THREE.MeshStandardMaterial({
                color: 0xc6a77b,
                roughness: 1
            }),

            new THREE.MeshStandardMaterial({
                color: 0xbda078,
                roughness: 1
            }),

            new THREE.MeshStandardMaterial({
                color: 0xcbb18a,
                roughness: 1
            }),

            new THREE.MeshStandardMaterial({
                color: 0xb89970,
                roughness: 1
            })
        ];

        // Main wall body
        const wallGeometry = new THREE.BoxGeometry(
            cellSize,
            wallHeight - 0.2,
            cellSize
        );

        // Horizontal stone joints
        const horizontalJointZ = new THREE.BoxGeometry(
            cellSize,
            0.035,
            0.025
        );

        const horizontalJointX = new THREE.BoxGeometry(
            0.025,
            0.035,
            cellSize
        );

        // Vertical stone joints
        const verticalJointZ = new THREE.BoxGeometry(
            0.035,
            0.55,
            0.025
        );

        const verticalJointX = new THREE.BoxGeometry(
            0.025,
            0.55,
            0.035
        );

        // Joint material
        const jointMaterial = new THREE.MeshStandardMaterial({
            color: 0x594735,
            roughness: 1
        });

        // Stone relief geometry
        const reliefGeometry = new THREE.BoxGeometry(
            0.45,
            0.18,
            0.06
        );

        const reliefMaterial = new THREE.MeshStandardMaterial({
            color: 0x70583d,
            roughness: 1
        });

        // Upper wall decoration
        const wallCapGeometry = new THREE.BoxGeometry(
            cellSize + 0.08,
            0.2,
            cellSize + 0.08
        );

        const wallMaterials = [
            new THREE.MeshStandardMaterial({
                color: 0x967653,
                roughness: 0.95
            }),
            new THREE.MeshStandardMaterial({
                color: 0xa48660,
                roughness: 0.95
            }),
            new THREE.MeshStandardMaterial({
                color: 0x887052,
                roughness: 0.95
            })

        ];

        // Dark brown wall cap
        const capMaterial = new THREE.MeshStandardMaterial({
            color: 0x4b2e1c,
            roughness: 0.9,
            metalness: 0.05
        });
        const capJointMaterial = new THREE.MeshStandardMaterial({
            color: 0x24160f,
            roughness: 1
        });

        for (let row = 0; row < rows; row++) {

            for (let col = 0; col < cols; col++) {

                const cell = this.current_maze[row][col];

                // Create floor
                const floorMaterialIndex =
                    (row * cols + col) % floorMaterials.length;

                const floor = new THREE.Mesh(
                    floorGeometry,
                    floorMaterials[floorMaterialIndex]
                );

                floor.position.set(
                    col * cellSize,
                    -0.1,
                    row * cellSize
                );

                floor.receiveShadow = true;

                this.scene.add(floor);

                // Create wall
                if (cell === 1) {

                    const wallGroup = new THREE.Group();

                    const materialIndex =
                        (row * cols + col) % wallMaterials.length;

                    // Main stone block
                    const wallBody = new THREE.Mesh(
                        wallGeometry,
                        wallMaterials[materialIndex]
                    );

                    wallBody.position.y = 0.9;

                    wallBody.castShadow = true;
                    wallBody.receiveShadow = true;

                    wallGroup.add(wallBody);

                    // Horizontal joints: front and back
                    for (const z of [-1.015, 1.015]) {

                        for (const y of [0.6, 1.2]) {

                            const joint = new THREE.Mesh(
                                horizontalJointZ,
                                jointMaterial
                            );

                            joint.position.set(0, y, z);

                            wallGroup.add(joint);
                        }
                    }

                    // Horizontal joints: left and right
                    for (const x of [-1.015, 1.015]) {

                        for (const y of [0.6, 1.2]) {

                            const joint = new THREE.Mesh(
                                horizontalJointX,
                                jointMaterial
                            );

                            joint.position.set(x, y, 0);

                            wallGroup.add(joint);
                        }
                    }

                    // Vertical joints
                    const offset = (row + col) % 2 === 0 ? -0.35 : 0.35;

                    for (const z of [-1.015, 1.015]) {

                        for (const y of [0.3, 0.9, 1.5]) {

                            const joint = new THREE.Mesh(
                                verticalJointZ,
                                jointMaterial
                            );

                            joint.position.set(offset, y, z);

                            wallGroup.add(joint);
                        }
                    }

                    for (const x of [-1.015, 1.015]) {

                        for (const y of [0.3, 0.9, 1.5]) {

                            const joint = new THREE.Mesh(
                                verticalJointX,
                                jointMaterial
                            );

                            joint.position.set(x, y, offset);

                            joint.castShadow = true;
                            joint.receiveShadow = true;

                            wallGroup.add(joint);
                        }
                    }


                    // Upper decorative stone cap
                    const wallCap = new THREE.Mesh(
                        wallCapGeometry,
                        capMaterial
                    );

                    wallCap.position.y = 1.8;
                    wallCap.castShadow = true;
                    wallCap.receiveShadow = true;

                    wallGroup.add(wallCap);


                    const capJointGeometryHorizontal = new THREE.BoxGeometry(
                        2.08,
                        0.025,
                        0.015
                    );

                    const capJointGeometryVertical = new THREE.BoxGeometry(
                        0.015,
                        0.2,
                        0.025
                    );

                    // Horizontal joints on front and back
                    for (const z of [-1.045, 1.045]) {
                        const joint = new THREE.Mesh(
                            capJointGeometryHorizontal,
                            capJointMaterial
                        );

                        joint.position.set(0, 1.8, z);
                        joint.castShadow = true;

                        wallGroup.add(joint);
                    }

                    // Horizontal joints on left and right
                    for (const x of [-1.045, 1.045]) {
                        const joint = new THREE.Mesh(
                            new THREE.BoxGeometry(0.015, 0.025, 2.08),
                            capJointMaterial
                        );

                        joint.position.set(x, 1.8, 0);
                        joint.castShadow = true;

                        wallGroup.add(joint);
                    }

                    // Vertical joints on all four sides
                    const capOffset = (row + col) % 2 === 0 ? -0.35 : 0.35;

                    for (const z of [-1.045, 1.045]) {
                        const joint = new THREE.Mesh(
                            capJointGeometryVertical,
                            capJointMaterial
                        );

                        joint.position.set(capOffset, 1.8, z);
                        joint.castShadow = true;

                        wallGroup.add(joint);
                    }

                    for (const x of [-1.045, 1.045]) {
                        const joint = new THREE.Mesh(
                            new THREE.BoxGeometry(0.025, 0.2, 0.015),
                            capJointMaterial
                        );

                        joint.position.set(x, 1.8, capOffset);
                        joint.castShadow = true;

                        wallGroup.add(joint);
                    }

                    // Top surface joints
                    const topJointMaterial = new THREE.MeshStandardMaterial({
                        color: 0x24160f,
                        roughness: 1
                    });

                    // Horizontal line on top surface
                    const topHorizontalJoint = new THREE.Mesh(
                        new THREE.BoxGeometry(2.08, 0.015, 0.025),
                        topJointMaterial
                    );

                    topHorizontalJoint.position.set(0, 1.905, 0);
                    topHorizontalJoint.castShadow = true;

                    wallGroup.add(topHorizontalJoint);

                    // Vertical line on top surface
                    const topVerticalJoint = new THREE.Mesh(
                        new THREE.BoxGeometry(0.025, 0.015, 2.08),
                        topJointMaterial
                    );

                    topVerticalJoint.position.set(0, 1.905, 0);
                    topVerticalJoint.castShadow = true;

                    wallGroup.add(topVerticalJoint);




                    // Decorative stone relief

                    // Front relief
                    const frontRelief = new THREE.Mesh(
                        reliefGeometry,
                        reliefMaterial
                    );

                    frontRelief.position.set(0, 0.9, 1.035);

                    frontRelief.castShadow = true;

                    wallGroup.add(frontRelief);

                    // Back relief
                    const backRelief = new THREE.Mesh(
                        reliefGeometry,
                        reliefMaterial
                    );

                    backRelief.position.set(0, 0.9, -1.035);

                    backRelief.rotation.y = Math.PI;

                    backRelief.castShadow = true;

                    wallGroup.add(backRelief);

                    // Right relief
                    const rightRelief = new THREE.Mesh(
                        reliefGeometry,
                        reliefMaterial
                    );

                    rightRelief.position.set(1.035, 0.9, 0);

                    rightRelief.rotation.y = Math.PI / 2;

                    rightRelief.castShadow = true;

                    wallGroup.add(rightRelief);

                    // Left relief
                    const leftRelief = new THREE.Mesh(
                        reliefGeometry,
                        reliefMaterial
                    );

                    leftRelief.position.set(-1.035, 0.9, 0);

                    leftRelief.rotation.y = -Math.PI / 2;

                    leftRelief.castShadow = true;

                    wallGroup.add(leftRelief);

                    wallGroup.position.set(
                        col * cellSize,
                        0,
                        row * cellSize
                    );

                    this.scene.add(wallGroup);
                }
            }
        }
    }
}
