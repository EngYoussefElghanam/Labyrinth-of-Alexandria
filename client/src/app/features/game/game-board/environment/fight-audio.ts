import { getFightAssets } from './fight-assets';

/** Optional one-shot companion sound, synchronized to the visual fight lifecycle. */
export class FightAudio {
    private audio?: HTMLAudioElement;
    private source?: string;
    private allowed = true;
    private active = false;
    private elapsed = 0;
    private failed = false;

    constructor(private readonly createAudio: () => HTMLAudioElement = () => new Audio()) {}

    prepare(heroModelPath: string): void {
        const source = getFightAssets(heroModelPath)?.sound;
        if (source === this.source) return;
        this.dispose();
        if (!source) return;
        const audio = this.createAudio();
        this.audio = audio;
        this.source = source;
        this.failed = false;
        audio.preload = 'auto';
        audio.loop = false;
        audio.volume = 0.65;
        audio.onerror = () => {
            if (this.audio === audio) this.failed = true;
        };
        audio.src = source;
    }

    start(heroModelPath: string): void {
        this.prepare(heroModelPath);
        this.stop();
        this.active = true;
        this.playAtElapsed();
    }

    /** Advance only while the visual animation advances, even when muted. */
    update(delta: number): void {
        if (this.active) this.elapsed += delta;
    }

    setAllowed(allowed: boolean): void {
        if (allowed === this.allowed) return;
        this.allowed = allowed;
        if (!allowed) this.audio?.pause();
        else this.playAtElapsed();
    }

    private playAtElapsed(): void {
        const audio = this.audio;
        if (!audio || !this.active || !this.allowed || this.failed) return;
        if (Number.isFinite(audio.duration) && this.elapsed >= audio.duration) return;
        // A missing file, blocked autoplay or unavailable metadata must never
        // interrupt the animation or the authoritative death/respawn sequence.
        try {
            audio.currentTime = this.elapsed;
            void audio.play().catch(() => undefined);
        } catch {
            // Optional effect: gameplay is always allowed to continue.
        }
    }

    stop(): void {
        this.active = false;
        this.elapsed = 0;
        if (this.audio) {
            this.audio.pause();
            try { this.audio.currentTime = 0; } catch { /* not seekable yet */ }
        }
    }

    dispose(): void {
        this.stop();
        if (this.audio) {
            this.audio.onerror = null;
            this.audio.removeAttribute('src');
            this.audio.load();
        }
        this.audio = undefined;
        this.source = undefined;
        this.failed = false;
    }
}
