import * as THREE from 'three';
import { describe, expect, it, vi } from 'vitest';
import { PlayerController } from './player_controler';
import { CameraController } from '../camera_controller';

describe('Server-confirmed hero death', () => {
    function player(model = '/unused.glb') {
        const controller = new PlayerController(new THREE.Group(), [[0, 0], [0, 0]], model, 0, 0);
        controller.player = new THREE.Group();
        vi.spyOn(controller, 'playAnimation').mockImplementation(() => {});
        return controller;
    }

    it('blocks movement while selected duel assets load, then permits it', () => {
        const controller = player('/models/hero3.glb');
        controller.moveHandler = vi.fn(async () => null);
        controller.canRequestMove = () => false;
        expect(controller.movePlayer(0, 1)).toBe(false);
        expect(controller.moveHandler).not.toHaveBeenCalled();
        controller.canRequestMove = () => true;
        expect(controller.movePlayer(0, 1)).toBe(true);
        expect(controller.moveHandler).toHaveBeenCalledTimes(1);
    });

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
        expect(controller.player.position.x).toBe(2); // no terminal respawn
        controller.reset(0, 0);
        expect(controller.player.visible).toBe(true);
        expect(controller.movePlayer(0, 1)).toBe(true);
    });

    for (const terminal of [false, true]) {
        it(`keeps the shared-fight hero hidden across camera updates; terminal=${terminal}`, async () => {
            const controller = player('/models/hero1.glb');
            const camera = new CameraController(new THREE.PerspectiveCamera(), new THREE.Group(), controller, 2, 2);
            controller.moveHandler = async () => ({ accepted: true, row: 0, col: 1,
                finalRow: 0, finalCol: terminal ? 1 : 0,
                collisionPosition: { x: 1, y: 0 }, terminal });
            controller.onFightStart = () => 3;
            controller.onDeathFinished = vi.fn(() => {
                expect(controller.player.visible).toBe(false);
                expect(controller.player.position.x).toBe(2);
            });
            const arrived = vi.fn();
            controller.onArrived = arrived;
            controller.movePlayer(0, 1);
            await Promise.resolve();
            controller.update(1);
            expect(controller.player.visible).toBe(false);
            for (let i = 0; i < 4; i++) {
                camera.update(0.1);
                expect(controller.player.visible).toBe(false);
                camera.nextMode();
            }
            controller.update(2.9);
            expect(controller.busy).toBe(true);
            expect(arrived).not.toHaveBeenCalled();
            controller.update(0.2);
            camera.update(0.1);
            expect(controller.busy).toBe(false);
            expect(controller.player.visible).toBe(!terminal);
            expect(controller.player.position.x).toBe(terminal ? 2 : 0);
            expect(controller.onDeathFinished).toHaveBeenCalledTimes(1);
            expect(arrived).toHaveBeenCalledTimes(1);
        });
    }

    it('does not reveal the respawned hero in first-person view', async () => {
        const controller = player('/models/hero1.glb');
        controller.moveHandler = async () => ({ accepted: true, row: 0, col: 1,
            finalRow: 0, finalCol: 0, collisionPosition: { x: 1, y: 0 }, terminal: false });
        controller.onFightStart = () => 3;
        controller.movePlayer(0, 1);
        await Promise.resolve();
        controller.update(1);
        controller.setCameraVisibility(false);
        controller.update(3);
        expect(controller.player.position.x).toBe(0);
        expect(controller.player.visible).toBe(false);
        controller.setCameraVisibility(true);
        expect(controller.player.visible).toBe(true);
    });

    it('cancels a duel cleanly on restart', async () => {
        const controller = player('/models/hero1.glb');
        controller.moveHandler = async () => ({ accepted: true, row: 0, col: 1,
            finalRow: 0, finalCol: 0, collisionPosition: { x: 1, y: 0 }, terminal: false });
        controller.onFightStart = () => 3;
        controller.onDeathFinished = vi.fn();
        controller.movePlayer(0, 1);
        await Promise.resolve();
        controller.update(1);
        expect(controller.player.visible).toBe(false);
        controller.reset(0, 0);
        expect(controller.onDeathFinished).toHaveBeenCalledTimes(1);
        expect(controller.player.visible).toBe(true);
        expect(controller.busy).toBe(false);
    });
});
