# Four-student ownership plan — Labyrinth of Alexandria

> **Planning only.** This document distributes the work. No assignment functionality has been implemented by this repository.
>
> Replace Student 1–4 with real names before your first commit. All paths below are relative to the repo root.

## Path shortcut

`JAVA = server/src/main/java/com/alexu/cse223/labyrinth/`  
`TEST = server/src/test/java/com/alexu/cse223/labyrinth/`  
`CLIENT = client/src/app/`

## Student 1 — World model, maze data, creation and storage

**Own these directories (and everything added beneath them):**

- `JAVA/domain/model/` — `Position`, `Cell`, `CellType`, `Direction`, `Maze`, `Hero`, `Enemy`, `Gem`, `GameSession`, `GameState`, `GameStatus`. Decide valid state representations, boundaries, immutability, and invariants. **Do not put turn logic here.**
- `JAVA/domain/creation/` — `EnemyFactory` (a real creational factory), `GameSessionBuilder` (Builder). Keep construction rules in these classes, not scattered across the controllers.
- `JAVA/adapter/maze/` — `MazeSource`, `JsonMazeSource`, `LegacyTextMazeAdapter`. Define the source abstraction; use Adapter only for a genuinely different format. Validate grid dimensions 8–40, exactly one entrance, at least one reachable exit, and paired loopholes.
- `server/src/main/resources/mazes/` — write **at least two real maze definitions**, each retrievable by id. No example mazes are supplied in the skeleton.
- `JAVA/repository/` — `GameRepository`, `InMemoryGameRepository`, `GameRegistry`. Implement an **explicit thread-safe Singleton** (private constructor + controlled instance) for live game data/maze catalogue; explain how it differs from Spring singleton bean scope.
- `TEST/adapter/maze/MazeSourceTest.java` — maze format and reachability tests. Add tests for model, factories, and repository/singleton.
- `docs/uml/domain-classes.puml` — draft the domain class diagram; every teammate reviews it.

**Provide to the other students:** domain type contracts, maze-loading interface, session creation contract, repository interface, sample maze ids and validation errors.

**Done when:** valid/invalid mazes load deterministically; two mazes ship; sessions can be created and stored without a running web server; factory/builder/singleton are real, justified patterns.

## Student 2 — Turn engine, seeded randomness and domain events

**Own these directories:**

- `JAVA/domain/engine/` — `GameEngine`, `GemSpawner`, `TurnOutcome`. Implement the ordered turn: attempted hero move -> cell effects -> enemy moves -> collision recheck -> possible gem spawn -> event publish. A wall/out-of-bounds move is rejected and consumes no turn.
- `JAVA/domain/random/` — `RandomSource`, `SeededRandomSource`. Inject randomness; never use `Math.random()`. A fixed seed should reproduce behavior with the same moves.
- `JAVA/domain/events/` — `GameEvent`, `GameEventObserver`, `GameEventPublisher`, `InProcessGameEventPublisher`, and event classes (`HeroMoved`, `LifeLost`, `GemCollected`, `TeleportedThroughLoophole`, `GameEnded`, `TurnCompleted`). Engine publishes domain events and never references Angular or HUD icons.
- `JAVA/adapter/hud/` — `HudProjector`. An observer of game events that maintains or derives HUD-facing data without putting UI logic into the domain. Agree with Student 3 on the public HUD contract.
- `TEST/domain/engine/GameEngineTest.java` — all rule cases.
- `TEST/domain/events/ObserverTest.java` — observer actually receives each event.
- `TEST/domain/random/SeededRandomSourceTest.java` — seeded determinism.
- `docs/uml/move-sequence.puml` — draft the move/life-loss/gem/HUD sequence with Students 3 and 4.

**Rules to cover:** start at entrance with 3 lives; 4 directions; guardian/well costs 1 life and returns hero to entrance; loophole pairs teleport once without retrigger; gem +1 life capped at 5; spawn probability `p` and cap `G`; game WON/LOST stops future moves; score fields include gems/turns/lives/elapsed time.

