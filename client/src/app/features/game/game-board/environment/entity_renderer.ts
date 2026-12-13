import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { clone as cloneSkinned } from 'three/addons/utils/SkeletonUtils.js';
import { FightAudio } from './fight-audio';
import { getFightAssets } from './fight-assets';
import { EnemyDefeat, GameStateDto, MazeLayoutDto, PositionDto } from '../../../../models/game.models';

interface Template {
    scene: THREE.Group;
    animations: THREE.AnimationClip[];
}

interface EnemyView {
    root: THREE.Group;
    mixer?: THREE.AnimationMixer;
    target: THREE.Vector3;
    walk?: THREE.AnimationAction;
    idle?: THREE.AnimationAction;
    fight?: THREE.AnimationAction;
    moving: boolean;
}

/**
 * Draws everything the server owns besides the hero: enemies, gems and the
 * special cells (exit, well, loophole, entrance).
 * Call sync() with every new GameStateDto.
 */
export class EntityRenderer {

    private readonly cellSize = 2;
    private readonly loader = new GLTFLoader();

    private enemyTemplate?: Template;
    private gemTemplate?: Template;

    private enemies: EnemyView[] = [];
    private defeated?: { view: EnemyView; collision: EnemyDefeat; visualOffset: THREE.Vector3 };
    private replacement?: EnemyView;
    private mummyFightClip?: THREE.AnimationClip;
    private readonly duelTemplates = new Map<string, { template: Template; clip: THREE.AnimationClip }>();
    private readonly fightAudio = new FightAudio();
    private loadingFight = false;
    private loadingEnemy = false;

    /** Do not accept moves before the chosen fight and enemy model have settled. */
    get readyForMoves(): boolean {
        return !this.loadingFight && !this.loadingEnemy;
    }

    private sharedFight?: {
        root: THREE.Group;
        enemy: THREE.Group;
        mixer: THREE.AnimationMixer;
        action: THREE.AnimationAction;
    };
    private defeatAnimating = false;
    private gems = new Map<string, THREE.Object3D>();
    private pending?: GameStateDto;

    private readonly spinning: THREE.Object3D[] = [];
    private time = 0;
    private disposed = false;

    constructor(
        private group: THREE.Group,
        private layout: MazeLayoutDto,
        private markerGroup: THREE.Group = group
    ) { }

    /** Builds the static markers and loads the enemy and gem models. */
    init(heroModelPath = '/models/hero1.glb'): void {
        this.buildMarkers();

        this.loadingEnemy = true;
        this.loadTemplate('/models/Mummy_Enemy.glb', (t) => {
            this.enemyTemplate = t;
            if (this.pending) this.sync(this.pending, true);
            this.loadingEnemy = false;
        }, () => { this.loadingEnemy = false; });

        this.loadTemplate('/models/fight/mummy-fight.glb', (t) => {
            this.mummyFightClip = t.animations.find(animation => animation.name === 'MummyFight');
        });

        const assets = getFightAssets(heroModelPath);
        if (assets) {
            this.loadingFight = true;
            this.loadSharedFight(heroModelPath, assets.models);
            this.fightAudio.prepare(heroModelPath);
        }

        this.loadTemplate('/models/Gem.glb', (t) => {
            this.gemTemplate = t;
            if (this.pending) this.syncGems(this.pending.gems);
        });
    }

    private loadSharedFight(heroModelPath: string, paths: readonly string[], index = 0): void {
        if (this.disposed) return;
        if (index >= paths.length) {
            this.loadingFight = false;
            console.warn(`No combined fight asset for ${heroModelPath}; using the existing death fallback.`);
            return;
        }
        const next = () => this.loadSharedFight(heroModelPath, paths, index + 1);
        this.loadTemplate(paths[index], (template) => {
            const clip = template.animations.find(animation => animation.name === 'Fight' && animation.duration > 0);
            // A standalone hero GLB may also contain a clip called Fight.
            // Only accept the actual combined scene (both rigs).
            if (!clip || !template.scene.getObjectByName('Hero_HeroRig') ||
                !template.scene.getObjectByName('Mummy_MummyRig')) {
                next();
                return;
            }
            this.duelTemplates.set(heroModelPath, { template, clip });
            this.loadingFight = false;
        }, next);
    }

    setFightAudioAllowed(allowed: boolean): void {
        this.fightAudio.setAllowed(allowed);
    }

