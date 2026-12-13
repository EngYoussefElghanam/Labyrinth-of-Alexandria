# Deterministic randomness — assignment §2.5

The server remains authoritative. Its existing `RandomSource` and
`SeededRandomSource` are used for enemy placement, movement, gem spawning and
replacement positions. An omitted game seed is generated once, then stored in
the session and reused on restart. UUIDs identify resources and are not
used for gameplay decisions. We have not changed these server behaviors.

The client now uses `SeededVisualRandom` (Mulberry32) for cosmetic variation.
Each builder owns an independent stream derived from the effect name and
maze wall grid. The source is injectable through the builder constructor.
Amphora rotations are repeatable for the same layout. Torch spark decisions,
lifetimes, positions and velocities use the seeded stream. Torch animation
is still driven by render-frame delta and elapsed time; identical RNG sequences
and frame deltas give identical spark evolution, but different rendering rates
need not produce identical visuals. This does not affect game rules.

Loading-screen facts cycle in order instead of selecting an unseeded index.
No game rules have moved to TypeScript. Existing animations and audio are unchanged.

## Verification

From the repository root:

```sh
git grep -nE 'Math[[:space:]]*\.[[:space:]]*random[[:space:]]*\(' -- client/src server/src scripts
npm --prefix client test
npm --prefix client run build
```

The first command should print nothing (exit code 1 means no match). The
new `visual-random.spec.ts` tests replay, range, layout/effect separation and
independent instances. Existing server seed-replay tests remain applicable.
This check covers first-party source, not implementation internals of dependencies.
