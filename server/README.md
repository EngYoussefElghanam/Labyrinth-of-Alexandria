# Server guide

The backend is a Java 25 and Spring Boot application. Its rules and state live in `src/main/java/com/alexu/cse223/labyrinth/domain`; controllers expose the game and maze REST resources. See the [root README](../README.md) for the whole-project overview and [API reference](../docs/api.md) for endpoint details.

## Packages

- `api/controller` — HTTP endpoints and request dispatch.
- `api/dto` — JSON request and response types.
- `api/error` — application exceptions and structured error responses.
- `adapter` — maze input, HUD projection, and API DTO mapping.
- `domain/model` — maze, game session, actors, positions, and state.
- `domain/engine` — turn processing and gem spawning.
- `domain/events` — event types and the in-process publisher.
- `domain/strategy` — Easy, Medium, and Hard enemy movement.
- `domain/creation` — session builder and enemy factory.
- `facade` — coordinates the API, game engine, maze source, and repository.
- `repository` — in-memory game storage and registry.
- `config` — Spring dependency wiring and web configuration.

## Commands

From the repository root, run the complete application with `make run`. Run server tests and enforce the assignment coverage threshold with:

```bash
mvn -f server/pom.xml clean -Pcoverage-enforce verify
```

This writes the JaCoCo HTML report to [`docs/coverage/index.html`](../docs/coverage/index.html). Generate Javadoc HTML with:

```bash
mvn -f server/pom.xml javadoc:javadoc
```

The generated API documentation is submitted under `docs/javadoc/`.
