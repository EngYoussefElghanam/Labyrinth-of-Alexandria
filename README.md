# The Labyrinth of Alexandria

**CSE 223 – Programming II**

Faculty of Engineering, Alexandria University – Computer and Systems Engineering

Instructor: Prof. Khaled Nagi · December 2026

The Labyrinth of Alexandria is a single-player, turn-based 3D maze game inspired by the catacombs and temples of ancient Egypt. The player must reach an exit while avoiding guardians and wells, collecting gems and using paired portals to escape dangerous passages. The Java server controls the rules of the game; Angular and Three.js handle input, rendering, animation and sound.

The project focuses on object-oriented design and separation of concerns. Enemy behavior, session construction, event handling, maze loading and presentation are separated so that changes to one part of the system do not require rewriting the entire game.

## 1. Team members

| Student | Name | ID | Primary responsibility |
| --- | --- | --- | --- |
| 1 | Seif Ahmed Fouad Moustafa | 24010313 | Maze loading, validation and domain model |
| 2 | Youssef Diaa Abdelmohsen Mahmoud Elghanam | 24010851 | Game engine, turn rules, events and HUD observation |
| 3 | Youssef Mohamed Mahmoud Abdelhamid | 24010873 | Enemy strategies, application facade and REST API |
| 4 | Youssef Shaaban Abdelwahed Taha | 24010849 | Angular interface, controls and 3D rendering |

These are the primary workstreams. Integration, gameplay refinement, tests and documentation were shared responsibilities. See the contribution statement in the final report for the detailed allocation.

## 2. Build and run

### Requirements

- JDK 25 (both the compiler and Maven runtime must use this JDK).
- Apache Maven 3.9+ recommended.
- Node.js `^22.22.3`, `^24.15.0` or `>=26.0.0`, with npm.
- GNU Make and a browser supporting WebGL. The development script also supports Windows with the appropriate command-line tools.
- The complete `client/public/` asset directory from the project repository, including models, textures, videos and audio. An asset-free source archive is not sufficient for the full visual experience.

### Start the application

From the repository root, run:

```bash
make run
```

Open <http://127.0.0.1:4200>. The backend listens on port `8080`; the Angular development proxy forwards `/api` requests to it. No database, API key or external AI service is required.

The run script installs locked client dependencies with `npm ci` if `client/node_modules` is absent, clears existing listeners on ports 4200 and 8080, and starts both services. Make sure those ports are not being used by another important application. Press `Ctrl+C` to stop the development processes.

If Make is unavailable, run `node scripts/run-dev.mjs` instead.

### Troubleshooting

On macOS, if a Java class-version error occurs (for example, class file version 69 versus 61), select JDK 25 in the current terminal:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version
```

Then rerun `make run`. If necessary, clear stale compiled files using `mvn -f server/pom.xml clean`. Check `node -v` if Angular rejects the installed Node version. If the locked dependencies have changed, run `npm --prefix client ci` before starting again.

## 3. How to play

1. Enter the labyrinth and watch or skip the introductory cinematic.
2. Choose one of four heroes, a maze and an enemy difficulty; start the game.
3. Explore the maze using the movement controls. Use the compass, gems and portals to survive the guardians.
4. Reach an exit to win. If all lives are lost, the game ends. The result cinematic is followed by the final score screen.

| Control | Action |
| --- | --- |
| W / A / S / D or arrow keys | Move one grid cell at a time; holding a key requests successive turns |
| Shift with a movement key | Run animation / faster presentation of movement; does not change the server's one-cell turn rule |
| Camera button | Cycle first-person, third-person, isometric and top views |
| Sound button | Mute or unmute gameplay ambience and companion fight sounds |
| Pause button | Pause local gameplay interaction; resume, restart or return to the menu |
| Skip button (cinematic) | Continue to the next screen without watching the full video |

In first- and third-person views, movement directions are interpreted relative to the camera. In the other views they follow grid axes. The HUD displays hearts, turn count, collected gems, row/column, difficulty, a timer and the exit compass.

## 4. Game rules and assumptions

The following decisions specify how the requirements in Section 2 of the assignment are interpreted. Additional mechanics apply consistently across difficulty levels.

### 4.1 Maze representation

- The maze is a rectangular grid with width and height between 8 and 40, inclusive. Coordinates are zero-based. In the API, `x` is the column and `y` is the row; the internal Java `Position` constructor accepts row then column. The HUD labels its coordinates as row and column.
- A maze contains exactly one entrance, at least one exit and valid reciprocal portal pairs. Static maze definitions are loaded from JSON resources under `server/src/main/resources/mazes/`; `index.json` defines the catalogue order. A legacy text adapter is also implemented.
- The current catalogue contains 53 layouts: 50 generated layouts (17 of size 15×15, 17 of size 21×21 and 16 of size 27×27), plus three original mazes. The 50 generated layouts contain paired portals. Maze size and topology are independent of the enemy difficulty setting.
- Maze definitions are shared as read-only layouts; mutable hero, enemy and gem state belongs to each individual session. No maze generation is required at runtime.

| Symbol | Cell | Hero behavior |
| --- | --- | --- |
| `#` | Wall | Cannot enter |
| `.` | Floor | Normal movement; eligible for gem and enemy spawning when free |
| `E` | Entrance | Starting position and non-terminal respawn location |
| `X` | Exit | Ends the game with `WON` if reached without a preceding hazard |
| `W` | Well | Costs one life |
| `P` | Loophole | Teleports to its paired destination |

