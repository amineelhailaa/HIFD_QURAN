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
| Audio URL provider | Partial | Islamic Network resolver and CDN mapping lookup are implemented; database migration is absent. |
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
| `JpaCdnReciterMappingLookupTest` | Infrastructure gateway mapping from an internal reciter ID to an external ID. |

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
`Blocking` and the PostgreSQL configuration are addressed.
