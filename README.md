# The Labyrinth of Alexandria — EMPTY SKELETON

This repository is a **blank starting structure**, not a game implementation.
It follows the folder organization and technology requirements in the CSE 223 assignment.

## What exists

- `server/` — Java **25**, Spring Boot/Maven configuration and a minimal application entry point.
- `client/` — Angular configuration and minimal bootstrapped placeholder views.
- Empty Java classes/interfaces named for the mandatory layers and pattern roles.
- Empty service/model shells on the client.
- `docs/` — checklists and **unfilled** UML/report placeholders.
- `server/src/test/` — **empty** test class placeholders.

## What does NOT exist

No playable maze; no level data; no game rules; no enemy algorithms; no events/observers;
no functioning Singleton, Adapter, Builder, Factory, Facade or Strategy implementations;
no REST endpoints; no HTTP requests; no connected HUD; no completed tests, diagrams, or report.
The pattern names reserve places for your team's own designs—they are **not implementations**.

## Run the empty shells

Requires JDK 25, Maven, and a Node.js version supported by the Angular release in `client/package.json`.
From the repo root, run these in separate terminals:

```bash
mvn -f server/pom.xml spring-boot:run
```

```bash
npm --prefix client install
npm --prefix client start
```

Spring Boot starts with **zero implemented game routes**; Angular displays a placeholder page.

## Assignment handoff

Read `docs/assignment-checklist.md`, `docs/api.md`, and `docs/team-plan.md`.
Your team should design the UML and agree on contracts **before** filling in the types.
The professor requires two real maze files, working REST/API/UI, tests with >=80% JaCoCo line coverage,
complete Javadoc, diagrams, report, and video before submission.
