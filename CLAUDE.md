# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository shape

This repo contains two independent applications:
- `backend/`: Spring Boot 4 service (Java 21, Maven wrapper included)
- `frontend/`: React 19 app built with Vite

Workflows are per-folder: run backend commands from `backend/`, frontend commands from `frontend/`.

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

## High-level architecture

### Backend architecture

- Spring Boot entrypoint is `backend/src/main/java/com/quranhifd/backend/BackendApplication.java`.
- The current domain package root is `com.quranhifd.backend.quran` with an initial domain model at `quran/domain/model/Reciter.java`.
- `application.yaml` currently only sets `spring.application.name`, so infra (DB, security, external services) is not wired yet.
- Testing baseline is a context-load test in `backend/src/test/java/com/quranhifd/backend/BackendApplicationTests.java`.

The backend follows **DDD (Domain-Driven Design)** with the following layers under `quran/`:
- `domain/model/` — Aggregate roots and entities (`Ayah`, `Surah`, `Reciter`)
- `domain/values/` — Value objects (`AyahId`, `AyahContent`, `SurahId`, `PageNumber`, etc.)
- `domain/factory/` — Factories (`AyahFactory`)
- `domain/service/` — Domain services (`QuranRules`)
- `domain/provider/` — Provider interfaces (`QuranMetadataProvider`)
- `infrastructure/provider/` — Infrastructure implementations (`JsonQuranMetadataProvider`)

Application and presentation layers (use cases, controllers) are not yet implemented.

### Frontend architecture

- Vite bootstraps React from `frontend/index.html` to `frontend/src/main.jsx`.
- `main.jsx` renders a single root component, `App`.
- `App.jsx` is still template-style UI (counter/demo links), so no API integration or routing state exists yet.
- Vite config is minimal (`@vitejs/plugin-react` only), and ESLint flat config targets JS/JSX with React hooks/react-refresh rules.

Implication for future work: frontend is currently a single-page starter shell; feature work will require introducing app structure (state/data layer, routing, feature components) as the project grows.

## Notes from existing docs/config

- Root `README.md` is currently only a title and does not define workflow details.
- Backend `HELP.md` is Spring Initializr boilerplate; use `pom.xml` and wrapper commands above as the source of truth for day-to-day development.
  , Spring Boot 4 has native API versioning built into the framework.