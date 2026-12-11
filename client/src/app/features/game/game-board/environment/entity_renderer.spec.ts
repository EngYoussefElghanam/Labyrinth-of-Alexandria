import * as THREE from 'three';
import { describe, expect, it } from 'vitest';
import { GameStateDto, MazeLayoutDto } from '../../../../models/game.models';
import { EntityRenderer } from './entity_renderer';

const layout: MazeLayoutDto = { id: 'test', width: 8, height: 8, grid: [],
    entrance: { x: 0, y: 0 }, exits: [], portals: [] };
const state = (enemies: GameStateDto['enemies']): GameStateDto => ({
    id: 'game', mazeId: 'test', status: 'IN_PROGRESS', heroPosition: { x: 0, y: 0 },
    lives: 2, turnCount: 1, gemsCollected: 0, enemies, gems: [], elapsed: 0
});

describe('Enemy death reconciliation', () => {
    it('preserves the survivor model and replaces only the defeated model at its new cell', () => {
        const group = new THREE.Group();
        const renderer = new EntityRenderer(group, layout);
        renderer['enemyTemplate'] = { scene: new THREE.Group(), animations: [] };
        renderer.sync(state([{ x: 1, y: 0 }, { x: 4, y: 4 }]), true);
        const [defeated, survivor] = renderer['enemies'];
        renderer.syncDefeat(state([{ x: 7, y: 7 }, { x: 5, y: 4 }]), {
            enemyIndex: 0, collisionPosition: { x: 1, y: 0 }, replacementPosition: { x: 7, y: 7 }
        });
        const replacement = renderer['enemies'][0];
        expect(renderer['enemies'][1]).toBe(survivor);
        expect(replacement).not.toBe(defeated);
        expect(replacement.root.position.x).toBe(14);
        expect(replacement.root.visible).toBe(false);
        renderer.animateDefeat(0.5);
        expect(defeated.root.scale.x).toBe(0.5);
        renderer.update(1);
        expect(survivor.root.position.x).toBe(10);
        renderer.finishDefeat();
        expect(group.children).not.toContain(defeated.root);
        expect(replacement.root.visible).toBe(true);
    });

    it('removes the exact defeated slot even when there is no replacement', () => {
        const group = new THREE.Group();
        const renderer = new EntityRenderer(group, layout);
        renderer['enemyTemplate'] = { scene: new THREE.Group(), animations: [] };
        renderer.sync(state([{ x: 1, y: 0 }, { x: 4, y: 4 }]), true);
        const [defeated, survivor] = renderer['enemies'];
        renderer.syncDefeat(state([{ x: 5, y: 4 }]), {
            enemyIndex: 0, collisionPosition: { x: 1, y: 0 }
        });
        renderer.finishDefeat();
        expect(renderer['enemies']).toEqual([survivor]);
        expect(group.children).not.toContain(defeated.root);
    });
});
