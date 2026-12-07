# Student 2 — Turn engine, randomness, events and HUD

## 1. Scope and completion

Based on `prog2-team-plan.pdf`, pages 1–2 (Student 2), page 3 (shared agreements) and page 4 (shared deliverables). This work completes the Student 2 implementation against the supplied repository, not the entire application. Existing teammate code and configuration are preserved except for the three explicitly described compatibility fixes below. No REST controllers, facade, frontend, maze loader, factory, builder, repository or difficulty algorithms were implemented on behalf of other students.

| Responsibility | Implementation |
|---|---|
| Ordered turn execution | `GameEngine` |
| Result and rejected moves | `TurnOutcome` |
| Seeded randomness | Existing `RandomSource`, `SeededRandomSource`, retained and documented |
| Gem probability and placement | Existing `GemSpawner`, integrated into engine |
| Observer and event payloads | `domain/events/` |
| Event-driven HUD | `adapter/hud/HudProjector` |
| Rule tests | `GameEngineTest`, `GemSpawnerTest` |
| Observer, randomness and HUD tests | `ObserverTest`, `SeededRandomSourceTest`, `HudProjectorTest` |
| Move/life-loss/HUD sequence | `docs/uml/move-sequence.puml` |
| Team contracts and design rationale | This document |

**Verification:** 19 test methods passed in an isolated Java 21 compatibility check using temporary explicit getters in place of Lombok-generated getters and a minimal assertion/annotation runner in place of JUnit. This is not a real Maven/JUnit/Java 25 run. Maven and JDK 25 were unavailable, and the network could not resolve Maven Central. Full Java 25 compilation, Spring integration, Javadoc generation, and JaCoCo coverage remain unverified. See the commands in section 8.

## 2. What was already present and what changed

Paths below are relative to `server/src/main/java/com/alexu/cse223/labyrinth/` unless specified.

- `domain/engine/GameEngine.java`: replaced empty skeleton with the complete ordered rules engine. Accepts the session, injected strategy, random source, event publisher, spawn probability and gem limit. Validates configuration. Executes a legal move, collects events, then publishes them after the final state is known.
- `domain/engine/TurnOutcome.java`: replaced placeholder with immutable record containing a rejection reason, final `GameState`, and defensive copy of ordered events. `accepted()` is true only for `NONE`.
- `domain/engine/GemSpawner.java`: retained existing probability/cap/index algorithms; added Javadoc and used it in the engine. Engine supplies a stable row-major list of free floor cells.
- `domain/random/RandomSource.java` and `SeededRandomSource.java`: retained existing interfaces and `java.util.Random` implementation; documented the contract. Engine creates one seeded source per session by default and reuses it for all moves and enemy decisions.
- `domain/events/GameEvent.java`: formalized the marker interface. `HeroMoved` and `TeleportedThroughLoophole` are now immutable records with `from` and `to` positions. Retained `LifeLost`, `GemCollected`, `GameEnded`. `TurnCompleted` now includes the final state, with the previous one-argument constructor retained for compatibility. Added `GemSpawned` to announce new gems.
- `domain/events/GameEventObserver.java`, `GameEventPublisher.java`, `InProcessGameEventPublisher.java`: retained observer interfaces; publisher now uses a thread-safe copy-on-write registration list, avoids duplicate registrations, rejects nulls, and supports removal via concrete `unsubscribe` method. Delivery is synchronous in registration order.
- `adapter/hud/HudProjector.java`: extended the existing counter-only observer with initial session state, current position, status, level and compass. Retained the old constructor and getter methods. Added an atomic immutable HUD snapshot for the facade. Final `TurnCompleted` snapshot ensures the HUD agrees with the domain even after respawn.
- Tests: replaced `GameEngineTest` TODO with nine rule tests; fixed old `GemSpawnerTest` calls to the nonexistent zero-argument `Position` constructor; expanded `ObserverTest` to cover all event types. Existing seeded randomness and HUD tests retained.
- `docs/uml/move-sequence.puml`: replaced placeholder with actual accepted/rejected turn sequence, enemy delegation, life loss, gem spawning, event publishing and HUD observer updates. REST/facade lifelines represent the planned integration, not working endpoints.

### Necessary cross-owner compatibility fixes (review before merge)

