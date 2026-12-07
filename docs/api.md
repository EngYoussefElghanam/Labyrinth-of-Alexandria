# REST API

Base path: `/api`. JSON property names are camel case. Coordinates use `x = column`, `y = row`, with `(0,0)` at the top left. Directions are `UP`, `DOWN`, `LEFT`, and `RIGHT`.

## Endpoints

| Method | Route | Success |
| --- | --- | --- |
| GET | `/mazes` | 200, array of `{id,width,height}` |
| POST | `/games` | 201, game state; Location header points to the game |
| GET | `/games/{id}` | 200, game state |
| POST | `/games/{id}/moves` | 200, turn result and ordered events |
| GET | `/games/{id}/hud` | 200, current HUD projection |
| POST | `/games/{id}/restart` | 200, fresh game state with a new id |
| DELETE | `/games/{id}` | 204 |

### Create a game

```http
POST /api/games
Content-Type: application/json

{"mazeId":"alexandria-1","levelId":"MEDIUM","playerName":"Ada","seed":42}
```

`playerName` defaults to `Player`; omit `seed` for a server-generated seed. Supported levels are `EASY`, `MEDIUM`, and `HARD`. New sessions start with 3 lives and two seeded enemy placements when the maze has enough floor cells. The current gem spawn defaults are probability 0.15 and maximum 3 live gems.

A game state contains `id`, `mazeId`, `status`, `heroPosition`, `lives`, `turnCount`, `gemsCollected`, `enemies`, `gems`, and `elapsed`.

### Move

```http
POST /api/games/{id}/moves
Content-Type: application/json

{"direction":"LEFT"}
```

Accepted attempts return `{accepted:true,rejection:"NONE",state,events}`. Event entries have a `type` and a `data` object. Events are returned in engine publication order; event types include `HeroMoved`, `LifeLost`, `GemCollected`, `TeleportedThroughLoophole`, `GemSpawned`, `GameEnded`, and `TurnCompleted`. Wall and out-of-bounds moves return 400 and consume no turn.

### HUD

The HUD response contains `lives`, `gemsCollected`, `turns`, `position`, `status`, `levelId`, and `compass`. The compass points toward the nearest exit by Manhattan distance (ties use row then column; it does not represent a path through walls).

### Errors

Errors use `{"code":"...","message":"..."}`.

| Status | Code | Meaning |
| --- | --- | --- |
| 400 | `BAD_REQUEST` | Invalid request, direction, maze data, or illegal move |
| 404 | `GAME_NOT_FOUND` | Unknown game id |
| 404 | `MAZE_NOT_FOUND` | Unknown maze id |
| 409 | `GAME_FINISHED` | Move attempted after WON or LOST |

Malformed or missing required fields are 400. Deleting or reading an unknown game is 404. Restart replaces the old resource with a new session and id; the old id becomes 404.\n