### 4.2 Turn execution and lifecycle

`GameEngine` is authoritative. It rejects a move into a wall, outside the grid or after the game has finished. Rejected moves do not consume a turn or publish accepted-turn events. The hero can move only one cardinal cell per accepted move; animation speed and camera mode do not alter the rules.

An accepted turn proceeds as follows:

1. Increment the turn counter, move the hero and record `HeroMoved`.
2. Resolve contact with hazards, portal teleportation, gem collection and exit arrival, in the engine's defined order.
3. If the game is still active, move surviving enemies sequentially using the selected strategy and check for contact again.
4. Complete deferred replacement of a defeated guardian, if applicable and the game is still active.
5. If still active, attempt gem spawning.
6. Capture the final state, append `TurnCompleted` and publish the ordered events. The HUD observer processes these events before the REST response is returned.

The game begins in `IN_PROGRESS` with three lives and no collected gems. A successful exit changes the status to `WON`; zero lives changes it to `LOST`. Terminal sessions reject further movement. A turn ending the game skips further enemy movement or gem spawning where applicable. Restart creates a new resource ID using the original maze, player name, difficulty and seed; the previous resource is removed.

### 4.3 Life loss and mutual defeat

Enemy contact can occur when the hero walks into a guardian or after guardians move into the hero's position. Wells cause life loss without defeating any guardian.

- At most one life is deducted per accepted turn. If a hazard has already caused life loss, a second contact on that turn does not deduct another life.
- When lives remain, the hero returns to the entrance. The other guardians are not reset or removed and continue their ordinary movement phase.
- On enemy contact, the attacking guardian is defeated. Its replacement is created only after surviving enemies have moved, and cannot move until the following turn. The replacement occupies the defeated enemy's list slot so surviving characters retain their render identities.
- Replacement candidates must be free floor cells, excluding the collision cell, the hero, existing enemies and gems. BFS distances from the entrance are calculated over enemy-traversable cells. The replacement is selected using the seeded RNG from the farthest half of reachable eligible cells; if none are reachable, any eligible floor may be used. If no eligible cell exists, the guardian remains removed.
- On the last life, the hero remains at the death location and the session ends immediately with `LOST`. There is no hero respawn and no enemy replacement. The client finishes the death/fight animation before showing the loss cinematic.

Mutual defeat and deferred replacement are additional rules chosen under the assignment's allowance for unspecified behavior. They help avoid repeatedly encountering the same guardian at the entrance. They do not guarantee that every seed or maze is winnable, and surviving enemies are not relocated to make a respawn safe.

### 4.4 Gems and portals

A collected gem disappears, increases the collected-gem counter and restores one life, capped at five. The counter still increases when a gem is collected at the life cap. The facade currently supplies a gem-spawn probability of `0.15` and a maximum of `3` gems on the board; the engine accepts these values as constructor parameters. Spawning is attempted only on eligible non-terminal turns, on free floor cells that contain neither a hero, enemy nor gem.

Entering a loophole teleports the hero immediately to its paired cell without life loss. The destination portal is not retriggered during that entry. Portals are unavailable to enemies; they provide the hero with strategic shortcuts without modifying enemy movement speed or difficulty logic.

### 4.5 Guardians and difficulty

The normal game starts with two guardians on distinct seeded floor cells (the current facade uses up to two if fewer cells exist). Difficulty affects only the movement strategy, not the maze layout, life cap or collision rules.