1. **Student 1 — `domain/model/Hero.java`:** previously `new Hero(entrance, 3)` set both starting lives and maximum lives to 3, so a gem could never raise a normal hero to 4 or 5. The same constructor signature now interprets its integer as starting lives; maximum is fixed at 5. Student 1's `GameSessionBuilder.withMaxLives` naming is now misleading; its argument sets starting lives, and the default remains 3. Ask Student 1 to rename/deprecate that builder method if desired; it was not edited here.
2. **Student 1 — `domain/model/GameSession.java`:** added `finish(GameStatus)` to permit only WON/LOST terminal transitions from IN_PROGRESS; captures `endedAt` so elapsed time freezes at completion. Sorted gem positions by row then column in snapshots for reproducible ordering. Existing public getter contract preserved.
3. **Student 3 — `domain/strategy/EnemyMovementUtils.java`:** added missing two-argument `getNeighbors(Position, Maze)` overload that all three existing strategies already call. It filters out invalid bounds, WALL, WELL and LOOPHOLE. The engine separately prevents overlapping enemies. Existing strategies may choose an occupied tile and then stay rather than choosing an alternative legal neighbor; Student 3 still owns strategy-specific occupancy-aware candidate selection and tests. No difficulty algorithm itself was rewritten.

These edits are included because the original APIs could not support the required Student 2 behavior or compile together. They require teammate review under the ownership plan.

## 3. How a turn works

1. `playTurn(Direction)` checks the game is running, computes the destination using `Position.translate`, rejects negative/out-of-range coordinates and walls. No state change, turn increase, enemy movement, random draw or event occurs for rejection. A null direction is invalid programmer input and throws `NullPointerException`; the REST layer should validate input.
2. Increment the turn counter once **before** any terminal transition. Move the hero and record `HeroMoved(from, to)`.
3. Apply cell effects: if the hero steps onto a well or guardian, lose one life and return to the entrance. Otherwise, if on a loophole, look up the paired destination and teleport once, record the event, and recheck hazard/collision at the destination. Collect a gem if present; add one life (capped at five) and one collected gem. Reaching an exit wins immediately.
4. If still running, ask the injected enemy strategy for each enemy's proposed move. Accept only in-bounds one-step orthogonal moves onto terrain other than WALL/WELL/LOOPHOLE, not occupied by another enemy. Enemies are moved in the session's list order; a later enemy sees earlier moves. Then check if an enemy occupies the hero's position and apply life loss if the hero has not already lost a life this turn.
5. If still running, scan floor cells in row-major order and exclude hero, enemies, existing gems, walls, wells, entrance, exits and loopholes. Check capacity `count < G` and nonempty candidates before drawing `U` from `[0,1)`. Spawn if `U < p`; choose a uniform random candidate and record `GemSpawned`. At most one gem spawns per accepted turn.
6. Take the immutable final snapshot, append `TurnCompleted`, publish events in list order, return the outcome. Future moves after WON or LOST are rejected.

### Policies requiring team agreement

The ownership plan leaves several edge cases to the team. The implementation chooses these defaults, which must be reviewed:

- Coordinates are `new Position(y, x)`, zero-based, y = row and x = column, matching the uploaded model. Up subtracts y; left subtracts x.
- A well or guardian takes priority over other effects at the same location. Teleportation happens only once per accepted move. Destination collision is checked immediately.
- Maximum one life loss per accepted turn; a guardian at the entrance after respawn does not trigger another loss in the same turn. Enemies still move after a nonfatal loss. Last-life loss skips later phases and freezes elapsed time.
- An exit wins immediately after safe cell effects; enemies do not move and gems do not spawn after a win. There is no separate bonus score formula: the final state supplies the required gems, turns, lives and elapsed time.
- Gems spawn only on unoccupied FLOOR cells; no defaults for `p` or `G` are silently imposed. Student 3 supplies both when creating an engine.
- Enemy destination conflicts are resolved by sequential order and invalid candidates are ignored (enemy stays). Enemy strategies own selection/pathfinding rules.
- HUD compass is the eight-direction geographical bearing toward the nearest exit by Manhattan distance, tie by row then column. It is not a shortest-path navigation arrow. Values N, NE, E, SE, S, SW, W, NW, HERE; UNKNOWN only for the legacy HUD constructor without maze.
- Deterministic replay means the same initial gameplay state, enemy list order, seed, settings, strategy and input moves reproduce gameplay positions, events and counters. Wall-clock elapsed duration and randomly generated session/enemy IDs are deliberately not identical across separate sessions. Invalid hero moves consume no randomness.

## 4. Design patterns and principles

### Observer (behavioral — primary Student 2 pattern)

**Problem:** Game rules should not directly manipulate HUD icons, Angular components, or API DTOs. The engine should work even when no UI exists.

- Subject interface: `GameEventPublisher` (`subscribe`, `publish`).
- Concrete subject: `InProcessGameEventPublisher`, stores registered observers and delivers each event.
- Observer interface: `GameEventObserver` (`onGameEvent`).
- Concrete observer: `HudProjector` (also a test observer can be a lambda).
- Event producer: `GameEngine`; events are typed immutable records rather than raw strings.

