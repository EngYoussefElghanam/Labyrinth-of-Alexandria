# REST API

This reference describes the running server API. The project overview and build instructions are in the [root README](../README.md).

Base URL: `http://localhost:8080/api`. All request and response bodies use JSON. Coordinates use `x` for column and `y` for row, starting at zero in the top-left corner.

## Maze endpoints

| Method | Route | Result |
| --- | --- | --- |
| `GET` | `/mazes` | `200` and the ordered maze catalogue |
| `GET` | `/mazes/{id}` | `200` and the selected maze layout |

Catalogue entries have `id`, `width`, and `height`. A maze layout also contains `grid`, `entrance`, `exits`, and `portals`. Grid symbols are `#` wall, `.` floor, `E` entrance, `X` exit, `W` well, and `P` loophole.

## Game endpoints

| Method | Route | Result |
| --- | --- | --- |
| `POST` | `/games` | `201`, new game state, and a `Location` header |
| `GET` | `/games/{id}` | `200` and current game state |
| `POST` | `/games/{id}/moves` | `200` and turn result, events, and HUD |
| `GET` | `/games/{id}/hud` | `200` and current HUD projection |
| `POST` | `/games/{id}/restart` | `200` and a fresh game with a new ID |
| `DELETE` | `/games/{id}` | `204` when the game is deleted |

### Create a game

```http
POST /api/games
Content-Type: application/json

{"mazeId":"karnak-the-sun-court","levelId":"MEDIUM","playerName":"Ada","seed":42}
```

`mazeId` and `levelId` are required. Supported levels are `EASY`, `MEDIUM`, and `HARD`. `playerName` defaults to `Player`; omit `seed` to have the server choose one. The server uses the seed for repeatable enemy placement and game randomness.

A game state contains `id`, `mazeId`, `status`, `heroPosition`, `lives`, `turnCount`, `gemsCollected`, `enemies`, `gems`, and `elapsed`.

### Make a move

```http
POST /api/games/{id}/moves
Content-Type: application/json

{"direction":"LEFT"}
```

Directions are `UP`, `DOWN`, `LEFT`, and `RIGHT` (case-insensitive). A result contains `accepted`, `rejection`, `state`, `events`, and `hud`. Accepted moves consume one turn. Wall and out-of-bounds moves return a structured `400` error and do not consume a turn.

Events are returned in publication order. Current event types are `HeroMoved`, `LifeLost`, `EnemyDefeated`, `GemCollected`, `TeleportedThroughLoophole`, `GemSpawned`, `GameEnded`, and `TurnCompleted`.

### HUD

The HUD contains `lives`, `gemsCollected`, `turns`, `position`, `status`, `levelId`, and `compass`. Compass values use eight directions (`N`, `NE`, `E`, `SE`, `S`, `SW`, `W`, `NW`), plus `HERE` when the hero is on an exit.

## Errors

Error bodies have the shape `{"code":"...","message":"..."}`.

| HTTP status | Code | Meaning |
| --- | --- | --- |
| `400` | `BAD_REQUEST` | Invalid request, direction, maze definition, or rejected move |
| `404` | `GAME_NOT_FOUND` | The game ID does not exist |
| `404` | `MAZE_NOT_FOUND` | The maze ID does not exist |
| `409` | `GAME_FINISHED` | The game has ended and cannot accept another move |

Malformed JSON, invalid identifiers, and invalid directions return `400`. Restart removes the old game ID and creates a new one. Reading, moving, restarting, or deleting an unknown game returns `404`.

## Related documentation

- [Project overview, assumptions, and run instructions](../README.md)
- [JaCoCo line-coverage report](coverage/index.html)
- [Javadoc HTML](javadoc/apidocs/index.html)
