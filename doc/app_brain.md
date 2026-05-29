# app_brain.md — read this first

Short orientation for any AI generating code in this repo. Goal: produce code that fits without breaking the rest. **Read this top-to-bottom before writing anything.**

---

## What the app is
**HIFD_QURAN** — a Quran memorization (hifd) e-learning app.
- `backend/` — Spring Boot 4 / Java 21 REST API.
- `frontend/` — React 19 + Vite (independent workflow).
- Project is **early-stage scaffolding**. Most folders are `.gitkeep` placeholders.

## Stack pin (critical)
- **Spring Boot 4.0.6** (not 3.x). API surface differs in places.
- **Jackson 3** — imports are `tools.jackson.*`, **not** `com.fasterxml.jackson.*`. Do not use the old package.
- Web stack is `spring-boot-starter-webmvc` (servlet, not reactive).
- **Java 21**: prefer records, sealed types, pattern switch.
- PostgreSQL driver is on the classpath but **JPA / Spring Data is NOT**, and no datasource is configured. Treat persistence as undecided.

## Layout — the rule that decides where a file goes

Three bounded contexts under `com.quranhifd.backend`:
- `quran/` — Quran data & rules (Ayah, Surah, Reciter). **Only context with real code today.**
- `memorization/` — hifd progress, revisions (the actual product, currently empty).
- `identity/` — users, auth (currently empty).

Each context uses **hexagonal layering**:

```
{context}/
├── domain/              ← pure Java, no Spring, no Jakarta, no Jackson
│   ├── model/           aggregates & entities
│   ├── values/          value objects (Java records with constructor validation)
│   ├── service/         domain services (POJOs)
│   ├── factory/         factories (POJOs)
│   ├── repository/      ports (interfaces)
│   ├── provider/        ports for read-only metadata
│   ├── event/           domain events
│   └── exception/       domain exceptions
├── application/
│   ├── usecase/{command,query}/   use case classes
│   ├── port/{in,out}/             interfaces driving / driven by use cases
│   ├── dto/                       application-layer DTOs
│   └── mapper/                    domain ↔ DTO
├── infrastructure/
│   ├── config/                    @Configuration, bean wiring
│   ├── in/web/{controller,dto,exception}/
│   ├── in/messaging/
│   ├── out/persistence/{adapter,jpa,mapper}/
│   ├── out/messaging/
│   ├── adapter/                   external HTTP adapters (note: existing folder is `Adapter`, capital A — non-standard, expected to be renamed)
│   └── provider/                  adapters for domain providers
└── shared/{common,utils}/
```

**Dependency direction is one-way**: `infrastructure → application → domain`. The domain imports nothing from outside its own package and the JDK.

## Hard rules (don't break these)
1. **No Spring annotations in `domain/`**. No `@Service`, `@Component`, `@Autowired`, `@Transactional`. Wire domain classes from `infrastructure/config/{Context}Config.java`.
2. **No Jakarta / JPA / Jackson imports in `domain/`**.
3. **Value Objects are records** with validation in the compact constructor. Existing examples: `AyahRankInSurah`, `SurahRank`, `PageNumber`, `AyahContent`.
4. **Entities are immutable** by default — mark fields `final`. Mutate by returning a new instance.
5. **Aggregates own their invariants**. Cross-aggregate rules go in a domain service (current example: `QuranRules`).
6. **Ports live in `domain/repository`, `domain/provider`, or `domain/service`**; adapters live in `infrastructure/`.
7. **One bounded context never imports from another's `domain/`**. Cross-context coupling goes through application-layer ports or events.
8. **Tests** live in the matching `src/test/java` package. JUnit 5 + Mockito. Existing pattern: one test class per domain class.

## Naming conventions seen in code
- Value objects: `XxxId` (UUID), `XxxRank` / `XxxNumber` / `XxxCount` (int), `XxxContent` / `XxxName` (String wrapper).
- Validation in records: `Objects.requireNonNull(...)` for nulls, `IllegalArgumentException` for range/empty checks. Mirror this style.
- Domain port interfaces: noun, no `I` prefix. Adapters: `{Source}{Port}` (e.g. `JsonQuranMetadataProvider`, `AlQuranApi...`).
- Java packages are lowercase. **Exception**: `quran.infrastructure.Adapter` exists with a capital A — known inconsistency, do not propagate.

## Build & test
From `backend/`:
- Build: `./mvnw.cmd clean install`
- Run: `./mvnw.cmd spring-boot:run`
- All tests: `./mvnw.cmd test`
- Single test class: `./mvnw.cmd -Dtest=QuranRulesTest test`
- Single method: `./mvnw.cmd -Dtest=QuranRulesTest#acceptsAnAyahWithinTheSurahRange test`

## Active gotchas (will bite you)
1. **`backend/.../quran/domain/repository/AyahRepository.java` does not compile** today (`String getAyahUrl` with no parens or semicolon). Fix before anything else, or your build will fail.
2. **`QuranRules` is annotated `@Service` in the domain layer** — that's an existing DDD violation, not a pattern to copy. New domain classes go without Spring annotations; register them in a `@Configuration` under `infrastructure/config/`.
3. `AyahFactory` is **not** a Spring bean while `QuranRules` is. Don't `@Autowired` `AyahFactory` until it's registered.
4. `Reciter` has no constructor and no getters. Don't try to instantiate it as-is.
5. Both `Surah.createAyah(...)` and `AyahFactory.create(...)` can produce an `Ayah`. The aggregate boundary is unresolved — pick one path per use case and document it.
6. `application.yaml` is empty beyond the app name. Adding a datasource means also choosing a migration tool (none exists yet).
7. Frontend is a starter shell; no API integration, no router, no test runner.

## Reference docs in this folder
- `architecture-selection.md` — full architecture review with ratings & alternatives.
- `ayah-audio-url-resolver.md` — designed but **not yet implemented** (port + adapter strategy for audio CDNs).

## When in doubt
- Adding domain logic? → `domain/` of the matching context, no Spring.
- Adding a use case? → `application/usecase/`, depends only on `domain/` and `application/port/out`.
- Adding HTTP, DB, or external API code? → `infrastructure/`, depends on `application` and `domain`.
- Adding a value? → make it a record with validation.
- Crossing bounded contexts? → don't, use a port or an event.
