import * as THREE from 'three';
import { describe, expect, it } from 'vitest';
import { MazeBuilder } from './maze_builder';

describe('MazeBuilder static batches', () => {
    it('keeps every floor and decorative wall part while reducing mesh count', () => {
        const root = new THREE.Group();
        root.position.z = 6;
        const group = new THREE.Group();
        root.add(group);
        const maze = Array.from({ length: 8 }, () => Array<number>(8).fill(1));
        maze[1][1] = 0;
        const builder = new MazeBuilder(group, maze);
        builder.createMaze();
        const batches = group.children.filter((o): o is THREE.InstancedMesh => o instanceof THREE.InstancedMesh);
        expect(batches.length).toBe(group.children.length);
        // 64 floors and 36 decorative parts per wall.
        expect(batches.reduce((sum, batch) => sum + batch.count, 0)).toBe(64 + 63 * 36);
        expect(batches.length).toBeLessThan(30);
        const floor = batches.find(batch => !batch.castShadow && batch.receiveShadow)!;
        const matrix = new THREE.Matrix4();
        floor.getMatrixAt(0, matrix);
        root.updateMatrixWorld(true);
        const position = new THREE.Vector3().setFromMatrixPosition(matrix).applyMatrix4(floor.matrixWorld);
        expect(position.y).toBeCloseTo(-0.1);
        expect(position.z).toBeCloseTo(6);
        builder.dispose();
        expect(group.children.length).toBe(0);
    });
});
