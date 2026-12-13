/** Canonical combined-duel assets and supported older filenames. */
export interface FightAssets {
    readonly models: readonly string[];
    readonly sound: string;
}

const assets: Readonly<Record<string, FightAssets>> = {
    '/models/hero1.glb': {
        models: ['/models/fight/hero-mummy-fight.glb', '/models/fight/hero1-fight.glb'],
        sound: '/audio/fight/peacock.mp3'
    },
    '/models/hero2.glb': {
        models: ['/models/fight/hero2-mummy-fight.glb', '/models/fight/hero2-fight.glb'],
        sound: '/audio/fight/owl.mp3'
    },
    '/models/hero3.glb': {
        models: ['/models/fight/hero3-mummy-fight.glb', '/models/fight/hero3-fight.glb'],
        sound: '/audio/fight/eagle.mp3'
    },
    '/models/hero4.glb': {
        models: ['/models/fight/hero4-mummy-fight.glb', '/models/fight/hero4-fight.glb'],
        sound: '/audio/fight/parrot.mp3'
    }
};

export function getFightAssets(heroModelPath: string): FightAssets | undefined {
    return Object.hasOwn(assets, heroModelPath) ? assets[heroModelPath] : undefined;
}