| Difficulty | Class | Behavior |
| --- | --- | --- |
| Easy | `RandomWalkStrategy` | Choose a legal neighboring cell using the seeded random source |
| Medium | `GreedyChaseStrategy` | Within Manhattan distance 5, choose the legal neighbor minimizing distance to the hero; otherwise use random movement |
| Hard | `ShortestPathChaseStrategy` | Recompute a shortest legal path using BFS and take its first step; if no path exists, choose a legal random neighbor |

Guardians never enter walls, wells or portals and cannot occupy the same cell as another guardian. They remain in place if they have no legal move. The engine checks proposed moves, and earlier guardians' movements are visible to later guardians within the same turn. Entrance and exit tiles are not excluded from ordinary guardian movement, but initial and replacement spawning uses floor cells only.

### 4.6 HUD, session storage and timing

- The compass points toward the nearest exit by Manhattan distance, with row then column tie-breaking. The displayed eight-direction bearing is not a route around walls; `HERE` indicates arrival at an exit.
- The server records elapsed wall-clock time from session creation to completion; the local pause menu does not introduce a separate paused state in the REST API or freeze the server clock. Pause blocks local movement and pauses presentation where supported.
- Sessions and the maze cache are held in memory; restarting the server discards active games. There is no persistent account system or saved-game database. The API is intended for the local course demonstration rather than an authenticated public multiplayer deployment.
- The final score consists of collected gems, accepted turns, remaining lives and elapsed time. There is no separate weighted score formula.

## 5. Architecture

The application uses a three-layered Java server and an Angular client organized around MVC responsibilities.

```text
Browser (Angular / Three.js)
    Components, keyboard input, camera, HUD, animations
    Typed models and application / API services
                  | HTTP / JSON
                  v
Presentation: REST controllers, DTOs, exception handler
                  |
Application:  GameFacade / DefaultGameFacade
                  |
Domain:       GameEngine, GameSession, Maze, Hero, Enemy,
              strategies, random source, events and spawner
                  |
Supporting components: repositories, maze adapters,
                       DTO adapter and HUD projector
```

Controllers translate HTTP requests into application operations. The facade manages session creation, lookup, restart and deletion. The domain implements the rules without depending on Spring MVC or Angular. The repository and adapters isolate storage and format-specific work. Spring configuration wires collaborators through dependency injection.

The browser can interpolate movement and play animations in anticipation of server responses, but the returned Java state is authoritative. The client does not decide whether a life is lost, a gem is collected or a game is won.

### 5.1 Main modules

| Location | Responsibility |
| --- | --- |
| `server/.../domain/model` | Maze, positions, cells, entities and game snapshots |
| `server/.../domain/engine` | Turn sequence, hazards, collision handling and gem spawning |
| `server/.../domain/creation` | Initial enemy construction and session assembly |
| `server/.../domain/strategy` | Interchangeable difficulty implementations and registry |
| `server/.../domain/events` | Event records, publisher and observer contract |
| `server/.../domain/random` | Injectable seeded randomness |
| `server/.../facade` | Application operations and per-session runtime setup |
| `server/.../adapter` | Maze loading, DTO mapping and HUD projection |
| `server/.../repository` | In-memory repository and shared registry |
| `server/.../api` | REST controllers, DTOs and structured errors |
| `client/src/app/features/game` | Screens, HUD, game board, character controls, environment builders |
| `client/src/app/services` | API communication, session state, game controls and HUD store |
| `client/src/app/models` | Typed representations of server data |

The Java paths above are relative to `server/src/main/java/com/alexu/cse223/labyrinth/` (with `server/.../` used as shorthand).

### 5.2 Event-driven HUD

`GameEngine` publishes events through `GameEventPublisher`. `InProcessGameEventPublisher` notifies registered `GameEventObserver` instances, including `HudProjector`. The projector initializes from the session and processes `HeroMoved`, `LifeLost`, `GemCollected`, `TeleportedThroughLoophole`, `GameEnded` and `TurnCompleted`; the last event reconciles the projection with the final state. `GameDtoAdapter` maps the result to `HudDto`. Angular updates its HUD store from the initial snapshot and subsequent move responses rather than polling the domain.

## 6. Design patterns