When a gem is collected, the engine updates the hero and emits `GemCollected(lives, total)`. The publisher calls each observer's `onGameEvent`. The HUD updates its own read model without deciding any rule. More observers (logging, analytics) can be registered without changing the engine. This is real Observer, not polling. The publisher is in-process and synchronous, not an asynchronous message broker. Subscribers must not throw or reenter/mutate the game; a throwing subscriber can interrupt delivery after the turn was committed. Production failure isolation would require an agreed policy.

### Strategy (behavioral — integration with Student 3)

`EnemyMovementStrategy` defines `nextPosition(Enemy, GameSession, RandomSource)`. `GameEngine` delegates movement selection to the supplied implementation; it does not branch on EASY/MEDIUM/HARD. Student 3 owns the concrete difficulty strategies and registry. Tests inject a stay-in-place or custom lambda strategy to isolate game rules. A fourth strategy can be plugged in without modifying `GameEngine`.

### Dependency Injection and Dependency Inversion (design techniques, not GoF patterns)

The engine accepts `RandomSource`, `EnemyMovementStrategy`, and `GameEventPublisher` through constructors. High-level rules depend on abstractions rather than hardcoded concrete algorithms; no Spring container is needed. The convenient constructor creates `SeededRandomSource` from the session seed, while the second constructor accepts a fake random source for testing. `GemSpawner` receives the same stream, preventing multiple unrelated RNGs from breaking replay.

### Read model / projection (architectural technique)

`HudProjector` lives in `adapter/hud`, receives domain events and projects them into a UI-facing snapshot. It is not the GoF Adapter pattern merely because it is in the adapter package; its central pattern is Observer. `TurnOutcome`, event records and `HudSnapshot` are immutable result/data carriers, not separate GoF patterns. The engine is a domain service and the ordered private methods are ordinary decomposition, not Template Method or Facade. Student 1 owns Factory, Builder and Singleton; Student 3 owns Facade and DTO Adapter; do not claim these as Student 2 implementations.

### SOLID and MVC separation

- SRP: engine = rules; spawner = random gem choice; publisher = notification; projector = read model; random source = random draws.
- OCP/DIP: new strategies, observers and random sources can be supplied without editing core turn flow.
- ISP: small observer/publisher/random interfaces avoid UI-specific dependencies.
- MVC: all decisions remain in Java domain model/service, facade/controller and Angular map/render outcomes later. This package imports neither Spring nor Angular.

## 5. Public integration contract for Students 1, 3 and 4

Example (inside Student 3 facade, not a new controller implementation):

```java
GameSession session = /* create using Student 1's builder */;
EnemyMovementStrategy strategy = registry.resolve(session.getLevelId());
InProcessGameEventPublisher publisher = new InProcessGameEventPublisher();
HudProjector hud = new HudProjector(session);
publisher.subscribe(hud);
GameEngine engine = new GameEngine(session, strategy, publisher, 0.15, 3);
// Retain engine and hud per session ID. Values 0.15/3 are examples only.
TurnOutcome outcome = engine.playTurn(Direction.DOWN);
if (!outcome.accepted()) {
    // WALL / OUT_OF_BOUNDS -> 400; GAME_FINISHED -> 409 (per team plan).
} else {
    GameState state = outcome.state();
    List<GameEvent> events = outcome.events();
    HudSnapshot hudState = hud.snapshot(); // import adapter.hud.HudSnapshot
    // Map state/events/HUD to DTOs; don't expose domain objects blindly.
}
```

- One session, one engine, one publisher, one HUD projection. Do not instantiate a new engine on every HTTP move or reseed the RNG each turn. Restart should replace the entire per-game context and use the agreed seed behavior. Delete should discard that context. Keep reads and moves coordinated by the facade/session lock; `playTurn` serializes calls on one engine and HUD snapshots synchronize their own state, but the existing mutable `GameSession` is not independently thread-safe.
- `TurnOutcome.rejection()` values: NONE, WALL, OUT_OF_BOUNDS, GAME_FINISHED. Rejections carry current state and empty events. Unknown IDs and invalid REST inputs belong in the facade/controller, not in the engine.
- `GameState` provides UUID, maze ID, hero position, lives, status, turns, collected gems, enemy positions, gem positions and elapsed `Duration`. Map these explicitly to API DTOs.
- `HudSnapshot` fields: lives, gemsCollected, turns, position, status, levelId, compass. Use `getX()` and `getY()` for DTO coordinates. `TurnCompleted.state()` is non-null on real engine-generated events; the legacy counter-only constructor permits null. Student 3 can send a compact turn number payload instead of serializing the entire snapshot twice.
- Subscribe the HUD before the first move. Use the publisher only within that game; the event types do not carry a game ID and are not safe to broadcast globally without adding an envelope.