    private loadTemplate(path: string, done: (t: Template) => void, failed?: () => void): void {
        this.loader.load(
            path,
            (gltf) => {
                if (!this.disposed) done({ scene: gltf.scene, animations: gltf.animations });
            },
            undefined,
            (error) => {
                if (this.disposed) return;
                if (failed) failed();
                else console.error(`Error loading ${path}:`, error);
            }
        );
    }

    private world(p: PositionDto, y = 0): THREE.Vector3 {
        return new THREE.Vector3(p.x * this.cellSize, y, p.y * this.cellSize);
    }

    // ===== static special cells =====

    private buildMarkers(): void {
        const cs = this.cellSize;

        const exitMat = new THREE.MeshStandardMaterial({
            color: 0xffd35a, emissive: 0xc88a12, emissiveIntensity: 0.9, roughness: 0.4, metalness: 0.5
        });
        const wellMat = new THREE.MeshStandardMaterial({ color: 0x050507, roughness: 1 });
        const wellRimMat = new THREE.MeshStandardMaterial({ color: 0x4b2e1c, roughness: 0.9 });
        const portalMat = new THREE.MeshStandardMaterial({
            color: 0x9b6bff, emissive: 0x6a35e8, emissiveIntensity: 1.1, roughness: 0.3
        });
        const entranceMat = new THREE.MeshStandardMaterial({
            color: 0x6fd08c, emissive: 0x2f8f4a, emissiveIntensity: 0.5, roughness: 0.6
        });

        this.layout.grid.forEach((rowText, row) => {
            Array.from(rowText).forEach((symbol, col) => {
                const pos = new THREE.Vector3(col * cs, 0, row * cs);

                if (symbol === 'X') {
                    // Exit: golden pad, light beam and a point light
                    const pad = new THREE.Mesh(new THREE.CylinderGeometry(0.8, 0.8, 0.06, 32), exitMat);
                    pad.position.copy(pos).setY(0.03);
                    this.markerGroup.add(pad);

                    const beam = new THREE.Mesh(
                        new THREE.CylinderGeometry(0.55, 0.55, 3, 24, 1, true),
                        new THREE.MeshBasicMaterial({
                            color: 0xffd35a, transparent: true, opacity: 0.18,
                            side: THREE.DoubleSide, depthWrite: false
                        })
                    );
                    beam.position.copy(pos).setY(1.5);
                    this.markerGroup.add(beam);

                    const light = new THREE.PointLight(0xffc24a, 6, 6);
                    light.position.copy(pos).setY(1.2);
                    this.markerGroup.add(light);

                } else if (symbol === 'W') {
                    // Well: dark hole with a stone rim
                    const hole = new THREE.Mesh(new THREE.CylinderGeometry(0.7, 0.7, 0.04, 32), wellMat);
                    hole.position.copy(pos).setY(0.025);
                    this.markerGroup.add(hole);

                    const rim = new THREE.Mesh(new THREE.TorusGeometry(0.72, 0.09, 12, 32), wellRimMat);
                    rim.rotation.x = Math.PI / 2;
                    rim.position.copy(pos).setY(0.06);
                    this.markerGroup.add(rim);

                } else if (symbol === 'P') {
                    // Loophole: spinning purple ring
                    const ring = new THREE.Mesh(new THREE.TorusGeometry(0.62, 0.07, 12, 40), portalMat);
                    ring.rotation.x = Math.PI / 2;
                    ring.position.copy(pos).setY(0.12);
                    this.markerGroup.add(ring);
                    this.spinning.push(ring);

                    const light = new THREE.PointLight(0x8a5cff, 3, 4);
                    light.position.copy(pos).setY(0.8);
                    this.markerGroup.add(light);

                } else if (symbol === 'E') {
                    // Entrance: soft green pad
                    const pad = new THREE.Mesh(new THREE.CylinderGeometry(0.7, 0.7, 0.03, 32), entranceMat);
                    pad.position.copy(pos).setY(0.02);
                    this.markerGroup.add(pad);
                }
            });
        });
    }

    // ===== dynamic entities =====

    /** Matches the 3D scene to the authoritative server state. */
    sync(state: GameStateDto, snap = false): void {
        if (snap) this.finishDefeat();
        this.pending = state;
        this.syncEnemies(state.enemies, snap);
        this.syncGems(state.gems);
    }

