import * as THREE from 'three';
import { describe, expect, it, vi } from 'vitest';
import { PlayerController } from './player_controler';

describe('Server-confirmed hero death', () => {
    function player() {
        const controller = new PlayerController(new THREE.Group(), [[0, 0], [0, 0]], '/unused.glb', 0, 0);
        controller.player = new THREE.Group();
        vi.spyOn(controller, 'playAnimation').mockImplementation(() => {});
        return controller;
    }

    it('locks input during a clash, animates death, then returns to the entrance', async () => {
        const controller = player();
        const move = vi.fn(async () => ({ accepted: true, row: 0, col: 1, finalRow: 0, finalCol: 0,
            collisionPosition: { x: 1, y: 0 }, terminal: false }));
        controller.moveHandler = move;
        const finished = vi.fn();
        controller.onDeathFinished = finished;
        expect(controller.movePlayer(0, 1)).toBe(true);
        await Promise.resolve();
        controller.update(1); // reach the collision cell
        expect(controller.player.position.x).toBe(2);
        expect(controller.movePlayer(0, -1)).toBe(false);
        controller.update(0.2);
        expect(controller.player.scale.x).toBeLessThan(1);
        controller.update(0.3);
        expect(finished).toHaveBeenCalledTimes(1);
        expect(controller.player.position.x).toBe(0);
        expect(controller.player.scale.x).toBe(1);
        expect(controller.busy).toBe(false);
        expect(move).toHaveBeenCalledTimes(1);
    });

    it('handles a reply after the predicted walk has finished and blocks moves after game over', async () => {
        const controller = player();
        let resolve!: (value: { accepted: boolean; row: number; col: number; finalRow: number; finalCol: number;
            collisionPosition: { x: number; y: number }; terminal: boolean }) => void;
        controller.moveHandler = () => new Promise(r => { resolve = r; });
        controller.movePlayer(0, 1);
        controller.update(1);
        expect(controller.busy).toBe(true);
        resolve({ accepted: true, row: 0, col: 1, finalRow: 0, finalCol: 0,
            collisionPosition: { x: 1, y: 0 }, terminal: true });
        await Promise.resolve();
        controller.update(1);
        controller.update(1);
        expect(controller.busy).toBe(false);
        expect(controller.movePlayer(0, 1)).toBe(false);
        expect(controller.player.visible).toBe(false);
        controller.reset(0, 0);
        expect(controller.player.visible).toBe(true);
        expect(controller.movePlayer(0, 1)).toBe(true);
    });
});