| Event | Payload | Meaning |
|---|---|---|
| HeroMoved | from, to | Accepted initial step |
| TeleportedThroughLoophole | from, to | One portal traversal |
| LifeLost | remainingLives | Life decreased and hero respawned at entrance |
| GemCollected | remainingLives, totalGemsCollected | Gem removed, score incremented and life capped |
| GemSpawned | position | Gem added to board |
| GameEnded | status | WON or LOST |
| TurnCompleted | turnNumber, state | Final authoritative accepted-turn snapshot; always last |

## 6. Tests and coverage evidence

| Test class | Cases |
|---|---|
| GameEngineTest (9) | Start/rejection; repeated well loss and terminal; portal once and win; collection cap; direct and post-move guardian collision; destination/respawn collision; illegal/overlapping enemy destination; spawn cap and seed replay; publisher/HUD agreement |
| GemSpawnerTest (4) | p=0 and p=1; no candidates skip draw; cap skips draw; one eligible cell selection |
| ObserverTest (3) | Turn delivery; two observers; all event types in order |
| SeededRandomSourceTest (2) | Same seed produces same draw/index; one option always index zero |
| HudProjectorTest (1) | Existing counter observer integration |

The included JUnit tests use real domain objects and no Spring/HTTP. The local compatibility check ran all 19 methods, but its temporary runner is not JUnit and does not provide JaCoCo coverage. Full team coverage target is at least 80%; no percentage is claimed here. Further integration tests should exercise the actual facade, HTTP endpoints, real maze files, and all difficulty strategies once other owners complete those components. Full Java 25/JUnit verification is a merge prerequisite.

## 7. UML and discussion preparation

Open `docs/uml/move-sequence.puml` with PlantUML. Review with Students 3 and 4; its internal engine flow matches the implementation, while facade/REST boundaries are planned interfaces. Student 1 must also update the shared class diagram to reflect `TurnOutcome`, `GameEngine`, `GameEvent` records and `HudSnapshot`.

Typical discussion questions:

- Why no Spring in engine? Rules should execute in a plain unit test, not require web infrastructure.
- Why count turn before resolving effects? `GameSession.increaseTurn()` increments only while IN_PROGRESS, so winning/losing moves still count.
- Why not `Math.random()`? It offers no injected per-game seeded stream. Persist one RNG so replay is stable and tests can control decisions.
- Why short-circuit spawn checks? No room or no candidates means no random draw is needed; this keeps the random sequence stable and avoids choosing from an empty list.
- Why two collision checks? The hero can move onto an existing guardian, or a guardian can move onto the hero later in the turn. A teleport requires checking its destination too.
- Why not teleport in a loop? A paired destination is another loophole; repeatedly applying the effect would bounce forever. Resolve only one traversal.
- Why events and state together? Events describe what happened in order; the snapshot describes where the game ended. HUD can react to events while using the final state to reconcile its read model.
- Why use immutable records? A subscriber cannot edit another subscriber's event or replace outcome fields. `List.copyOf` prevents the event list from being mutated externally.
- Why choose legal enemy positions in the engine as well? The strategy proposes; the engine enforces invariants regardless of strategy quality. Strategy owner still needs correct occupied-neighbor selection.
- Why not call HUD directly? That would couple gameplay to one presentation implementation; Observer allows independent subscribers.

## 8. Run and merge instructions (macOS / terminal)

Install/use JDK 25 and Maven if not already available; check `java -version` and `mvn -version` both point to the intended environment. From repository root:

```bash
cd server
mvn -Dtest=GameEngineTest,GemSpawnerTest,ObserverTest,SeededRandomSourceTest,HudProjectorTest test
mvn test
mvn verify
# Once full team coverage is ready:
mvn -Pcoverage-enforce verify
```

JaCoCo report: `server/target/site/jacoco/index.html` (after `verify`). Do not copy a report until real coverage has been generated. Javadoc and consolidated report remain team tasks. On Java 25, if Lombok annotation processing fails, Student 3 must review the Maven compiler processor configuration and managed Lombok version. No POM changes were made here.

Use the supplied repository as a review copy, not as a replacement for teammates' newer work. The accompanying patch is based on exactly the uploaded archive and contains only changed/new files. In your current Git repository, first inspect `git status`, make sure work is backed up, and use a feature branch. Run `git apply --check /path/to/student-2.patch` before applying; if it fails because teammates have edited the same files, merge manually instead of overwriting their work. Then run the tests, review the diff with Students 1 and 3, and open a PR.