| Pattern | Classes | Design reason / change supported |
| --- | --- | --- |
| Factory (simple factory) | `EnemyFactory` | Centralizes initial enemy construction; changing initialization is localized to the creation path. |
| Builder | `GameSessionBuilder` | Assembles a session from its maze, seed, difficulty, player, lives, enemy positions and gems without a long positional constructor. |
| Singleton | `GameRegistry` | A private constructor and eagerly initialized static instance provide a single session/maze registry. Concurrent maps protect individual map operations. |
| Facade | `GameFacade`, `DefaultGameFacade` | Gives REST controllers a small application interface and hides engine, repository, strategy and observer orchestration. |
| Observer | `GameEventPublisher`, `InProcessGameEventPublisher`, `GameEventObserver`, `HudProjector` | New event consumers can be subscribed without coupling the engine to HUD rendering. |
| Strategy | `EnemyMovementStrategy`, `RandomWalkStrategy`, `GreedyChaseStrategy`, `ShortestPathChaseStrategy`, `EnemyStrategyRegistry` | A new movement algorithm can implement the strategy interface and be registered without editing the engine. |
| Adapter | `MazeSource`, `JsonMazeSource`, `LegacyTextMazeAdapter`, `GameDtoAdapter` | Maze format and HTTP representations can change independently of the domain model. |

`GameRegistry` is an explicit Java Singleton, not merely a Spring singleton-scoped bean: its private constructor and `getInstance()` control construction even outside Spring. The in-memory repository uses this registry. Concurrent collections do not by themselves make every compound application operation atomic; accepted turns are synchronized at the engine level.

The factory is described accurately as a simple factory, not as an inheritance-based GoF Factory Method. The existing replacement-enemy path in `GameEngine` directly constructs the replacement; routing that path through the factory is a possible improvement. A fourth backend difficulty can be introduced by registering a strategy in the configuration; the existing Angular difficulty selector also needs updating to expose it to players.

## 7. Determinism and performance

### 7.1 Seeded randomness

Section 2.5 prohibits direct `Math.random()` calls. Gameplay decisions use the injectable Java `RandomSource` abstraction and `SeededRandomSource`. Initial guardian placement and the per-session engine use seeded streams. The seed is supplied when creating a session, or generated once when omitted; the stored seed is reused on restart. Given the same maze, difficulty, seed and sequence of accepted moves, gameplay decisions are repeatable. UUIDs and elapsed time are resource identifiers and clock measurements, not gameplay choices, so complete JSON responses need not be byte-identical across replays.

Frontend visual effects use independent `SeededVisualRandom` streams (Mulberry32) derived from the effect name and maze layout. Loading facts rotate in a fixed order. Torch particles remain frame-time-dependent, but this has no effect on server rules. The source audit covers first-party application code, not third-party library internals.

### 7.2 Communication and rendering

The static maze layout is fetched at game start and retained in the browser. Each movement request returns only dynamic state, ordered events and the HUD projection; an additional HUD request is not needed after each move. Initial creation and restart still retrieve the HUD for the initial compass. Three.js separates static geometry from moving characters and uses instanced rendering for repeated maze geometry to reduce draw-call overhead. These optimizations preserve the turn-based backend and do not claim an unmeasured FPS or latency improvement.

## 8. Fight animations and audio assets

Enemy contact triggers one combined fight scene with a single `Fight` animation clip, rather than starting separate independent hero and mummy clips. The normal hero and attacking guardian models are hidden while the combined scene plays; unrelated enemies are unaffected. Camera visibility is kept separate from combat visibility. The hero is restored at the entrance only if the authoritative state has remaining lives.

Place the following files in `client/public/`:

| Hero / companion | `models/fight/` | `audio/fight/` |
| --- | --- | --- |
| Hero 1 / Peacock | `hero-mummy-fight.glb` | `peacock.mp3` |
| Hero 2 / Owl | `hero2-mummy-fight.glb` | `owl.mp3` |
| Hero 3 / Eagle | `hero3-mummy-fight.glb` | `eagle.mp3` |
| Hero 4 / Parrot | `hero4-mummy-fight.glb` | `parrot.mp3` |

Keep the ordinary hero models (`models/hero1.glb` through `models/hero4.glb`), existing guardian assets, textures, cinematic videos, `audio/labyrinth_ambience.ogg` and legacy fight assets in their original locations. Combined fight files must include both `Hero_HeroRig` and `Mummy_MummyRig` and a positive-duration `Fight` clip. Older combined filenames are accepted only when those checks pass; an ordinary standalone hero animation is not a combined duel. If no valid combined file can be loaded, the renderer uses its existing fallback death behavior.

