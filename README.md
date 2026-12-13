# The Labyrinth of Alexandria

A turn-based maze game for CSE 223. The Java 25 / Spring Boot server owns the game rules and JSON REST API. The Angular client provides the browser interface.

## Build and run

Requirements: JDK 25, Maven, Node.js 22.22.3, 24.15.0, or 26+ with npm, and GNU Make. On Windows, install GNU Make; the run script handles Windows, macOS, and Linux process management.

From the project root, run the whole application:

```bash
make run
```

The run script stops existing listeners on ports 4200 and 8080 before starting both application parts. The client is at `http://127.0.0.1:4200`; its development proxy sends API requests to the server. To build and verify the server, including the 85% line-coverage check:

```bash
mvn -f server/pom.xml clean -Pcoverage-enforce verify
```

To build the client separately:

```bash
npm --prefix client ci && npm --prefix client run build
```

## Project documentation

- [Documentation index](docs/README.md)
- [Server guide](server/README.md)
- [Client guide](client/README.md)
- [UML guide](docs/uml/README.md)
- [Presentation video guide](docs/video/README.md)
- [REST API reference](docs/api.md)
- [Complete UML model (17 pages)](docs/uml/labyrinth-of-alexandria-uml.drawio)
- [Architecture model (4 editable pages)](docs/uml/architecture.drawio)
- [Combined UML and architecture PDF (21 pages)](docs/uml/labyrinth-of-alexandria-uml.pdf)
- [Generated Javadoc](docs/javadoc/apidocs/index.html)
- [JaCoCo coverage report](docs/coverage/index.html)
- [Final report](docs/report.pdf) (add the completed report before submission)

## Assumptions and game rules

- Maze coordinates are zero-based: `x` is the column and `y` is the row. The top-left cell is `(0, 0)`.
- A game starts with three lives. Wells and enemy contact each cost one life and return the hero to the entrance only if lives remain. On the final life, the hero stays at the death cell and the game ends without a respawn. Enemy contact also defeats the attacking guardian; a legal seeded replacement can appear after surviving enemies move, but never on a terminal turn. A gem grants one life up to a maximum of five.
- The player wins by reaching any exit and loses when lives reach zero. Finished games reject further moves.
- Loopholes are paired portals. Entering one teleports the hero to its partner without immediately triggering the destination portal again.
- Gems spawn on free floor cells with probability 0.15 per accepted turn, with at most three on the board.
- The HUD compass points toward the nearest exit by Manhattan distance; it is a bearing, not a route around walls.
- Easy enemies walk randomly, Medium enemies chase within their sensing radius, and Hard enemies use a shortest traversable path.
- Games are stored in memory. Restarting the server clears active games.

## Presentation video

Add the submitted MP4 at [`docs/video/presentation.mp4`](docs/video/presentation.mp4), or change this link to the chosen filename. The video must be no longer than 10 minutes and should show the submitted commit hash.

## Submission contents

Submit this project as `CSE223_Project_Team<NN>.zip` or share the repository with the TA. Include the generated Javadoc and JaCoCo HTML under `docs/javadoc/` and `docs/coverage/`, the completed `docs/report.pdf`, the UML sources under `docs/uml/`, and the presentation video under `docs/video/`.
