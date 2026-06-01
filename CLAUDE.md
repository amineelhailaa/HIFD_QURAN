# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository shape

This repo contains two independent applications:
- `backend/` — Spring Boot 4 service (Java 21, Maven wrapper included)
- `frontend/` — React 19 app built with Vite

Workflows are per-folder: run backend commands from `backend/`, frontend commands from `frontend/`.

## Architecture source of truth

Before writing code, **read `doc/app_brain.md`** — it is the authoritative orientation doc for this repo. It defines:
- The three bounded contexts under `com.quranhifd.backend`: `quran/` (only one with real code today), `memorization/`, `identity/`.
- The hexagonal layering (domain / application / infrastructure / shared) used in every context, and the one-way dependency direction.
- The hard rules (no Spring annotations in `domain/`, value objects are records with constructor validation, aggregates own their invariants, etc.).
- A live list of "active gotchas" — known DDD violations and broken files that will bite you if you don't read them first.

Other reference docs in `doc/`:
- `architecture-selection.md` — full DDD scorecard with findings (severity-ordered). Read this before refactoring or extending the domain.
- `ayah-audio-url-resolver.md` — design for the (not yet implemented) `AyahAudioUrlResolver` port + per-CDN adapter strategy.

## Stack pin (critical)

- **Spring Boot 4.0.6** (not 3.x) — API surface differs.
- **Jackson 3** — imports are `tools.jackson.*`, **not** `com.fasterxml.jackson.*`. Do not use the old package.
- Web stack is `spring-boot-starter-webmvc` (servlet, not reactive).
- **Java 21** — prefer records, sealed types, pattern switch.
- PostgreSQL driver is on the classpath but **JPA / Spring Data is NOT**, and no datasource is configured. Persistence is intentionally undecided.
- Spring Boot 4 has native API versioning built into the framework.

## Common commands

### Backend (`backend/`)

- Run app (Windows): `./mvnw.cmd spring-boot:run`
- Run app (macOS/Linux): `./mvnw spring-boot:run`
- Run tests: `./mvnw.cmd test`
- Run a single test class: `./mvnw.cmd -Dtest=BackendApplicationTests test`
- Run a single test method: `./mvnw.cmd -Dtest=BackendApplicationTests#contextLoads test`
- Build jar: `./mvnw.cmd clean package`

### Frontend (`frontend/`)

- Install dependencies: `npm install`
- Start dev server: `npm run dev`
- Build production bundle: `npm run build`
- Lint: `npm run lint`
- Preview production build: `npm run preview`

Note: there is currently no frontend test runner configured in `package.json`.

## CI

`.github/workflows/backend.yml` runs `./mvnw test` on pushes that touch `backend/**`, on Ubuntu with Temurin Java 21. Run the same command locally before pushing.

## High-level architecture (summary)

The full layering rules and naming conventions live in `doc/app_brain.md`. The short version:

- Three bounded contexts: `quran/`, `memorization/`, `identity/`. Each is a package under `com.quranhifd.backend`.
- Hexagonal layering per context: `domain/` (pure Java, no Spring/Jakarta/Jackson) → `application/` (use cases + ports) → `infrastructure/` (adapters, web, persistence, config). Dependency direction is one-way: `infrastructure → application → domain`.
- Within `domain/`: `model/` (aggregates, entities — prefer `final` fields), `values/` (Java records with compact-constructor validation), `repository/` and `provider/` (port interfaces), `service/` and `factory/` (POJOs, not `@Service`).
- Within `application/`: `usecase/{command,query}/`, `port/{in,out}/`, `dto/`, `mapper/`.
- Within `infrastructure/`: `config/` (bean wiring — this is where `@Configuration` lives), `in/web/`, `out/persistence/{adapter,jpa,mapper}/`, `provider/`, `Adapter/` (note: existing folder is capital A, a known inconsistency — don't propagate).
- Cross-context coupling goes through application-layer ports or domain events, never direct imports of another context's `domain/`.

The backend's current domain model is in `quran/domain/model/` (`Ayah`, `Surah`, `Reciter`) with value objects in `quran/domain/values/`. Use cases are not yet implemented; the first one is being scaffolded at `quran/application/port/in/FetchAyahAudioUrlUseCase.java`.

## Known issues to fix (not bugs to copy)

From `doc/app_brain.md` and `doc/architecture-selection.md`:
- `quran/domain/repository/AyahRepository.java` does not compile — `String getAyahUrl` with no parens or semicolon. Fix before anything else.
- `QuranRules` is annotated `@Service` in the domain layer — a DDD violation. Don't copy this pattern. New domain classes are POJOs; register them via `@Configuration` under `infrastructure/config/`.
- `AyahFactory` is not a Spring bean, so it can't be `@Autowired` until you register it.
- `Reciter` has no constructor and no getters — don't try to instantiate it as-is.
- `Surah.createAyah(...)` and `AyahFactory.create(...)` both produce an `Ayah`. The aggregate boundary is unresolved — pick one path per use case.
- `application.yaml` is empty beyond the app name. Adding a datasource means also choosing a migration tool (none exists yet).
- Frontend is a starter shell — no API integration, no router, no test runner.

## Notes

- Root `README.md` is just the project title ("Elearning-9or2an") and defines no workflow details.
- Backend `HELP.md` is Spring Initializr boilerplate; use `pom.xml` and the wrapper commands above as the source of truth.