Each companion sound starts with its fight, at 65% volume, without looping. Clips of approximately three seconds are recommended. Audio follows the fight's mute, pause and cleanup lifecycle; missing or browser-blocked audio is optional and must not prevent the fight. A well death does not play bird combat audio. Asset loading and animation timing are presentation concerns, not gameplay rules.

See [fight asset setup](docs/fight-assets.md) and [deterministic randomness](docs/deterministic-randomness.md) for the detailed integration and checks. The generated companion audio effects are synthesized, not recordings of real birds. Include any required asset credits or licenses with the final binary assets.

## 9. REST API

Base URL: `http://localhost:8080/api`. Requests with bodies use `Content-Type: application/json`. Game IDs are UUIDs. The complete contract is in [docs/api.md](docs/api.md).

| Method | Path (relative to `/api`) | Success | Purpose |
| --- | --- | --- | --- |
| GET | `/mazes` | 200 | Ordered catalogue of maze IDs and dimensions |
| GET | `/mazes/{id}` | 200 | Static layout, entrance, exits and portals |
| POST | `/games` | 201 | Create a game; return full state and `Location` header |
| GET | `/games/{id}` | 200 | Retrieve current game state |
| POST | `/games/{id}/moves` | 200 | Apply a move and return dynamic state, events and HUD |
| GET | `/games/{id}/hud` | 200 | Read the HUD projection |
| POST | `/games/{id}/restart` | 200 | Restart using original settings; returns a new game ID |
| DELETE | `/games/{id}` | 204 | Delete session and runtime data |

### Example requests

List available mazes:

```bash
curl http://localhost:8080/api/mazes
```

Start a reproducible game:

```bash
curl -X POST http://localhost:8080/api/games \
  -H 'Content-Type: application/json' \
  -d '{"mazeId":"karnak-the-sun-court","levelId":"MEDIUM","playerName":"Explorer","seed":42}'
```

Copy the returned `id` into the following command (replace `GAME_ID`):

```bash
curl -X POST http://localhost:8080/api/games/GAME_ID/moves \
  -H 'Content-Type: application/json' \
  -d '{"direction":"RIGHT"}'
```

`mazeId` and `levelId` are required. The default player name is `Player`; `seed` is optional. Directions are `UP`, `DOWN`, `LEFT` and `RIGHT` (case-insensitive).

The full game response contains `id`, `mazeId`, `status`, `heroPosition`, `lives`, `turnCount`, `gemsCollected`, `enemies`, `gems` and `elapsed`. Move responses contain `accepted`, `rejection`, `state`, `events` and `hud`; the move-state DTO omits unchanged resource identifiers. Events have the shape `{"type":"EventName","data":{...}}`.

Event types: `HeroMoved`, `LifeLost`, `EnemyDefeated`, `GemCollected`, `TeleportedThroughLoophole`, `GemSpawned`, `GameEnded` and `TurnCompleted`. `EnemyDefeated` identifies the enemy index and collision position, and includes a replacement position only when a replacement exists.

The HUD returns `lives`, `gemsCollected`, `turns`, `position`, `status`, `levelId` and `compass`.

### Error handling

| HTTP status | Error code | Meaning |
| --- | --- | --- |
| 400 | `BAD_REQUEST` | Invalid request, malformed JSON, direction or identifier, or rejected move |
| 404 | `GAME_NOT_FOUND` | Unknown game ID |
| 404 | `MAZE_NOT_FOUND` | Maze file not found |
| 409 | `GAME_FINISHED` | Attempt to move a completed game |

Handled errors use `{"code":"...","message":"..."}` instead of exposing Java exceptions. A rejected movement is a 400 error and does not advance the turn counter.

## 10. Testing and verification

The backend uses JUnit 5, Mockito, Spring MVC controller tests and JaCoCo. The frontend uses the Angular test runner with Vitest and mocked rendering/audio collaborators where appropriate.

Run the final server tests and coverage enforcement:

```bash
mvn -f server/pom.xml clean -Pcoverage-enforce verify
```

The assignment requires at least 80% server line coverage. The team's Maven `coverage-enforce` profile sets a stricter threshold of 85%. The archived JaCoCo report contains 913 covered lines and 158 missed lines (85.25%). This is the recorded snapshot result, not a fresh test run of the final commit. Regenerate the report before submission; the configured output is `docs/coverage/`.

