import { describe, expect, it, vi } from 'vitest';
import { FightAudio } from './fight-audio';

function fixture() {
    const media = {
        src: '', preload: '', loop: false, volume: 1, currentTime: 0, duration: 3,
        onerror: null as (() => void) | null,
        play: vi.fn(async () => {}), pause: vi.fn(), load: vi.fn(),
        removeAttribute: vi.fn()
    };
    const sound = new FightAudio(() => media as unknown as HTMLAudioElement);
    return { sound, media };
}

describe('Companion fight audio', () => {
    it.each([
        ['hero1', 'peacock'], ['hero2', 'owl'], ['hero3', 'eagle'], ['hero4', 'parrot']
    ])('maps %s to its own %s sound', (hero, bird) => {
        const { sound, media } = fixture();
        const path = `/models/${hero}.glb`;
        sound.prepare(path);
        expect(media.src).toBe(`/audio/fight/${bird}.mp3`);
        expect(media.play).not.toHaveBeenCalled();
        sound.start(path);
        expect(media.play).toHaveBeenCalledTimes(1);
        expect(media.currentTime).toBe(0);
        expect(media.loop).toBe(false);
    });

    it('resumes at the visual timeline rather than playing from the start', () => {
        const { sound, media } = fixture();
        sound.start('/models/hero2.glb');
        sound.update(0.5);
        sound.setAllowed(false);
        sound.update(0.75); // muted but the animation continues
        sound.setAllowed(true);
        expect(media.currentTime).toBe(1.25);
        expect(media.play).toHaveBeenCalledTimes(2);
        sound.setAllowed(true);
        expect(media.play).toHaveBeenCalledTimes(2);
    });

    it('does not start while muted, replay after a short clip or leak into the next fight', () => {
        const { sound, media } = fixture();
        sound.setAllowed(false);
        sound.start('/models/hero4.glb');
        expect(media.play).not.toHaveBeenCalled();
        media.duration = 0.5;
        sound.update(1);
        sound.setAllowed(true);
        expect(media.play).not.toHaveBeenCalled();
        sound.stop();
        expect(media.currentTime).toBe(0);
        sound.start('/models/hero4.glb');
        expect(media.play).toHaveBeenCalledTimes(1);
        sound.dispose();
        expect(media.removeAttribute).toHaveBeenCalledWith('src');
        sound.setAllowed(false);
        sound.setAllowed(true);
        expect(media.play).toHaveBeenCalledTimes(1);
    });

    it('silently ignores missing audio', () => {
        const { sound, media } = fixture();
        sound.prepare('/models/hero3.glb');
        media.onerror?.();
        sound.start('/models/hero3.glb');
        expect(media.play).not.toHaveBeenCalled();
    });

    it('handles a rejected play promise without interrupting the fight', async () => {
        const { sound, media } = fixture();
        media.play.mockImplementation(async () => { throw new Error('Autoplay denied'); });
        sound.start('/models/hero2.glb');
        await Promise.resolve();
        sound.stop();
        expect(media.currentTime).toBe(0);
    });
});
