# Server (Java 25 + Spring Boot)

This directory contains Maven configuration, a Spring Boot entry point, and empty Java type shells.

- `api` — REST controller and DTO placeholders.
- `facade` — one domain entry-point placeholder.
- `domain` — framework-independent game model, rules and pattern placeholders.
- `adapter` — maze source / DTO / HUD adapter placeholders.
- `repository` — in-memory storage / explicit Singleton placeholders.
- `config` — wiring placeholders.

No REST routes, rules, strategies, observers, loaders, repositories, or tests are implemented.

After an enemy collision, its cell is excluded from replacement candidates so the replacement appears elsewhere. If no other unoccupied `FLOOR` cell is available, the enemy is removed without replacement and the game continues with one fewer enemy. Replacement spawns use the session's injected random stream and only consider unoccupied `FLOOR` cells.

Run: `mvn spring-boot:run` (requires JDK 25 + Maven).