**Provide:** `GameEngine.playTurn` contract (exact signature agreed jointly), `TurnOutcome` shape, domain event contracts, HUD projector access contract.

**Done when:** entire rules engine passes unit tests without Spring or HTTP, seeded replay is stable, and observers receive meaningful events.

## Student 3 — Enemy strategies, Facade and REST integration

**Own these directories:**

- `JAVA/domain/strategy/` — `EnemyMovementStrategy`, `RandomWalkStrategy` (Easy), `GreedyChaseStrategy` (Medium), `ShortestPathChaseStrategy` (Hard), `EnemyStrategyRegistry`. Easy: uniform legal-neighbor random walk; Medium: chase within sense radius, random otherwise; Hard: BFS/A* shortest-path chase. No enemy enters WALL/WELL/LOOPHOLE, or another enemy's cell. A fourth strategy must be added without editing the existing strategy classes.
- `JAVA/facade/` — `GameFacade`, `DefaultGameFacade`. One public domain entry point for create/list/get/move/HUD/restart/delete; coordinate engine, strategies, repository, loader, events. Controllers must only call this facade, never `GameEngine` directly.
- `JAVA/api/controller/` — `GameController`, `MazeController`. Resource-oriented REST endpoints; thin controllers.
- `JAVA/api/dto/` — define requests/responses, including game state, HUD, turn events, errors.
- `JAVA/api/error/` — HTTP 400 bad request/illegal move, 404 unknown id, 409 finished game, with structured response bodies (check individual case semantics).
- `JAVA/adapter/dto/` — `GameDtoAdapter`, the domain-to-API boundary mapping.
- `JAVA/config/` — dependency injection/wiring, CORS as necessary. Own `JAVA/LabyrinthApplication.java`, `server/pom.xml`, `server/src/main/resources/application.yml` to avoid concurrent config edits; review infrastructure changes with the team.
- `TEST/domain/strategy/EnemyMovementStrategyTest.java` — deterministic tests for all levels.
- `TEST/api/controller/GameControllerWebTest.java` — MockMvc response/status/body tests. Add facade tests.
- `docs/api.md` — maintain the actual request/response contract.
- `docs/uml/start-game-sequence.puml` — draft the start-game sequence with Student 4.

**Required REST API:**

| Method | Route |
| --- | --- |
| GET | `/api/mazes` |
| POST | `/api/games` |
| GET | `/api/games/{id}` |
| POST | `/api/games/{id}/moves` |
| GET | `/api/games/{id}/hud` |
| POST | `/api/games/{id}/restart` |
| DELETE | `/api/games/{id}` |

**Provide:** DTO/JSON examples and endpoint behavior to Student 4; strategy interface to Student 2; Facade requirements to Students 1–2.

**Done when:** REST can drive a game, is testable with curl/MockMvc, uses the Facade boundary, and each difficulty has correct behavior.

## Student 4 — Angular MVC, playable UI and HUD

**Own these directories/files:**

- `CLIENT/models/game.models.ts` — typed client models matching Student 3's API DTOs; **no rules**.
- `CLIENT/services/game-api-service.ts` — HTTP-only backend calls.
- `CLIENT/services/game-controller-service.ts` — coordinate start, moves, restart, selection, navigation; delegate game decisions to Java.
- `CLIENT/services/game-events-service.ts` — route domain events returned by the backend to interested client components/stores; **do not poll domain state to infer events**.
- `CLIENT/services/hud-store-service.ts` — update/render HUD state using server events and authoritative backend state; do not decide life loss, wins, or collision in TypeScript.
- `CLIENT/features/game/game-board/` — grid, tile/hero/enemy/gem rendering, move inputs.
- `CLIENT/features/game/hud/` — lives, coordinates, turn, compass arrow to nearest exit, collected gems, level.
- `CLIENT/features/game/game-page.component.*` — start screen, difficulty/maze selection, gameplay, win/loss and restart actions.
- `CLIENT/app.component.ts`, `client/src/styles.css`, and other client configuration — root UI and styles.
- `docs/uml/use-cases.puml` — facilitate and draw the diagram after **all four** agree on actors/use cases and include/extend relations.
- `README.md` and `client/README.md` — keep start instructions and UI assumptions current (with review from the team).