    /** Scales a model so its height matches the wanted value. */
    private fitToHeight(object: THREE.Object3D, height: number): void {
        const size = new THREE.Box3().setFromObject(object).getSize(new THREE.Vector3());
        if (size.y > 0) object.scale.multiplyScalar(height / size.y);
    }

    private syncEnemies(positions: PositionDto[], snap: boolean): void {
        const template = this.enemyTemplate;
        if (!template) return;

        while (this.enemies.length < positions.length) {
            this.enemies.push(this.createEnemy(positions[this.enemies.length], template));
        }

        while (this.enemies.length > positions.length) {
            const view = this.enemies.pop()!;
            this.group.remove(view.root);
        }

        positions.forEach((p, i) => {
            const view = this.enemies[i];
            view.target.copy(this.world(p));
            if (snap) view.root.position.copy(view.target);
        });
    }

    private createEnemy(position: PositionDto, template: Template): EnemyView {
        const root = new THREE.Group();
        const model = cloneSkinned(template.scene) as THREE.Group;
        this.fitToHeight(model, 1.5);
        model.traverse((o) => { o.castShadow = true; });
        root.add(model);
        const view: EnemyView = { root, target: new THREE.Vector3(), moving: false };
        if (template.animations.length) {
            view.mixer = new THREE.AnimationMixer(model);
            const walk = template.animations.find(c => c.name === 'Walk');
            const idle = template.animations.find(c => c.name === 'Idle');
            if (walk) view.walk = view.mixer.clipAction(walk);
            if (idle) view.idle = view.mixer.clipAction(idle);
            (view.idle ?? view.walk)?.play();
        }
        root.position.copy(this.world(position));
        view.target.copy(root.position);
        this.group.add(root);
        return view;
    }

    /** Reconcile survivors normally, but never animate the dead model to its replacement's cell. */
    syncDefeat(state: GameStateDto, collision: EnemyDefeat): void {
        this.finishDefeat();
        this.pending = state;
        const template = this.enemyTemplate;
        if (!template || !this.enemies[collision.enemyIndex]) {
            this.sync(state, true);
            return;
        }
        const [view] = this.enemies.splice(collision.enemyIndex, 1);
        view.target.copy(this.world(collision.collisionPosition));
        this.defeated = { view, collision, visualOffset: new THREE.Vector3() };
        if (collision.replacementPosition) {
            this.replacement = this.createEnemy(collision.replacementPosition, template);
            this.replacement.root.visible = false;
            this.enemies.splice(collision.enemyIndex, 0, this.replacement);
        }
        this.syncEnemies(state.enemies, false);
        this.syncGems(state.gems);
    }

    /** Starts a hero-specific shared duel, or the separate mummy animation for other heroes. */
    startFight(
        heroForward: THREE.Vector3,
        heroModelPath: string,
        allowLegacyFight: boolean
    ): boolean | number {
        const defeated = this.defeated;
        const view = defeated?.view;
        if (!defeated || !view) return false;

        const forward = heroForward.clone().setY(0).normalize();
        if (forward.lengthSq() < 0.001) return false;

        const duel = this.duelTemplates.get(heroModelPath);
        const sharedTemplate = duel?.template;
        const sharedClip = duel?.clip;

        if (sharedTemplate && sharedClip) {
            this.finishFight();
            const root = cloneSkinned(sharedTemplate.scene) as THREE.Group;
            this.fitToHeight(root, 1.6);
            root.position.copy(this.world(defeated.collision.collisionPosition));
            root.rotation.y = Math.atan2(forward.x, forward.z);
            root.traverse(object => { object.castShadow = true; });

            const mixer = new THREE.AnimationMixer(root);
            const action = mixer.clipAction(sharedClip);
            action.reset().setLoop(THREE.LoopOnce, 1);
            action.clampWhenFinished = true;
            action.play();
            mixer.update(0);

            view.root.visible = false;
            this.group.add(root);
            this.sharedFight = { root, enemy: view.root, mixer, action };
            this.fightAudio.start(heroModelPath);
            return sharedClip.duration;
        }

        const clip = this.mummyFightClip;
        if (!allowLegacyFight || !clip || !view.mixer) return false;

        const spacing = 0.38;
        defeated.visualOffset.copy(forward).multiplyScalar(spacing);
        view.root.position.copy(this.world(defeated.collision.collisionPosition)).add(defeated.visualOffset);
        view.target.copy(view.root.position);
        view.root.rotation.y = Math.atan2(-forward.x, -forward.z);
        view.moving = false;
        view.mixer.stopAllAction();
        view.fight = view.mixer.clipAction(clip);
        view.fight.reset().setLoop(THREE.LoopOnce, 1);
        view.fight.clampWhenFinished = true;
        view.fight.setEffectiveWeight(1).play();
        this.fightAudio.start(heroModelPath);
        return true;
    }

