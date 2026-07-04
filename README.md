# HIFD Quran

HIFD Quran is a Quran memorization web application. It includes a Spring Boot
backend, a React/Vite frontend, PostgreSQL persistence, and Keycloak
authentication.

## Stack

| Area | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4, Maven |
| Frontend | React, Vite, Node 22 |
| Database | PostgreSQL |
| Authentication | Keycloak, OAuth2 Resource Server, JWT |
| Migrations | Flyway |
| API docs | Springdoc OpenAPI |
| Containers | Docker Compose |
| CI | GitHub Actions |

## Project Structure

```text
.
|-- backend/                 # Spring Boot API
|-- frontend/                # React/Vite client
|-- docker/
|   |-- keycloak/            # Realm import
|   `-- postgres/init/       # Postgres init scripts
|-- doc/                     # Architecture/API documentation
|-- docker-compose.yml       # Local development stack
`-- .github/workflows/ci.yml # CI pipeline
```

## Main Features

- Public Quran browsing endpoints for surahs, ayahs, reciters, and audio URLs.
- Keycloak-based login and role-aware API security.
- User identity/profile synchronization.
- Student memorization plans, sessions, streaks, progress, and saved surahs.
- Admin read endpoints for student memorization status.
- Database seeding for Quran data and reciters.

## Architecture

The backend follows a layered/hexagonal style:

- `domain`: business models, value objects, and domain rules.
- `application`: use cases and input/output ports.
- `infrastructure`: web controllers, persistence adapters, Keycloak/security,
  configuration, and external integrations.

The main backend modules are:

```text
backend/src/main/java/com/quranhifd/backend/
|-- identity/
|-- memorization/
|-- quran/
`-- shared/
```

## Local Setup With Docker

Copy the root environment example if you want to override defaults:

```bash
cp .env.example .env
```

PowerShell:

```powershell
Copy-Item .env.example .env
```

Start the local development stack:

```bash
docker compose up --build
```

This starts:

| Service | URL |
| --- | --- |
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Keycloak | http://localhost:8180 |
| PostgreSQL | localhost:5432 |

Default Keycloak admin credentials are defined in `.env.example`:

```text
admin / admin
```

Stop the stack:

```bash
docker compose down
```

Stop the stack and remove persisted database data:

```bash
docker compose down -v
```

## Database Seeding

The seed commands use the backend image and the `seed` Spring profile.

Build the backend image first:

```bash
docker compose build app
```

Seed Quran data and reciters:

```bash
docker compose --profile seed up seed-quran seed-reciters
```

The Postgres init scripts only run when the `pgdata` volume is created for the
first time. If the Keycloak database or realm state needs a clean reset, run:

```bash
docker compose down -v
docker compose up --build
```

## Frontend

Run the frontend locally without Docker:

```bash
cd frontend
npm ci
npm run dev
```

Useful frontend commands:

```bash
npm run lint
npm run build
```

Frontend environment variables are documented in `frontend/.env.example`.

## Backend

Run backend tests:

```bash
cd backend
./mvnw test
```

PowerShell:

```powershell
cd backend
.\mvnw.cmd test
```

Run the backend locally while using Docker for dependencies:

```bash
docker compose up -d db keycloak
cd backend
./mvnw spring-boot:run
```

PowerShell:

```powershell
docker compose up -d db keycloak
cd backend
.\mvnw.cmd spring-boot:run
```

The backend expects database and Keycloak settings through environment
variables. The Docker Compose defaults are documented in `.env.example`.

## API Overview

Public endpoints:

- `GET /api/v1/health`
- `GET /api/v1/quran/**`
- `GET /swagger-ui.html`
- `GET /v3/api-docs`

Authenticated student endpoints:

- `/api/v1/identity/**`
- `/api/v1/memorization/**`

Admin endpoints:

- `/api/v1/admin/**`

The backend validates JWTs issued by the local Keycloak realm:

```text
http://localhost:8180/realms/elearning
```

## CI

GitHub Actions runs the pipeline in `.github/workflows/ci.yml`:

- backend unit tests
- frontend install, lint, and build
- Docker Compose validation and image builds
- backend integration smoke test with Postgres and Keycloak

## Diagrams And Docs

- [Class diagram](doc/class_diagram.jpg)
- [API docs JSON](doc/api-docs.json)