**Provide:** required state and event fields to Student 3 early (before API changes), and test the user experience end-to-end after integration. Angular HUD unit tests are optional in the assignment but useful.

**Done when:** users can select maze/level, play one turn per move, see an event-driven HUD, and win/lose/restart, with **all rules decided on the server**.

## Shared agreements — decide **before** implementation

Together, draw use cases and domain classes, then agree on:

1. Coordinates: whether `(0,0)` is top-left and `x=column`, `y=row`; `Direction` values.
2. Domain boundaries: what `GameSession` contains vs `GameState`; what `TurnOutcome` returns; which layer mutates state.
3. Maze data shape, IDs, validation error contracts and how paired loopholes are represented.
4. Strategy call signature, legal neighbors, sensing radius, and tie-breaking/seed consumption.
5. Event type names + payloads, order of events in one turn, how `HudProjector` works, and what `GameStateDto`/`HudDto` include.
6. REST request/response examples, 400/404/409 rules, restart behavior, seed behavior, default `p`, `G`, enemy count, and compass bearing semantics.
7. Edge cases: collision immediately after teleport; enemy at entrance after respawn; exit effects priority; behavior when no free cells exist.

Record decisions in `README.md` or `docs/api.md`. Public interface changes require the affected students' approval before merge. Tests should accompany every feature PR. Javadoc for **every public method** is each owner's responsibility.

## Who handles the cross-team deliverables?

- **UML use-case:** all agree; Student 4 is file owner.
- **UML class:** all agree; Student 1 is file owner.
- **Sequence: move / life-loss / HUD:** Students 2+3+4 review; Student 2 is file owner.
- **Sequence: start game:** Students 1+3+4 review; Student 3 is file owner.
- **JUnit/Mockito/MockMvc tests:** each student owns tests of their own backend code; nobody leaves coverage to one person.
- **JaCoCo >=80%:** collective goal; Student 3 assembles the generated HTML report in `docs/coverage/`; every server owner fixes their uncovered lines.
- **Javadoc HTML:** every Java owner writes Javadoc; Student 3 generates consolidated output into `docs/javadoc/`.
- **Final report (`docs/report-template.md` -> `docs/report.pdf`):** all four provide design choices, pattern justifications, assumptions, coverage evidence, and who did what; Student 4 edits final presentation copy.
- **Video (<=10 min) / Q&A:** all four present and can explain **all layers**, not just their own.

## Recommended integration milestones (assignment's four-week structure)

- **Week 1:** everyone agrees on use cases, class diagram, DTO/domain interfaces; Student 1 delivers maze/domain contracts; Student 2 starts core rule tests; backend skeleton runs. Avoid rushing into controllers before this.
- **Week 2:** Student 2 game engine/events; Student 3 strategies, facade, REST; Student 1 model/maze/repository/creation complete; integration test with curl.
- **Week 3:** Student 4 wires Angular, board, and HUD; team resolves JSON/event mismatches; draw sequences based on actual code.
- **Week 4:** whole team reaches >=80% coverage, finishes Javadoc, UML, report, demos, README, and rehearses Q&A.

## Git practice

Use `main` as stable integration branch; each student works on `feat/s1-world`, `feat/s2-engine`, `feat/s3-api-strategies`, or `feat/s4-angular`. One PR per coherent feature. Require one teammate review, tests where applicable, and a passing build. To avoid merge conflicts, don't edit a directory owned by someone else without asking. Interface changes should be discussed early; ownership is **not** a knowledge silo.
