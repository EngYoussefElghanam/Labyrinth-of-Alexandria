# Client guide

The client is an Angular application that renders the maze and sends player actions to the Spring Boot API. The root [README](../README.md) explains how to start both parts; the [API reference](../docs/api.md) documents the server contract consumed by the client.

## Main areas

- `src/app/features/game/` — game page, board, HUD, start, pause, and finish screens.
- `src/app/services/` — API requests, game flow, returned events, and HUD state.
- `src/app/models/` — TypeScript representations of game and maze data.
- `src/styles.css` — global application styles.

The Angular development server runs at `http://127.0.0.1:4200`; `proxy.conf.json` forwards API calls to the backend. Install locked dependencies and build the client from the repository root with:

```bash
npm --prefix client ci && npm --prefix client run build
```

Start the client alone with `npm --prefix client start` after the backend is running.
