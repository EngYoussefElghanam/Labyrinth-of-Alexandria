# Combined fight assets and companion sounds

The renderer loads the selected hero's combined duel once, before accepting moves. The combined scene must contain `Hero_HeroRig` and `Mummy_MummyRig`, and an animation named `Fight` with positive duration. These names match the four generated combined GLB files. A standalone hero-only animation is not a combined duel, even if it contains a clip called `Fight`.

Put assets under `client/public/` (Angular serves that directory at `/`). Use the exact case-sensitive filenames below. The binary assets themselves are not included in the code patch.

| Hero | Preferred combined GLB in `public/models/fight/` | Companion sound in `public/audio/fight/` |
| --- | --- | --- |
| Hero 1 | `hero-mummy-fight.glb` | `peacock.mp3` |
| Hero 2 | `hero2-mummy-fight.glb` | `owl.mp3` |
| Hero 3 | `hero3-mummy-fight.glb` | `eagle.mp3` |
| Hero 4 | `hero4-mummy-fight.glb` | `parrot.mp3` |

The old names `hero1-fight.glb`, `hero2-fight.glb`, `hero3-fight.glb` and `hero4-fight.glb` are also accepted as combined-duel aliases **only if they contain both rigs**. Do not overwrite an original standalone clip unnecessarily. Keep `mummy-fight.glb` for the existing legacy fallback. If neither combined filename is valid, the renderer falls back to the existing death behavior rather than permanently locking movement.

Use actual MP3-encoded audio, not a WAV file renamed to `.mp3`. A short clip of approximately 3 seconds (with any desired silence, chirps or repeated attack sounds already mixed into it) is recommended. Each companion sound starts once at the beginning of the corresponding visual fight, at 65% volume. It does not loop. Sound ends when the fight ends, and is paused when the game is paused or muted. Unmuting/resuming seeks to the current fight time. Missing or blocked audio never blocks the fight; the browser may still show a missing-file network request. A well death does not play companion combat sound. No server rule changes are needed.

## Verification in the game

1. Start each hero and collide with a mummy. Confirm both fighters appear in the combined animation and the correct bird sound plays.
2. Mute before or during the fight; confirm the sound is silent. Unmute mid-fight and check that it resumes at the current point, not from the beginning.
3. Pause/resume during a fight; restart or leave the maze. Check that audio does not leak into another session.
4. Lose the final life; check that sound stops before the loss cinematic and that no respawn occurs.
5. Temporarily remove an audio file; verify that combat still works. Restore it before submission.

Run `npm --prefix client test` and `npm --prefix client run build` from the repository root using the project's supported Node version. The new tests cover path selection, fallback, readiness, and companion audio with mocked media elements.
