import * as THREE from 'three';
import { describe, expect, it, vi } from 'vitest';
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

    it.each([
        '/models/hero1.glb', '/models/hero2.glb', '/models/hero3.glb', '/models/hero4.glb'
    ])('never reveals the original mummy when the %s shared fight scene is removed', (heroPath) => {
        const group = new THREE.Group();
        const renderer = new EntityRenderer(group, layout);
        renderer['enemyTemplate'] = { scene: new THREE.Group(), animations: [] };
        const startSound = vi.spyOn(renderer['fightAudio'], 'start').mockImplementation(() => {});
        const clip = new THREE.AnimationClip('Fight', 3, []);
        renderer['duelTemplates'].set(heroPath, { template: { scene: new THREE.Group(), animations: [clip] }, clip });
        renderer.sync(state([{ x: 1, y: 0 }, { x: 4, y: 4 }]), true);
        const [defeated, survivor] = renderer['enemies'];
        renderer.syncDefeat(state([{ x: 7, y: 7 }, { x: 5, y: 4 }]), {
            enemyIndex: 0, collisionPosition: { x: 1, y: 0 }, replacementPosition: { x: 7, y: 7 }
        });
        const replacement = renderer['enemies'][0];
        expect(renderer.startFight(new THREE.Vector3(1, 0, 0), heroPath, false)).toBe(3);
        expect(startSound).toHaveBeenCalledTimes(1);
        expect(startSound).toHaveBeenCalledWith(heroPath);
        const duel = renderer['sharedFight']!.root;
        expect(group.children).toContain(duel);
        expect(defeated.root.visible).toBe(false);
        expect(replacement.root.visible).toBe(false);
        renderer.update(1);
        expect(survivor.root.position.x).toBe(10);
        expect(defeated.root.visible).toBe(false);
        renderer.finishDefeat();
        expect(group.children).not.toContain(duel);
        expect(group.children).not.toContain(defeated.root);
        expect(defeated.root.visible).toBe(false);
        expect(replacement.root.visible).toBe(true);
    });
});


describe('Combined fight loading', () => {
    const hero = '/models/hero3.glb';
    const paths = ['/models/fight/hero3-mummy-fight.glb', '/models/fight/hero3-fight.glb'];
    const combined = () => {
        const scene = new THREE.Group();
        for (const name of ['Hero_HeroRig', 'Mummy_MummyRig']) {
            const rig = new THREE.Group();
            rig.name = name;
            scene.add(rig);
        }
        return { scene, animations: [new THREE.AnimationClip('Fight', 3, [])] };
    };

    it('loads Hero 3 from the canonical file and unblocks movement', () => {
        const renderer = new EntityRenderer(new THREE.Group(), layout);
        renderer['loadingFight'] = true;
        renderer['loadTemplate'] = (path, done) => {
            expect(path).toBe(paths[0]);
            expect(renderer.readyForMoves).toBe(false);
            done(combined());
        };
        renderer['loadSharedFight'](hero, paths);
        expect(renderer.readyForMoves).toBe(true);
        expect(renderer['duelTemplates'].get(hero)?.clip.duration).toBe(3);
    });

    it('rejects a standalone Fight clip and uses a valid old filename', () => {
        const renderer = new EntityRenderer(new THREE.Group(), layout);
        renderer['loadingFight'] = true;
        const visited: string[] = [];
        renderer['loadTemplate'] = (path, done) => {
            visited.push(path);
            done(path === paths[0]
                ? { scene: new THREE.Group(), animations: [new THREE.AnimationClip('Fight', 3, [])] }
                : combined());
        };
        renderer['loadSharedFight'](hero, paths);
        expect(visited).toEqual(paths);
        expect(renderer['duelTemplates'].has(hero)).toBe(true);
        expect(renderer.readyForMoves).toBe(true);
    });

    it('does not lock the game when both filenames are missing', () => {
        const renderer = new EntityRenderer(new THREE.Group(), layout);
        renderer['loadingFight'] = true;
        const visited: string[] = [];
        renderer['loadTemplate'] = (path, _done, failed) => {
            visited.push(path);
            failed?.();
        };
        renderer['loadSharedFight'](hero, paths);
        expect(visited).toEqual(paths);
        expect(renderer.readyForMoves).toBe(true);
        expect(renderer['duelTemplates'].has(hero)).toBe(false);
    });
});
