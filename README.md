# HIFD Quran

Quran learning and memorization application.

> This document describes the observed state of the Java backend as of June 1,
> 2026. The backend provides the foundations of the Quran domain, but it does
> not expose an API that can be used by the frontend yet.

## Diagrams

- [Class Diagram](doc/class_diagram.jpg)
- [C4 Diagram](https://s.icepanel.io/qpFx47rRcoA3OP/WpaO)
- [Use Case Diagram](https://miro.com/welcomeonboard/MlJ1TzNienhNZzVXSnhqSExlTXQxeXZVa2dLOVphZ1FxSHkwbHl0S0VpSHJ2TENYOVdJdXJXSGl2UFhhYnZiRXhUbjlxQ0Y1a1IyQUdQNzRYWDc4VzhlNHNpZHlRbDRsUkgwV3ExcmRtRjl5TE5DZ3ZXeG50aVNpZkVIRTJoMDVzVXVvMm53MW9OWFg5bkJoVXZxdFhRPT0hdjE=?share_link_id=855895508558)

## Table of Contents

- [Diagrams](#diagrams)
- [Backend Scope](#backend-scope)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Domain Model](#domain-model)
- [Business Flows](#business-flows)
- [Persistence](#persistence)
- [Progress Status](#progress-status)
- [Tests](#tests)
- [Points of Attention](#points-of-attention)
- [Next Steps](#next-steps)
- [Local Execution](#local-execution)

## Backend Scope

The backend is located in [`backend/`](backend/). It is organized around the
`quran` module, which currently handles:

- surahs (`Surah`);
- ayahs (`Ayah`);
- reciters (`Reciter`);
- validation rules for an ayah within a surah;
- Quran metadata loading for the 114 surahs from a JSON file;
- the foundations of PostgreSQL persistence through Spring Data JPA;
- an Islamic Network adapter for resolving an ayah audio URL.

## Technology Stack

| Component | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Target HTTP API | Spring Web MVC |
| Persistence | Spring Data JPA |
| Target database | PostgreSQL |
| JSON | Jackson |
| Build | Maven Wrapper |
| Tests | JUnit 5, Spring Boot Test, and Mockito |

## Architecture

The code follows a hexagonal architecture that is still under construction:

- the **domain** contains models, value objects, business rules, and repository
  contracts;
- the **application** layer contains input and output ports and use cases;
- the **infrastructure** layer implements JSON metadata access and database
  reads with JPA;
- the HTTP adapter does not exist yet.

### Layer Overview

```mermaid
flowchart TB
    HTTP["REST controller (to create)"]

    subgraph APP["Application layer"]
        IN["Input port: FetchAyahAudioUrlUseCase"]
        UC["FetchAyahAudioUrlUseCaseImpl"]
        OUT["Output port: AyahAudioUrlResolver"]
    end

    subgraph DOMAIN["Domain layer"]
        MODELS["Models and value objects: Surah, Ayah, Reciter"]
        RULES["QuranRules and AyahFactory"]
        REPOS["Repository contracts: Surah, Ayah, Reciter"]
        META["QuranMetadataProvider"]
    end

    subgraph INFRA["Infrastructure layer"]
        JPA["JPA read adapters"]
        SPRING["Spring Data JPA repositories"]
        JSON["JsonQuranMetadataProvider"]
        AUDIO["Islamic Network audio URL adapter"]
    end

    DB[(PostgreSQL to configure)]
    FILE[(quran-metadata.json)]

    HTTP -.-> IN
    IN --> UC
    UC --> REPOS
    UC --> OUT
    REPOS --> JPA --> SPRING --> DB
    RULES --> META --> JSON --> FILE
    OUT --> AUDIO
    RULES --> MODELS
```

### Main Directory Structure

```text
backend/src/main/java/com/quranhifd/backend/
|-- BackendApplication.java
`-- quran/
    |-- application/
    |   |-- port/in/          # Use cases exposed to the future HTTP adapter
    |   |-- port/out/         # Contracts for external services
    |   `-- usecase/          # Application orchestration
    |-- domain/
    |   |-- factory/          # Controlled ayah creation
    |   |-- model/            # Surah, Ayah, and Reciter
    |   |-- provider/         # Quran metadata contract
    |   |-- repository/       # Data read contracts
    |   |-- service/          # Business rules
    |   `-- values/           # Validated value objects
    `-- infrastructure/
        |-- Adapter/          # JPA implementations of repository contracts
        |-- audio/            # CDN mapping lookup and Islamic Network resolver
        |-- persistence/
        |   |-- entity/       # JPA entities
        |   |-- mapper/       # Domain <-> JPA conversions
        |   `-- repository/   # Spring Data JPA interfaces
        `-- provider/         # quran-metadata.json loading
```

## Domain Model

### Business Objects

| Object | Responsibility |
| --- | --- |
| `Surah` | Represents a surah and can create an ayah if its rank does not exceed the allowed number of ayahs. |
| `Ayah` | Represents an ayah, its content, its surah, its rank, and its page. |
| `Reciter` | Represents a reciter with a name and a pseudonym. |

### Value Objects

| Value object | Current validation |
| --- | --- |
| `SurahRank` | Rank between `1` and `114`. |
| `SurahAyahCount` | Strictly positive number. |
| `AyahRankInSurah` | Rank greater than or equal to `1`. |
| `PageNumber` | Number between `0` and `604`. |
| `AyahContent` | Non-null and non-empty content. |
| `SurahId`, `AyahId`, `ReciterId` | Non-null UUID. |

## Business Flows

### Ayah Validation and Creation

This flow is implemented. `QuranRules` reads the metadata loaded from
[`quran-metadata.json`](backend/src/main/resources/quran-metadata.json) to
verify that an ayah rank exists within the requested surah.

```mermaid
sequenceDiagram
    participant Caller
    participant Factory as AyahFactory
    participant Rules as QuranRules
    participant Provider as QuranMetadataProvider
    participant JSON as JsonQuranMetadataProvider
    participant File as quran-metadata.json

    Caller->>Factory: create(surahId, surahRank, content, ayahRank, page)
    Factory->>Rules: validateAyahBelongsToSurah(surahRank, ayahRank)
    Rules->>Provider: getMaxAyahForSurah(surahRank)
    Provider->>JSON: injected implementation
    JSON->>File: metadata loaded at startup
    JSON-->>Rules: maximum number of ayahs
    alt valid rank
        Rules-->>Factory: validation successful
        Factory-->>Caller: new Ayah with generated UUID
    else invalid rank
        Rules-->>Caller: IllegalArgumentException
    end
```

`Surah.createAyah(...)` also provides controlled creation by comparing the
ayah rank with `SurahAyahCount`.

### Reading from PostgreSQL

This flow is implemented at the infrastructure level, but no completed
controller or use case exposes it yet.

```mermaid
sequenceDiagram
    participant Caller as Future use case
    participant Port as Domain repository contract
    participant Adapter as JPA adapter
    participant Jpa as Spring Data repository
    participant DB as PostgreSQL
    participant Mapper

    Caller->>Port: findById(...) / findAll(...) / findBySurahId(...)
    Port->>Adapter: injected implementation
    Adapter->>Jpa: JPA query
    Jpa->>DB: SELECT
    DB-->>Jpa: entity or entities
    Jpa-->>Adapter: JPA entity or entities
    Adapter->>Mapper: toDomain(...)
    Mapper-->>Caller: domain model or models
```

### Retrieving an Audio URL

This flow is implemented at the application and infrastructure levels. It is
not exposed through HTTP yet:

```mermaid
flowchart LR
    A["REST controller (to create)"]
    B["FetchAyahAudioUrlUseCase"]
    C["FetchAyahAudioUrlUseCaseImpl"]
    D["ReciterRepository / AyahRepository / SurahRepository"]
    E["AyahAudioUrlResolver"]
    F["Islamic Network resolver"]
    M["CDN reciter mapping lookup"]
    G["Audio URL"]

    A -.-> B
    B --> C
    C --> D
    C --> E --> F --> M
    F --> G
```

The input contract accepts `ReciterId` and `AyahId`. The use case verifies the
reciter, loads the ayah, loads its surah, then delegates `ReciterId`,
`SurahRank`, and `AyahRankInSurah` to `AyahAudioUrlResolver`.

The Islamic Network implementation reads the external reciter identifier from
`cdn_reciter_mappings`, calculates the global ayah number from Quran metadata,
and returns a `URI`. Missing resources or mappings currently return
`Optional.empty()` until dedicated application exceptions are introduced.

## Persistence

### Tables Represented by JPA Entities

| Table | Current fields |
| --- | --- |
| `surahs` | `id`, unique `rank`, `name`, `ayahCount` |
| `ayahs` | `id`, `surahId`, `content`, `rankInSurah`, `pageNumber` |
| `reciters` | `id`, `name`, `pseudo` |
| `cdn_reciter_mappings` | `id`, `providerCode`, `internalReciterId`, `externalReciterId` |

### Available Repositories

| Domain | Implemented read operations |
| --- | --- |
| Surahs | `findById`, `findByRank`, `findAll` |
| Ayahs | `findById`, `findBySurahId` |
| Reciters | `findById`, `findAll` |

The adapters expose read operations only. Write operations, SQL migrations,
and the PostgreSQL connection configuration are not present in the project
yet.

## Progress Status

Legend: `Complete`, `Partial`, `To do`, `Blocking`.

| Area | Status | Details |
| --- | --- | --- |
| Spring Boot bootstrap | Complete | `BackendApplication` entry point is present. |
| Domain models | Complete | `Surah`, `Ayah`, and `Reciter` are defined. |
| Value objects | Complete | Basic validation is implemented for IDs, ranks, content, and page numbers. |
| Quran metadata | Complete | The 114 ayah counts are loaded from `quran-metadata.json`. |
| Quran business rules | Complete | Ayah rank validation within a surah is implemented with unit tests. |
| Ayah factory | Complete | Creates an `Ayah` with a UUID after validation. |
| JPA entities and mappers | Complete | Entities and bidirectional conversions exist for surahs, ayahs, and reciters. The CDN mapping entity is infrastructure-only. |
| JPA adapters | Partial | Reads are implemented; writes and integration tests are absent. |
| PostgreSQL | Partial | Maven driver is present; datasource, migrations, and local environment are absent. |
| Audio URL use case | Partial | Orchestration is implemented; dedicated application exceptions are deferred. |
| Audio URL provider | Partial | Islamic Network resolver and CDN mapping repository are implemented; database migration is absent. |
| REST API | To do | No controller, DTO, or HTTP error handler exists. |
| Frontend/backend integration | To do | No backend endpoint is available. |

## Tests

### Existing Coverage

| Test | Coverage |
| --- | --- |
| `BackendApplicationTests` | Spring context loading. |
| `JsonQuranMetadataProviderTest` | Ayah count loading for surahs 1 and 2. |
| `QuranRulesTest` | Acceptance and rejection of an ayah rank. |
| `AyahFactoryTest` | Ayah creation and rejection according to the business rule. |
| `SurahTest` | Ayah creation and rejection through the `Surah` entity. |
| `FetchAyahAudioUrlUseCaseImplTest` | Audio URL orchestration and absent reciter handling. |
| `IslamicNetworkAyahAudioUrlResolverTest` | Global ayah number URL construction and absent CDN mapping handling. |

### Local Verification

The following command was attempted on June 1, 2026:

```powershell
cd backend
.\mvnw.cmd test
```

It cannot start in the current environment: `JAVA_HOME` is not configured
correctly and the `java` command is not available in `PATH`. The source and
tests could not be compiled in this environment.

## Points of Attention

1. Missing reciters, ayahs, surahs, and CDN mappings currently return
   `Optional.empty()`. Introduce explicit application exceptions before the
   REST API is exposed.
2. No REST controller exposes the backend.
3. The PostgreSQL dependency exists, but no datasource or SQL migration is
   configured.
4. `cdn_reciter_mappings.internal_reciter_id` is represented as a UUID field.
   Add its foreign key to `reciters.id` in the future SQL migration.
5. Ayah creation is validated in two places: `Surah.createAyah` and
   `AyahFactory` with `QuranRules`. One strategy should become the reference
   implementation to prevent business rules from diverging.
6. `PageNumber` accepts `0`. The expected business range should be confirmed.
7. Entities store links as plain UUID values. For example,
   `AyahEntity.surahId` is not a JPA relationship, and no foreign key
   constraint is defined in the code.
8. The `infrastructure.Adapter` package should be renamed to lowercase
   (`infrastructure.adapter`) to follow Java conventions.

## Next Steps

1. Install and configure Java 21, then run the Maven suite.
2. Introduce dedicated application exceptions for missing resources and
   unavailable audio mappings.
3. Configure PostgreSQL with environment variables and add versioned SQL
   migrations.
4. Add integration tests for the JPA adapters.
5. Create REST controllers, DTOs, and HTTP error handling.
6. Connect the frontend to the stabilized endpoints.

## Local Execution

### Prerequisites

- Java 21;
- PostgreSQL;
- configured `JAVA_HOME`;
- PostgreSQL connection variables to define after adding the datasource.

### Maven Commands

On Windows:

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

These commands are not expected to succeed until the items marked as


## Database Seeding

Seeding populates the database with Quran data (surahs, ayahs) and reciters
(including CDN audio mappings) from external APIs.

### Prerequisites

- PostgreSQL database `hifd_quran` created
- Flyway migrations applied (app starts successfully)

### IntelliJ Run Configuration

Create a Spring Boot run configuration for each seed command:

**Common settings:**
- Main class: `com.quranhifd.backend.BackendApplication`
- Working directory: `$MODULE_WORKING_DIR# HIFD Quran

Quran learning and memorization application.

> This document describes the observed state of the Java backend as of June 1,
> 2026. The backend provides the foundations of the Quran domain, but it does
> not expose an API that can be used by the frontend yet.

## Diagrams

- [Class Diagram](doc/class_diagram.jpg)
- [C4 Diagram](https://s.icepanel.io/qpFx47rRcoA3OP/WpaO)
- [Use Case Diagram](https://miro.com/welcomeonboard/MlJ1TzNienhNZzVXSnhqSExlTXQxeXZVa2dLOVphZ1FxSHkwbHl0S0VpSHJ2TENYOVdJdXJXSGl2UFhhYnZiRXhUbjlxQ0Y1a1IyQUdQNzRYWDc4VzhlNHNpZHlRbDRsUkgwV3ExcmRtRjl5TE5DZ3ZXeG50aVNpZkVIRTJoMDVzVXVvMm53MW9OWFg5bkJoVXZxdFhRPT0hdjE=?share_link_id=855895508558)

## Table of Contents

- [Diagrams](#diagrams)
- [Backend Scope](#backend-scope)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Domain Model](#domain-model)
- [Business Flows](#business-flows)
- [Persistence](#persistence)
- [Progress Status](#progress-status)
- [Tests](#tests)
- [Points of Attention](#points-of-attention)
- [Next Steps](#next-steps)
- [Local Execution](#local-execution)

## Backend Scope

The backend is located in [`backend/`](backend/). It is organized around the
`quran` module, which currently handles:

- surahs (`Surah`);
- ayahs (`Ayah`);
- reciters (`Reciter`);
- validation rules for an ayah within a surah;
- Quran metadata loading for the 114 surahs from a JSON file;
- the foundations of PostgreSQL persistence through Spring Data JPA;
- an Islamic Network adapter for resolving an ayah audio URL.

## Technology Stack

| Component | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Target HTTP API | Spring Web MVC |
| Persistence | Spring Data JPA |
| Target database | PostgreSQL |
| JSON | Jackson |
| Build | Maven Wrapper |
| Tests | JUnit 5, Spring Boot Test, and Mockito |

## Architecture

The code follows a hexagonal architecture that is still under construction:

- the **domain** contains models, value objects, business rules, and repository
  contracts;
- the **application** layer contains input and output ports and use cases;
- the **infrastructure** layer implements JSON metadata access and database
  reads with JPA;
- the HTTP adapter does not exist yet.

### Layer Overview

```mermaid
flowchart TB
    HTTP["REST controller (to create)"]

    subgraph APP["Application layer"]
        IN["Input port: FetchAyahAudioUrlUseCase"]
        UC["FetchAyahAudioUrlUseCaseImpl"]
        OUT["Output port: AyahAudioUrlResolver"]
    end

    subgraph DOMAIN["Domain layer"]
        MODELS["Models and value objects: Surah, Ayah, Reciter"]
        RULES["QuranRules and AyahFactory"]
        REPOS["Repository contracts: Surah, Ayah, Reciter"]
        META["QuranMetadataProvider"]
    end

    subgraph INFRA["Infrastructure layer"]
        JPA["JPA read adapters"]
        SPRING["Spring Data JPA repositories"]
        JSON["JsonQuranMetadataProvider"]
        AUDIO["Islamic Network audio URL adapter"]
    end

    DB[(PostgreSQL to configure)]
    FILE[(quran-metadata.json)]

    HTTP -.-> IN
    IN --> UC
    UC --> REPOS
    UC --> OUT
    REPOS --> JPA --> SPRING --> DB
    RULES --> META --> JSON --> FILE
    OUT --> AUDIO
    RULES --> MODELS
```

### Main Directory Structure

```text
backend/src/main/java/com/quranhifd/backend/
|-- BackendApplication.java
`-- quran/
    |-- application/
    |   |-- port/in/          # Use cases exposed to the future HTTP adapter
    |   |-- port/out/         # Contracts for external services
    |   `-- usecase/          # Application orchestration
    |-- domain/
    |   |-- factory/          # Controlled ayah creation
    |   |-- model/            # Surah, Ayah, and Reciter
    |   |-- provider/         # Quran metadata contract
    |   |-- repository/       # Data read contracts
    |   |-- service/          # Business rules
    |   `-- values/           # Validated value objects
    `-- infrastructure/
        |-- Adapter/          # JPA implementations of repository contracts
        |-- audio/            # CDN mapping lookup and Islamic Network resolver
        |-- persistence/
        |   |-- entity/       # JPA entities
        |   |-- mapper/       # Domain <-> JPA conversions
        |   `-- repository/   # Spring Data JPA interfaces
        `-- provider/         # quran-metadata.json loading
```

## Domain Model

### Business Objects

| Object | Responsibility |
| --- | --- |
| `Surah` | Represents a surah and can create an ayah if its rank does not exceed the allowed number of ayahs. |
| `Ayah` | Represents an ayah, its content, its surah, its rank, and its page. |
| `Reciter` | Represents a reciter with a name and a pseudonym. |

### Value Objects

| Value object | Current validation |
| --- | --- |
| `SurahRank` | Rank between `1` and `114`. |
| `SurahAyahCount` | Strictly positive number. |
| `AyahRankInSurah` | Rank greater than or equal to `1`. |
| `PageNumber` | Number between `0` and `604`. |
| `AyahContent` | Non-null and non-empty content. |
| `SurahId`, `AyahId`, `ReciterId` | Non-null UUID. |

## Business Flows

### Ayah Validation and Creation

This flow is implemented. `QuranRules` reads the metadata loaded from
[`quran-metadata.json`](backend/src/main/resources/quran-metadata.json) to
verify that an ayah rank exists within the requested surah.

```mermaid
sequenceDiagram
    participant Caller
    participant Factory as AyahFactory
    participant Rules as QuranRules
    participant Provider as QuranMetadataProvider
    participant JSON as JsonQuranMetadataProvider
    participant File as quran-metadata.json

    Caller->>Factory: create(surahId, surahRank, content, ayahRank, page)
    Factory->>Rules: validateAyahBelongsToSurah(surahRank, ayahRank)
    Rules->>Provider: getMaxAyahForSurah(surahRank)
    Provider->>JSON: injected implementation
    JSON->>File: metadata loaded at startup
    JSON-->>Rules: maximum number of ayahs
    alt valid rank
        Rules-->>Factory: validation successful
        Factory-->>Caller: new Ayah with generated UUID
    else invalid rank
        Rules-->>Caller: IllegalArgumentException
    end
```

`Surah.createAyah(...)` also provides controlled creation by comparing the
ayah rank with `SurahAyahCount`.

### Reading from PostgreSQL

This flow is implemented at the infrastructure level, but no completed
controller or use case exposes it yet.

```mermaid
sequenceDiagram
    participant Caller as Future use case
    participant Port as Domain repository contract
    participant Adapter as JPA adapter
    participant Jpa as Spring Data repository
    participant DB as PostgreSQL
    participant Mapper

    Caller->>Port: findById(...) / findAll(...) / findBySurahId(...)
    Port->>Adapter: injected implementation
    Adapter->>Jpa: JPA query
    Jpa->>DB: SELECT
    DB-->>Jpa: entity or entities
    Jpa-->>Adapter: JPA entity or entities
    Adapter->>Mapper: toDomain(...)
    Mapper-->>Caller: domain model or models
```

### Retrieving an Audio URL

This flow is implemented at the application and infrastructure levels. It is
not exposed through HTTP yet:

```mermaid
flowchart LR
    A["REST controller (to create)"]
    B["FetchAyahAudioUrlUseCase"]
    C["FetchAyahAudioUrlUseCaseImpl"]
    D["ReciterRepository / AyahRepository / SurahRepository"]
    E["AyahAudioUrlResolver"]
    F["Islamic Network resolver"]
    M["CDN reciter mapping lookup"]
    G["Audio URL"]

    A -.-> B
    B --> C
    C --> D
    C --> E --> F --> M
    F --> G
```

The input contract accepts `ReciterId` and `AyahId`. The use case verifies the
reciter, loads the ayah, loads its surah, then delegates `ReciterId`,
`SurahRank`, and `AyahRankInSurah` to `AyahAudioUrlResolver`.

The Islamic Network implementation reads the external reciter identifier from
`cdn_reciter_mappings`, calculates the global ayah number from Quran metadata,
and returns a `URI`. Missing resources or mappings currently return
`Optional.empty()` until dedicated application exceptions are introduced.

## Persistence

### Tables Represented by JPA Entities

| Table | Current fields |
| --- | --- |
| `surahs` | `id`, unique `rank`, `name`, `ayahCount` |
| `ayahs` | `id`, `surahId`, `content`, `rankInSurah`, `pageNumber` |
| `reciters` | `id`, `name`, `pseudo` |
| `cdn_reciter_mappings` | `id`, `providerCode`, `internalReciterId`, `externalReciterId` |

### Available Repositories

| Domain | Implemented read operations |
| --- | --- |
| Surahs | `findById`, `findByRank`, `findAll` |
| Ayahs | `findById`, `findBySurahId` |
| Reciters | `findById`, `findAll` |

The adapters expose read operations only. Write operations, SQL migrations,
and the PostgreSQL connection configuration are not present in the project
yet.

## Progress Status

Legend: `Complete`, `Partial`, `To do`, `Blocking`.

| Area | Status | Details |
| --- | --- | --- |
| Spring Boot bootstrap | Complete | `BackendApplication` entry point is present. |
| Domain models | Complete | `Surah`, `Ayah`, and `Reciter` are defined. |
| Value objects | Complete | Basic validation is implemented for IDs, ranks, content, and page numbers. |
| Quran metadata | Complete | The 114 ayah counts are loaded from `quran-metadata.json`. |
| Quran business rules | Complete | Ayah rank validation within a surah is implemented with unit tests. |
| Ayah factory | Complete | Creates an `Ayah` with a UUID after validation. |
| JPA entities and mappers | Complete | Entities and bidirectional conversions exist for surahs, ayahs, and reciters. The CDN mapping entity is infrastructure-only. |
| JPA adapters | Partial | Reads are implemented; writes and integration tests are absent. |
| PostgreSQL | Partial | Maven driver is present; datasource, migrations, and local environment are absent. |
| Audio URL use case | Partial | Orchestration is implemented; dedicated application exceptions are deferred. |
| Audio URL provider | Partial | Islamic Network resolver and CDN mapping repository are implemented; database migration is absent. |
| REST API | To do | No controller, DTO, or HTTP error handler exists. |
| Frontend/backend integration | To do | No backend endpoint is available. |

## Tests

### Existing Coverage

| Test | Coverage |
| --- | --- |
| `BackendApplicationTests` | Spring context loading. |
| `JsonQuranMetadataProviderTest` | Ayah count loading for surahs 1 and 2. |
| `QuranRulesTest` | Acceptance and rejection of an ayah rank. |
| `AyahFactoryTest` | Ayah creation and rejection according to the business rule. |
| `SurahTest` | Ayah creation and rejection through the `Surah` entity. |
| `FetchAyahAudioUrlUseCaseImplTest` | Audio URL orchestration and absent reciter handling. |
| `IslamicNetworkAyahAudioUrlResolverTest` | Global ayah number URL construction and absent CDN mapping handling. |

### Local Verification

The following command was attempted on June 1, 2026:

```powershell
cd backend
.\mvnw.cmd test
```

It cannot start in the current environment: `JAVA_HOME` is not configured
correctly and the `java` command is not available in `PATH`. The source and
tests could not be compiled in this environment.

## Points of Attention

1. Missing reciters, ayahs, surahs, and CDN mappings currently return
   `Optional.empty()`. Introduce explicit application exceptions before the
   REST API is exposed.
2. No REST controller exposes the backend.
3. The PostgreSQL dependency exists, but no datasource or SQL migration is
   configured.
4. `cdn_reciter_mappings.internal_reciter_id` is represented as a UUID field.
   Add its foreign key to `reciters.id` in the future SQL migration.
5. Ayah creation is validated in two places: `Surah.createAyah` and
   `AyahFactory` with `QuranRules`. One strategy should become the reference
   implementation to prevent business rules from diverging.
6. `PageNumber` accepts `0`. The expected business range should be confirmed.
7. Entities store links as plain UUID values. For example,
   `AyahEntity.surahId` is not a JPA relationship, and no foreign key
   constraint is defined in the code.
8. The `infrastructure.Adapter` package should be renamed to lowercase
   (`infrastructure.adapter`) to follow Java conventions.

## Next Steps

1. Install and configure Java 21, then run the Maven suite.
2. Introduce dedicated application exceptions for missing resources and
   unavailable audio mappings.
3. Configure PostgreSQL with environment variables and add versioned SQL
   migrations.
4. Add integration tests for the JPA adapters.
5. Create REST controllers, DTOs, and HTTP error handling.
6. Connect the frontend to the stabilized endpoints.

## Local Execution

### Prerequisites

- Java 21;
- PostgreSQL;
- configured `JAVA_HOME`;
- PostgreSQL connection variables to define after adding the datasource.

### Maven Commands

On Windows:

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```


- Active profiles: `seed`

**Seed Quran (surahs + ayahs):**
- Program arguments: `--app.command=seed-quran`

**Seed Reciters (reciters + CDN mappings):**
- Program arguments: `--app.command=seed-reciters`

Run `seed-quran` first, then `seed-reciters`. Each run starts the app,
executes the seed, then exits. The `seed` profile disables the web server.

### Environment Variables (alternative)

Instead of program arguments, set in the run configuration's environment variables:

```
SPRING_PROFILES_ACTIVE=seed;APP_COMMAND=seed-quran
```

Swap `seed-quran` for `seed-reciters` on the second run.
`Blocking` and the PostgreSQL configuration are addressed.

### Running with Docker

The repo ships a `docker-compose.yml` (root) and `backend/Dockerfile`. The
stack runs PostgreSQL, Keycloak, and the backend. Seeding is gated behind a
Compose **profile** so it only runs when you ask for it.

First, copy the example env file and adjust if needed:

```bash
cp .env.example .env
```

Start PostgreSQL + Keycloak + the backend (no seeding):

```bash
docker compose up --build
```

This builds the backend image, starts `db` and `keycloak`, waits for both to be
healthy, runs Flyway migrations, and boots the API on `http://localhost:8080`.
Keycloak imports the `elearning` realm automatically on first start. The
frontend (Vite dev server) comes up on `http://localhost:5173`.

Seed the database once (runs Quran first, then reciters, then exits):

```bash
docker compose --profile seed up seed-quran seed-reciters
```

#### Frontend

Two frontend images are provided:

- **Dev (default).** `frontend/Dockerfile.dev` runs the Vite dev server with hot
  reload, source bind-mounted. It starts automatically on `docker compose up` at
  `http://localhost:5173`. Edits on the host reload live in the container.
- **Prod.** `frontend/Dockerfile` builds the static bundle and serves it with
  nginx (SPA fallback via `frontend/nginx.conf`). It's gated behind a profile —
  run it instead of the dev server with:

  ```bash
  docker compose --profile prod up frontend-prod
  ```

  Both bind host port `5173`, so run only one at a time. Keeping `5173` means the
  existing Keycloak redirect URIs and backend CORS origin work unchanged.

#### Keycloak

- Admin console: `http://localhost:8180` (default `admin` / `admin`, from
  `KEYCLOAK_ADMIN` / `KEYCLOAK_ADMIN_PASSWORD`).
- The `elearning` realm is auto-imported from `docker/keycloak/realm-export.json`
  with:
  - realm roles `STUDENT`, `TEACHER`, `ADMIN`;
  - a public SPA client `elearning-frontend` (auth-code + PKCE, redirect/origins
    for the Vite dev server at `http://localhost:5173`);
  - a seed user `student` / `student123` with the `STUDENT` role.
- Login uses the browser auth-code flow (Direct Access Grants are disabled). To
  exercise the API by hand you need a browser-issued token; with it,
  `GET /api/me` and `GET /api/student` return 200, `/api/admin` returns 403, and
  no token returns 401.

#### Docker assets and persistence

- All Docker config lives under `docker/`: `docker/keycloak/realm-export.json`
  (realm import) and `docker/postgres/init/create-keycloak-db.sql` (creates the
  `keycloak` database on first init).
- Keycloak persists to a dedicated `keycloak` database inside the **same**
  Postgres instance as the app's `hifd` database — isolated schemas, one
  Postgres container, one named volume (`pgdata`). Changes made in the Keycloak
  admin console (new users, role assignments) survive restarts.
- The `create-keycloak-db.sql` init script runs **only on a fresh data volume**.
  If you already started the stack before this database existed, recreate it
  with `docker compose down -v` (wipes all data) or create the `keycloak`
  database manually once.

Notes:
- The issuer is standardized on `http://localhost:8180/realms/elearning` so the
  token `iss` claim matches both the browser login and the backend validator.
- Seeding fetches data from `api.alquran.cloud`, so it needs internet access.
- Seeding is safe to re-run — rows use stable UUIDs, so re-seeding updates
  existing rows instead of duplicating them.

## Code Review Issues and Use Case Risks

This section records the issues found during the latest backend code review. Each item explains the technical problem, why it matters, and the concrete use case risk if the issue reaches production.

### 1. `Plan.recomputePosition()` can set `currentPosition` to `null`

**Location:** `backend/src/main/java/com/quranhifd/backend/memorization/domain/model/Plan.java`

**Problem:**  
`Plan` enforces a non-null `currentPosition` when it is constructed or reconstituted, but `recomputePosition()` assigns the result of `PositionComputer.compute(...)` directly to `this.currentPosition`. `PositionComputer.compute(...)` returns `null` when there is no remaining ayah without a progress state.

That means the aggregate starts with a non-null invariant, but later mutations can silently break that invariant.

**Detailed explanation:**  
When a learner reaches the end of the memorization plan, all ayahs can become either `MEMORIZED` or `SKIPPED`. At that point there is no next ayah to memorize, so `PositionComputer.compute(...)` returns `null`. The current implementation stores that `null` value in the `Plan` aggregate without explicitly modeling the plan as completed.

This creates an invalid intermediate state: the domain object no longer has a valid current position, but other parts of the application still assume that `getCurrentPosition()` always returns an `AyahRef`.

**Use case risk:**  
A student who completes the full Quran, or completes all currently available ayahs in the plan, can trigger a `NullPointerException` in later operations. For example:

1. The learner completes the final session.
2. `Plan.completeSession(...)` calls `recomputePosition(...)`.
3. `currentPosition` becomes `null`.
4. Saving the plan or viewing progress dereferences `currentPosition`.
5. The application crashes instead of showing a completed plan state.

**Recommended fix:**  
Model the completed-plan state explicitly. Possible options:

- allow `currentPosition` to be optional and update all readers to handle completion;
- add a `PlanStatus` such as `IN_PROGRESS` / `COMPLETED`;
- keep `currentPosition` non-null but store a separate completion flag when no next ayah exists.

The key is to avoid silently assigning `null` to a field that the rest of the code treats as mandatory.

---

### 2. `PlanMapper.toEntity()` overwrites `createdAt` on every save

**Location:** `backend/src/main/java/com/quranhifd/backend/memorization/infrastructure/out/persistence/mapper/PlanMapper.java`

**Problem:**  
`PlanMapper.toEntity(...)` sets `createdAt` with `LocalDateTime.now()` every time a `Plan` is converted to a persistence entity.

**Detailed explanation:**  
`createdAt` should represent the moment the plan was originally created. However, the mapper is used for both initial creation and later updates. Because the mapper always calls `LocalDateTime.now()`, every update changes the creation timestamp.

For example, saving a surah, unsaving a surah, or completing a session all call `planRepository.save(plan)`. Each call passes through `PlanMapper.toEntity(...)`, so each mutation rewrites the `created_at` column with the current time.

**Use case risk:**  
Reporting, analytics, audit logs, and UI features that depend on the original plan creation date become inaccurate.

Concrete example:

1. A student creates a memorization plan on Monday.
2. The student completes a session on Friday.
3. The plan is saved after the session.
4. The database now says the plan was created on Friday.
5. Any feature showing "plan age", "started learning on", or weekly progress uses incorrect data.

**Recommended fix:**  
Move `createdAt` into the `Plan` domain model or preserve the existing database value during updates. A clean approach is:

- pass `createdAt` into `Plan.create(...)` from the application layer;
- pass persisted `createdAt` into `Plan.reconstitute(...)`;
- map `plan.getCreatedAt()` in `PlanMapper.toEntity(...)`;
- never generate timestamps inside a mapper for an existing aggregate.

---

### 3. `GetPlanProgressUseCaseImpl` crashes when the plan is fully completed

**Location:** `backend/src/main/java/com/quranhifd/backend/memorization/application/usecase/query/GetPlanProgressUseCaseImpl.java`

**Problem:**  
The progress query calls `plan.getCurrentPosition().surahRank()` and `plan.getCurrentPosition().ayahRankInSurah()` without checking whether `currentPosition` is `null`.

**Detailed explanation:**  
This issue is a direct consequence of the completed-plan state not being modeled explicitly. Once all ayahs are memorized or skipped, `currentPosition` can become `null`. The progress use case still assumes that there is always a next ayah.

The progress result currently requires:

- `currentSurahRank`;
- `currentAyahRank`;
- `remainingAyahs`;
- `completionPct`.

For a completed plan, `remainingAyahs` should be `0` and `completionPct` should be `100%`, but the code crashes before it can return that result.

**Use case risk:**  
The most successful learner journey — finishing the plan — becomes a broken user experience.

Concrete example:

1. A student memorizes the last remaining ayah.
2. The frontend calls the progress endpoint or future progress screen.
3. The backend tries to read the current ayah position.
4. `currentPosition` is `null`.
5. The backend returns a server error instead of a completion summary.

**Recommended fix:**  
Update the progress model to represent completion safely. Options include:

- make current position nullable in `PlanProgressResult`;
- add a `completed` boolean to `PlanProgressResult`;
- return no current ayah when the plan is complete;
- derive progress from a dedicated `PlanStatus`.

This should be fixed together with the `Plan.recomputePosition()` issue.

---

### 4. SQL migration file contains a UTF-8 BOM at the beginning

**Location:** `backend/src/main/resources/db/migration/V1__initial_schema.sql`

**Problem:**  
The working-tree diff showed an invisible UTF-8 BOM character before the first SQL statement. It appears as an invisible character before `CREATE TABLE surahs`.

**Detailed explanation:**  
A UTF-8 BOM is the byte sequence `EF BB BF`. Some editors add it automatically, especially on Windows. Many tools ignore it, but SQL migration tools and database drivers do not always handle it consistently.

Because Flyway sends migration scripts to the database, the BOM can become part of the first SQL token. Instead of seeing `CREATE`, the database may see an invalid hidden prefix followed by `CREATE`.

**Use case risk:**  
The application may fail on startup when Flyway applies migrations.

Concrete example:

1. A developer or CI environment starts the backend with a clean database.
2. Flyway picks up `V1__initial_schema.sql`.
3. PostgreSQL receives the first statement with a hidden BOM before `CREATE`.
4. Migration fails with a syntax error.
5. The backend does not start, blocking local development, CI, or deployment.

**Recommended fix:**  
Save the SQL migration as UTF-8 without BOM. Also configure the editor or `.editorconfig` to avoid BOMs for `.sql` files.

---

### 5. `QuranReferenceAdapter.getAyahsByRefs()` silently drops missing ayahs

**Location:** `backend/src/main/java/com/quranhifd/backend/memorization/infrastructure/reference/QuranReferenceAdapter.java`

**Problem:**  
When an ayah reference cannot be resolved, the adapter returns `null` for that item and then filters it out with `.filter(v -> v != null)`.

**Detailed explanation:**  
The method receives a list of `AyahRef` values and is expected to return the matching ayah views. If one requested ayah is missing from the Quran data, the current implementation silently removes it from the result instead of raising an error or preserving the mismatch.

This can make the returned list shorter than the input list. The caller receives no signal that data is missing.

**Use case risk:**  
A memorization session can display incomplete content without any visible backend error.

Concrete example:

1. A generated block contains three ayah refs: `1:1`, `1:2`, `1:3`.
2. The database is missing `1:2` because seeding was incomplete or corrupted.
3. `getAyahsByRefs(...)` resolves `1:1` and `1:3`, but silently drops `1:2`.
4. The frontend receives only two ayahs for a three-ayah block.
5. The learner studies an incomplete block and the system hides the data integrity problem.

**Recommended fix:**  
Fail fast when a requested ayah is missing. For example:

- throw an application-level exception such as `QuranReferenceMissingException`;
- return a result object that includes unresolved references;
- validate that the output size matches the input size before returning.

For memorization, silent data loss is more dangerous than a clear error.

---

### 6. `QuranRules` uses `@Service` inside the domain layer

**Location:** `backend/src/main/java/com/quranhifd/backend/quran/domain/service/QuranRules.java`

**Problem:**  
`QuranRules` is in the domain layer but is annotated with Spring's `@Service`.

**Detailed explanation:**  
The project architecture requires the domain layer to remain framework-free. Domain services should be plain Java objects. Spring wiring belongs in the infrastructure/config layer.

This rule exists to preserve hexagonal architecture boundaries:

- domain code should not depend on Spring;
- domain rules should be testable without a Spring context;
- infrastructure should depend on application/domain, not the opposite.

The current annotation couples a domain service to the Spring container.

**Use case risk:**  
The domain model becomes harder to test, reuse, and evolve independently.

Concrete example:

1. A future test wants to instantiate Quran domain rules without Spring.
2. The domain service already carries framework annotations.
3. More Spring-specific behavior may gradually enter the domain.
4. The boundary between pure business rules and framework wiring becomes unclear.
5. Future refactors become more expensive because business logic is tied to Spring conventions.

**Recommended fix:**  
Remove `@Service` from `QuranRules` and register it in an infrastructure configuration class:

```java
@Configuration
public class QuranDomainConfiguration {
    @Bean
    public QuranRules quranRules(QuranMetadataProvider metadataProvider) {
        return new QuranRules(metadataProvider);
    }
}
```

This keeps the domain pure while still allowing Spring to inject the service where needed.

---

### Summary of Priority

| Priority | Issue | Reason |
| --- | --- | --- |
| High | `Plan.recomputePosition()` can set `currentPosition` to `null` | Breaks aggregate invariant and causes crashes in multiple flows. |
| High | `GetPlanProgressUseCaseImpl` does not handle completed plans | Blocks the completed-plan user journey. |
| Medium | `PlanMapper.toEntity()` overwrites `createdAt` | Corrupts historical/audit data. |
| Medium | `QuranReferenceAdapter` silently drops missing ayahs | Hides data integrity issues and can show incomplete sessions. |
| Medium | SQL migration contains BOM | Can block startup/migration in some environments. |
| Low / Architecture | `QuranRules` has `@Service` in domain | Violates the project's DDD rule and weakens boundaries. |

## Authentication & Authorization

Authentication is handled by **Keycloak** (an external identity provider). The
backend never stores passwords, never logs users in, and does not own a users
or roles table. It acts only as a **stateless OAuth2 resource server**: it
receives a signed JWT on each request and validates it.

### Who owns what

Keycloak is the single source of truth for **identity and roles**. Users,
credentials, and realm roles (`STUDENT`, `TEACHER`, `ADMIN`, ...) are defined
and assigned inside Keycloak. Each issued JWT carries the user id in the `sub`
claim and the roles in the `realm_access.roles` claim. The backend trusts these
claims after verifying the token signature.

The backend validates tokens **locally**. On startup it fetches Keycloak's
public keys (JWKS) from the issuer; afterwards every request is verified with
those cached keys — there is no per-request call back to Keycloak.

Issuer (local dev): `http://127.0.0.1:8180/realms/elearning` (configured under
`spring.security.oauth2.resourceserver.jwt.issuer-uri` in `application.yaml`).

### Coming from Laravel

| Laravel | Spring Security (this project) |
| --- | --- |
| `auth` middleware | `.anyRequest().authenticated()` in the filter chain |
| `role:admin` middleware | `.requestMatchers("/api/admin").hasRole("ADMIN")` or `@PreAuthorize("hasRole('ADMIN')")` |
| `$request->user()` | `CurrentUserProvider` (identity application port) |
| Route middleware groups | the single `SecurityFilterChain` bean |
| Policies / Gates | `@PreAuthorize(...)` on a controller method (`@EnableMethodSecurity` is on) |
| Sanctum / Passport issuing tokens | **Keycloak** issues tokens; the backend only verifies them |

### Request flow

```mermaid
sequenceDiagram
    participant FE as Frontend (Vite)
    participant KC as Keycloak
    participant API as Spring Boot API

    FE->>KC: login (username / password)
    KC-->>FE: JWT access token (sub + realm_access.roles)
    Note over API: on startup, API caches Keycloak JWKS public keys

    FE->>API: GET /api/... (Authorization: Bearer <JWT>)
    API->>API: verify signature locally + check route role
    API-->>FE: 200 (or 401 if no/invalid token, 403 if wrong role)
```

### Adding a new role (e.g. TEACHER)

1. Create the `TEACHER` realm role in Keycloak and assign it to a user.
2. That user's next JWT automatically includes `"roles": ["TEACHER"]`.
3. Guard the endpoint with `.hasRole("TEACHER")` or
   `@PreAuthorize("hasRole('TEACHER')")`.

No backend code change and no database migration are required to grant a user a
role — Keycloak owns that assignment.

### How the code is organized (DDD)

Auth lives in the `identity` bounded context:

- `identity/infrastructure/config/SecurityConfig` — the filter chain, CORS, and
  the Keycloak `realm_access.roles` → `ROLE_*` mapping. Pure infrastructure.
- `identity/application/port/in/CurrentUserProvider` — inbound port exposing the
  authenticated user. Other contexts depend on this, not on Spring Security.
- `identity/domain/values/AuthenticatedUser` — framework-free value object
  (`id` + `roles`).
- `identity/infrastructure/security/SecurityContextCurrentUserProvider` — the
  only class that touches `SecurityContextHolder`, translating the JWT into
  `AuthenticatedUser`.

This keeps role enforcement at the infrastructure boundary (filter chain +
`@PreAuthorize`), exactly like Laravel middleware, while giving other contexts a
clean way to read the user id. For example, the memorization context can obtain
the current user's id (the Keycloak `sub`) via `CurrentUserProvider` and use it
as its `StudentId`, without ever depending on Keycloak or Spring Security
directly. No `User` aggregate is modelled in the backend because Keycloak is the
aggregator of identity — duplicating it would create a second source of truth.
