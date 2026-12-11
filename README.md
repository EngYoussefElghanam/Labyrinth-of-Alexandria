# Labyrinth of Alexandria

A maze game project with a Java/Spring Boot backend and an Angular frontend. The backend owns the game rules and exposes them through a JSON REST API. The Angular app is intended to provide the player interface.

This README is also a project map for people and AI assistants. When explaining or changing the code, trace a feature through the relevant layers instead of assuming that similarly named files are fully implemented.

## Project structure

```text
Labyrinth-of-Alexandria/
├── client/                         # Angular web application
│   ├── src/app/
│   │   ├── features/game/           # Game page, board, and HUD components
│   │   ├── models/                  # TypeScript API/game data types
│   │   └── services/                # API, controller, event, and HUD services
│   ├── package.json                 # Client scripts and dependencies
│   └── proxy.conf.json              # Development API proxy configuration
├── server/                         # Java 25 + Spring Boot application
│   ├── src/main/java/.../           # Application source (layer map below)
│   ├── src/main/resources/
│   │   ├── application.yml          # Server configuration
│   │   └── mazes/                   # JSON maze catalog and maze definitions
│   ├── src/test/java/.../           # Backend unit and web tests
│   └── pom.xml                      # Maven dependencies, build, JaCoCo
└── docs/                            # API contract, plans, assignment docs, UML
```

### Backend layers

Java package root: `server/src/main/java/com/alexu/cse223/labyrinth/`.

| Package | Responsibility |
| --- | --- |
| `api/controller/` | HTTP endpoints; controllers delegate game operations to the facade. |
| `api/dto/` | Request and response objects used by the REST API. |
| `api/error/` | Domain/API exceptions and conversion to structured HTTP error responses. |
| `adapter/dto/` | Converts backend game state and outcomes into API DTOs. |
| `adapter/hud/` | Projects game events/state into HUD data. |
| `adapter/maze/` | Loads maze definitions and exposes maze summaries. |
| `config/` | Spring wiring and web configuration. |
| `domain/model/` | Core game concepts: maze, cells, positions, hero, enemies, gems, sessions, and state. |
| `domain/engine/` | Turn processing, outcomes, and gem spawning. |
| `domain/events/` | Game event types, publisher, and observer interfaces/implementation. |
| `domain/random/` | Random source abstraction and seeded random implementation. |
| `domain/strategy/` | Enemy movement strategies and strategy selection. |
| `domain/creation/` | Helpers for creating game sessions and enemies. |
| `facade/` | Application-facing game operations; coordinates loading, engine, repository, and HUD. |
| `repository/` | Game storage abstractions and in-memory implementations. |

Typical backend request path:

```text
HTTP controller → facade → maze source / session builder / repository
                         → game engine → domain model and events
                         → HUD projector → DTO adapter → JSON response
```

### Frontend folders

| Path | Responsibility |
| --- | --- |
| `client/src/app/features/game/game-page.component.*` | Page-level game flow and composition. |
| `client/src/app/features/game/game-board/` | Maze board view and player input. |
| `client/src/app/features/game/hud/` | HUD view. |
| `client/src/app/services/game-api-service.ts` | HTTP communication with the backend. |
| `client/src/app/services/game-controller-service.ts` | Coordinates user actions and app state. |
| `client/src/app/services/game-events-service.ts` | Handles game events returned by the API. |
| `client/src/app/services/hud-store-service.ts` | Stores HUD-facing state. |
| `client/src/app/models/game.models.ts` | Client-side TypeScript data types. |

## Current implementation status

- **Backend:** contains domain models, turn engine, event types, enemy strategies, maze loading, facade, REST controllers, and tests. See [docs/api.md](docs/api.md) for the documented HTTP contract.
- **Maze data:** JSON catalog and maze definitions are under `server/src/main/resources/mazes/`.
- **Frontend:** Angular components and services exist, but check their source before assuming the game UI is connected end to end; some files may still have TODO placeholders.
- **Project documentation:** `docs/assignment-checklist.md` and `docs/team-plan.md` include planning language that may describe intended work rather than the current state. Treat source code and tests as the authority for implementation status.

## Run locally

Requirements: JDK 25, Maven, and a Node.js version allowed by `client/package.json`.

Start the backend from the repository root:

```bash
mvn -f server/pom.xml spring-boot:run
```

Start the frontend in another terminal:

```bash
npm --prefix client install
npm --prefix client start
```

The Angular development server runs on `http://127.0.0.1:4200`. Check `client/proxy.conf.json` and `server/src/main/resources/application.yml` for local API routing/configuration.

## Build and tests

```bash
mvn -f server/pom.xml verify
npm --prefix client run build
npm --prefix client test
```

The Maven build includes JaCoCo reporting. The `coverage-enforce` profile applies the configured 80% line-coverage rule:

```bash
mvn -f server/pom.xml verify -Pcoverage-enforce
```

## API and game behavior

The API base path is `/api`. It provides maze listing and game create/read/move/HUD/restart/delete operations. See [docs/api.md](docs/api.md) for routes, payloads, errors, coordinates, and event names.

The backend is authoritative for movement and game rules. Coordinates use `x` as column and `y` as row, with `(0, 0)` in the top-left. Directions are `UP`, `DOWN`, `LEFT`, and `RIGHT`.

### Enemy collisions (mutual defeat)

When the hero and an enemy collide, the hero loses exactly one life and returns to the entrance. Only the contacted enemy is removed; surviving enemies keep their identity and normal movement strategy. If the game is still running, a replacement appears **after** the enemy movement phase in a free FLOOR cell selected by the session RNG, preferring cells far from the entrance by enemy-traversable BFS distance. The replacement cannot move until the next turn. If no eligible cell exists, no replacement is created for that collision; if the last life is lost, the game ends without a replacement. A well does not defeat an enemy. This rule applies equally to all difficulty levels. `EnemyDefeated` identifies the defeated pre-turn enemy slot, clash cell and optional replacement cell, so the client can animate the mutual defeat while preserving other enemy models. The remaining enemies are not reset or relocated; safe replacement placement is a heuristic, not a guarantee of a safe entrance or a winnable game.

## Useful files

- [docs/api.md](docs/api.md) — REST request/response contract.
- [server/src/main/resources/mazes/index.json](server/src/main/resources/mazes/index.json) — available maze catalog.
- [docs/uml/README.md](docs/uml/README.md) — UML diagram notes and rendering guidance.
- [docs/report-template.md](docs/report-template.md) — report template.

## Context for AI assistants

When asked to explain this repository, start with this README, then inspect the relevant source files and tests. Distinguish implemented behavior from plans, TODOs, and documentation that may be out of date. For a feature question, follow its path across client, API, facade, domain, and tests as applicable. Do not infer game behavior from a filename alone.
