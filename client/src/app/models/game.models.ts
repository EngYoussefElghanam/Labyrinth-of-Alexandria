export type GameStatus = 'IN_PROGRESS' | 'WON' | 'LOST';
export type LevelId = 'EASY' | 'MEDIUM' | 'HARD';
export type MoveDirection = 'UP' | 'DOWN' | 'LEFT' | 'RIGHT';

/** x = column, y = row */
export interface PositionDto {
    x: number;
    y: number;
}

export interface GameStateDto {
    id: string;
    mazeId: string;
    status: GameStatus;
    heroPosition: PositionDto;
    lives: number;
    turnCount: number;
    gemsCollected: number;
    enemies: PositionDto[];
    gems: PositionDto[];
    elapsed: string | number;
}

export interface HudDto {
    lives: number;
    gemsCollected: number;
    turns: number;
    position: PositionDto;
    status: GameStatus;
    levelId: string;
    compass: string;
}

export interface GameEventDto {
    type: string;
    data: Record<string, unknown>;
}

export interface TurnResultDto {
    accepted: boolean;
    rejection: string;
    state: MoveStateDto;
    events: GameEventDto[];
    hud: HudDto;
}

/** Dynamic game data returned per move; maze identity/layout is already cached by the client. */
export type MoveStateDto = Omit<GameStateDto, 'id' | 'mazeId'>;

export interface MazeLayoutDto {
    id: string;
    width: number;
    height: number;
    grid: string[];
    entrance: PositionDto;
    exits: PositionDto[];
    portals: { from: PositionDto; to: PositionDto }[];
}

export function toWallGrid(layout: MazeLayoutDto): number[][] {
    return layout.grid.map(row => Array.from(row, ch => (ch === '#' ? 1 : 0)));
}
export interface MazeSummaryDto {
    id: string;
    width: number;
    height: number;
}

/** Server-confirmed mutual destruction; index refers to the pre-turn enemy list. */
export interface EnemyDefeat {
    enemyIndex: number;
    collisionPosition: PositionDto;
    replacementPosition?: PositionDto;
}
