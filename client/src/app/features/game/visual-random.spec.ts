import { describe, expect, it } from 'vitest';
import { SeededVisualRandom } from './visual-random';

const draws = (source: SeededVisualRandom, count = 32): number[] =>
  Array.from({ length: count }, () => source.next());

const maze = [[1, 1, 1], [1, 0, 1], [1, 1, 1]];

describe('SeededVisualRandom', () => {
  it('replays the same sequence for the same seed', () => {
    expect(draws(new SeededVisualRandom(42))).toEqual(draws(new SeededVisualRandom(42)));
  });

  it('returns finite values in the half-open unit interval, including with seed zero', () => {
    const values = draws(new SeededVisualRandom(0), 10000);
    expect(values.every(value => Number.isFinite(value) && value >= 0 && value < 1)).toBe(true);
    expect(new Set(values).size).toBeGreaterThan(9900);
  });

  it('replays a cosmetic effect from the same maze layout', () => {
    const copiedMaze = maze.map(row => [...row]);
    expect(draws(SeededVisualRandom.forMaze('torches', maze)))
      .toEqual(draws(SeededVisualRandom.forMaze('torches', copiedMaze)));
  });

  it('uses separate streams for separate effects and layouts', () => {
    const original = draws(SeededVisualRandom.forMaze('torches', maze));
    expect(draws(SeededVisualRandom.forMaze('amphoras', maze))).not.toEqual(original);
    expect(draws(SeededVisualRandom.forMaze('torches', [[1, 0], [0, 1]]))).not.toEqual(original);
  });

  it('does not advance another instance when an effect draws extra values', () => {
    const torch = SeededVisualRandom.forMaze('torches', maze);
    const amphora = SeededVisualRandom.forMaze('amphoras', maze);
    draws(torch, 200);
    expect(draws(amphora)).toEqual(draws(SeededVisualRandom.forMaze('amphoras', maze)));
  });
});
