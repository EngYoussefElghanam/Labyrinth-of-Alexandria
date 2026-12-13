/** A presentation-only source; never used to decide server gameplay. */
export interface VisualRandomSource {
  /** Returns a value in [0, 1). */
  next(): number;
}

/** A repeatable 32-bit pseudorandom stream for cosmetic effects. */
export class SeededVisualRandom implements VisualRandomSource {
  private state: number;

  constructor(seed: number) {
    this.state = seed >>> 0;
  }

  /** Hash the effect name and layout into a stable, independent seed. */
  static forMaze(effect: string, maze: readonly (readonly number[])[]): SeededVisualRandom {
    const key = `${effect}:${maze.map(row => row.join(',')).join(';')}`;
    let seed = 2166136261;
    for (let i = 0; i < key.length; i++) {
      seed = Math.imul(seed ^ key.charCodeAt(i), 16777619) >>> 0;
    }
    return new SeededVisualRandom(seed);
  }

  /** Mulberry32: advance once, then mix the state into a uniform fraction. */
  next(): number {
    this.state = (this.state + 0x6D2B79F5) >>> 0;
    let value = this.state;
    value = Math.imul(value ^ (value >>> 15), value | 1);
    value ^= value + Math.imul(value ^ (value >>> 7), value | 61);
    return ((value ^ (value >>> 14)) >>> 0) / 4294967296;
  }
}