| Test area | Example test classes |
| --- | --- |
| Legal/illegal moves, collision, well, portal, gems, win/loss | `GameEngineTest`, `GemSpawnerTest` |
| Maze invariants and loading | `MazeTest`, `MazeSourceTest` |
| Difficulty strategies and seeded randomness | `EnemyMovementStrategyTest`, `SeededRandomSourceTest` |
| Event delivery, HUD and combat DTO | `ObserverTest`, `HudProjectorTest`, `GameDtoAdapterDefeatTest` |
| Creation, storage and session operations | `EnemyFactoryTest`, `GameSessionBuilderTest`, `GameRegistryTest`, `DefaultGameFacadeTest` |
| REST endpoints and error responses | `GameControllerWebTest` |

Run the client checks from the project root:

```bash
npm --prefix client ci
npm --prefix client test
npm --prefix client run build
```

Check first-party source for prohibited calls:

```bash
git grep -nE 'Math[[:space:]]*\.[[:space:]]*random[[:space:]]*\(' -- client/src server/src scripts
```

No output (exit code 1) means no matching calls. Generate Javadoc separately:

```bash
mvn -f server/pom.xml javadoc:javadoc
```

The Javadoc plugin is configured to write under `docs/javadoc/`. Inspect the generated HTML and resolve warnings about missing public-method documentation before submission.

### Manual acceptance checks

- Start all four heroes and test each difficulty. Verify that wall movement does not consume a turn.
- Collect a gem, use a portal, fall into a well, collide with a guardian and verify that surviving guardians are unaffected by replacement.
- Test a final-life death, loss cinematic, victory, restart and return to the menu.
- Check the four camera views, sound toggle, optional missing audio, fight-model visibility, and audio cleanup when pausing or leaving a game.
- Test the full asset directory in the browser, check for console/network errors and verify the submitted code runs from a clean checkout.

### Known limitations

The maze validator checks dimensions, entrance/exit metadata, reciprocal portals and at least one reachable exit. The assignment requires every exit to be reachable: a separate non-wall graph check of all 53 archived catalogue layouts found every listed exit reachable, but the runtime validator still needs a stronger check for newly supplied malformed multi-exit mazes. This graph check does not establish a guaranteed winning path against enemies or under forced portal/well effects.

Other current boundaries are in-memory storage, a straight-bearing compass, the factory and difficulty-selector limitations described in Section 6, and frame-dependent cosmetic animation. Visual fight quality and asset playback depend on the browser and the installed models/audio; structural and mocked tests are not substitutes for a final live demo. The archived coverage report should not be treated as proof that later edits have been tested.

## 11. Documentation and submission

| Document | Location |
| --- | --- |
| Documentation index | [docs/README.md](docs/README.md) |
| Server guide | [server/README.md](server/README.md) |
| Client guide | [client/README.md](client/README.md) |
| REST API | [docs/api.md](docs/api.md) |
| UML and architecture | [docs/uml/README.md](docs/uml/README.md) and editable diagrams under `docs/uml/` |
| Generated Javadoc | `docs/javadoc/` |
| JaCoCo report | [docs/coverage/index.html](docs/coverage/index.html) |
| Final project report | `docs/report.pdf` |
| Presentation video | `docs/video/presentation.mp4` (or the final submitted video link) |

The UML folder contains the use-case model with include/extend relationships and the textual play-one-turn scenario, API sequence diagrams, class diagrams, architecture views, activity diagram and lifecycle state machine. Keep editable sources and PNG/PDF exports synchronized with the final implementation. The final report contains the design rationale, pattern table, coverage figure, assumptions and team contribution statement.

### Presentation video

The presentation must be at most ten minutes, in MP4 format. All four team members present a part. The demo shows the submitted commit hash before gameplay, followed by a win, life loss, loophole, gem collection and difficulty change. Place the final video at [docs/video/presentation.mp4](docs/video/presentation.mp4), or replace this link with the actual submitted video URL once uploaded. The asset-free archive does not contain the final video.

Before recording:

```bash
git rev-parse HEAD
git status --short
```

The demonstrated code must match the submitted commit. Submit the repository link or `CSE223_Project_Team<NN>.zip` with the server, client and assets, generated Javadoc and coverage HTML, UML sources and exports, final report, README and video. The course report limit is 12 pages excluding diagrams.

## References

- CSE 223, *The Labyrinth of Alexandria* project specification, Sections 2–7.
- [Spring Boot](https://spring.io/projects/spring-boot), [Angular](https://angular.dev/) and [Three.js](https://threejs.org/docs/) documentation.
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/) and [JaCoCo](https://www.jacoco.org/jacoco/) documentation.
- Project source, API reference, UML models and generated test report.
