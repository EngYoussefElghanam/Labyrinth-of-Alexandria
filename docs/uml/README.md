# UML guide

The editable PlantUML diagrams in this directory describe the current system. For build instructions and project assumptions, see the [root README](../../README.md); for request and response details, see the [API reference](../api.md).

- [`use-cases.puml`](use-cases.puml) — player and game use cases.
- [`start-game-sequence.puml`](start-game-sequence.puml) — creation request across the client, controller, facade, builder, and repository.
- [`move-sequence.puml`](move-sequence.puml) — move processing, events, HUD projection, and response.
- [`domain-classes.puml`](domain-classes.puml) — core domain model and relationships.

Keep these sources in sync with the implemented endpoint and domain behavior. Exported PDF or PNG renderings for the submission can be added beside the editable `.puml` files.