    /** Removes the shared duel scene without revealing either defeated model. */
    finishFight(): void {
        this.fightAudio.stop();
        if (!this.sharedFight) return;
        this.sharedFight.action.stop();
        this.sharedFight.mixer.stopAllAction();
        this.group.remove(this.sharedFight.root);
        this.sharedFight = undefined;
    }

    animateDefeat(progress: number): void {
        this.defeatAnimating = true;
        const defeated = this.defeated;
        if (!defeated) return;
        const { view, collision } = defeated;
        view.root.position.copy(this.world(collision.collisionPosition)).add(defeated.visualOffset);
        view.root.rotation.z = -Math.PI / 2 * progress;
        view.root.scale.setScalar(Math.max(0.01, 1 - progress));
    }

    finishDefeat(): void {
        this.defeatAnimating = false;
        this.finishFight();
        if (this.defeated) {
            this.defeated.view.mixer?.stopAllAction();
            this.group.remove(this.defeated.view.root);
            this.defeated = undefined;
        }
        if (this.replacement) {
            this.replacement.root.visible = true;
            this.replacement = undefined;
        }
    }

    private syncGems(positions: PositionDto[]): void {
        const template = this.gemTemplate;
        if (!template) return;

        const wanted = new Set(positions.map(p => `${p.x},${p.y}`));

        // Remove gems the server no longer has (collected).
        for (const [key, obj] of this.gems) {
            if (!wanted.has(key)) {
                this.group.remove(obj);
                this.gems.delete(key);
            }
        }

        // Add gems that just spawned.
        for (const p of positions) {
            const key = `${p.x},${p.y}`;
            if (this.gems.has(key)) continue;

            const gem = cloneSkinned(template.scene) as THREE.Group;
            this.fitToHeight(gem, 0.7);

            const holder = new THREE.Group();
            holder.add(gem);
            holder.position.copy(this.world(p, 0.65));
            holder.userData['baseY'] = holder.position.y;

            this.group.add(holder);
            this.gems.set(key, holder);
        }
    }

    /** Per-frame animation: enemies glide to their cell, gems spin, portals rotate. */
    update(delta: number): void {
        this.time += delta;
        this.fightAudio.update(delta);
        this.sharedFight?.mixer.update(delta);

        const enemySpeed = 4;

        for (const view of [...this.enemies, ...(this.defeated ? [this.defeated.view] : [])]) {
            if (view === this.replacement || view.root === this.sharedFight?.enemy ||
                (view === this.defeated?.view && this.defeatAnimating)) continue;
            const toTarget = view.target.clone().sub(view.root.position);
            const dist = toTarget.length();
            const moving = dist > 0.01;

            if (moving) {
                const step = Math.min(dist, enemySpeed * delta);
                toTarget.normalize();
                view.root.position.addScaledVector(toTarget, step);

                // Face the walking direction.
                const wantedYaw = Math.atan2(toTarget.x, toTarget.z);
                const diff = THREE.MathUtils.euclideanModulo(
                    wantedYaw - view.root.rotation.y + Math.PI, Math.PI * 2
                ) - Math.PI;
                view.root.rotation.y += diff * Math.min(delta * 12, 1);
            }

            // Switch between Idle and Walk only when the state changes.
            if (!view.fight && view.walk && view.idle && moving !== view.moving) {
                view.moving = moving;
                const next = moving ? view.walk : view.idle;
                const prev = moving ? view.idle : view.walk;
                next.reset().fadeIn(0.15).play();
                prev.fadeOut(0.15);
            }

            view.mixer?.update(delta);
        }

        for (const gem of this.gems.values()) {
            gem.rotation.y += delta * 1.8;
            gem.position.y = (gem.userData['baseY'] as number) + Math.sin(this.time * 2.5) * 0.08;
        }

        for (const ring of this.spinning) {
            ring.rotation.z += delta * 1.5;
        }
    }

    dispose(): void {
        this.disposed = true;
        this.finishDefeat();
        this.fightAudio.dispose();
    }
}
