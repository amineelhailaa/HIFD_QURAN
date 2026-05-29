# Architecture Selection: HIFD_QURAN Backend

> Whole-application review of `backend/` against DDD + Hexagonal principles.
> Status snapshot — repo is in early scaffolding; only the `quran` bounded context has real code.

---

## 1. Current Architecture (as observed)

**Stack**
- Spring Boot **4.0.6**, Java **21**, Maven wrapper.
- Dependencies: `spring-boot-starter`, `spring-boot-starter-webmvc`, `spring-boot-starter-json`, `postgresql` (runtime), `spring-boot-starter-test`.
- No JPA, no Spring Data, no Flyway/Liquibase, no Security, no validation starter.
- Jackson **3.x** (`tools.jackson.*` package — Spring Boot 4 default, not the old `com.fasterxml.jackson.*`).
- `application.yaml` only sets the app name.

**Top-level package layout** (`com.quranhifd.backend`)
```
backend/
├── identity/         ← bounded context (empty .gitkeep skeleton)
├── memorization/     ← bounded context (empty .gitkeep skeleton)
└── quran/            ← bounded context (only one with actual code)
    ├── domain/
    │   ├── model/         Ayah, Surah, Reciter
    │   ├── values/        AyahId, AyahContent, SurahId, SurahRank, etc.
    │   ├── factory/       AyahFactory
    │   ├── service/       QuranRules
    │   ├── provider/      QuranMetadataProvider (port)
    │   ├── repository/    AyahRepository, SurahRepository (ports)
    │   ├── event/         (empty)
    │   └── exception/     (empty)
    ├── application/       (entirely empty .gitkeep skeleton)
    └── infrastructure/
        ├── Adapter/       AlQuranApiAyahRepository, AlQuranApiSurahRepository
        ├── provider/      JsonQuranMetadataProvider
        ├── in/web/        (empty)
        └── out/persistence/ (empty)
```

Each context follows the same hexagonal template: `domain / application / infrastructure / shared` with `application/port/in`, `application/port/out`, `infrastructure/in/web`, `infrastructure/in/messaging`, `infrastructure/out/persistence`, `infrastructure/out/messaging`.

**What actually works today**
- `Surah.createAyah(...)` enforces `rank ≤ ayahCount`.
- `QuranRules.validateAyahBelongsToSurah(...)` cross-checks rank against `quran-metadata.json` (114 surahs, ayah counts).
- `AyahFactory.create(...)` runs the rule, generates `UUID`, returns `Ayah`.
- `JsonQuranMetadataProvider` loads the JSON resource at startup.
- 4 tests: `QuranRulesTest`, `AyahFactoryTest`, `SurahTest`, `JsonQuranMetadataProviderTest`.

---

## 2. DDD Scorecard

Overall score: **5.5 / 10** — direction is right, execution is partial. One file does not compile.

| Dimension | Score | Verdict |
|---|---|---|
| Bounded contexts & module boundaries | **8/10** | Three contexts (`quran`, `identity`, `memorization`) cleanly separated by package. Hexagonal layout is consistent across all three. |
| Value Objects | **8/10** | Java records with constructor validation. Excellent default. A few gaps (see §3.2). |
| Entities / Aggregates | **4/10** | Mutable fields (no `final`), no clear aggregate root, broken `Reciter`. |
| Domain Services | **5/10** | `QuranRules` annotated `@Service` from Spring — domain layer is no longer framework-agnostic. |
| Factories | **6/10** | `AyahFactory` exists but bypasses the `Surah` aggregate; both can create an `Ayah` independently. |
| Repositories (ports) | **2/10** | `AyahRepository.java` does not compile. `SurahRepository` is an empty interface. No persistence contract. |
| Application layer (use cases) | **1/10** | Does not exist. No commands, queries, ports/in. |
| Infrastructure adapters | **4/10** | Provider adapter works; repository adapters are empty stubs. Package named `Adapter` with capital A — non-standard. |
| Domain events | **0/10** | `event/` directories empty. Memorization is the natural home for events; nothing emitted. |
| Test discipline | **5/10** | Small but well-targeted unit tests + one `@SpringBootTest`. No ArchUnit, no property-based tests, no API tests. |
| Framework leakage into domain | **3/10** | `@Service` in domain. Otherwise mostly clean. |
| Build / config consistency | **3/10** | PostgreSQL driver pulled in, but no JPA, no datasource config, no migration tool. Either remove the driver or commit to the persistence story. |

---

## 3. Findings (severity ordered)

### 3.1 BLOCKER — `AyahRepository.java` does not compile

```java
// backend/.../quran/domain/repository/AyahRepository.java
public interface AyahRepository {
    String getAyahUrl     // ← no parens, no semicolon, not a valid declaration
}
```
This file fails to parse. Any `mvn compile` will fail. **First thing to fix.**

**Suggested fix** — define the actual port surface up front, even if minimal:
```java
public interface AyahRepository {
    Optional<Ayah> findById(AyahId id);
    List<Ayah> findBySurah(SurahId surahId);
    void save(Ayah ayah);
}
```
…or, if the intent was the audio URL resolver from `doc/ayah-audio-url-resolver.md`, that does not belong in `AyahRepository` at all — it is a separate `AyahAudioUrlResolver` port. Delete this stray declaration and create the resolver port in `domain/service/`.

---

### 3.2 HIGH — `@Service` annotation in the domain layer

```java
// quran/domain/service/QuranRules.java
@Service
public class QuranRules { ... }
```
The domain layer is now coupled to Spring. This is the textbook DDD violation: the domain is supposed to be POJO and framework-agnostic so it can be unit-tested and reasoned about without context loading.

**Two clean alternatives**

**Option A — drop the annotation, register from infrastructure config (preferred):**
```java
// quran/domain/service/QuranRules.java
public class QuranRules {
    private final QuranMetadataProvider provider;
    public QuranRules(QuranMetadataProvider provider) { this.provider = provider; }
    // ...
}

// quran/infrastructure/config/QuranDomainConfig.java
@Configuration
public class QuranDomainConfig {
    @Bean QuranRules quranRules(QuranMetadataProvider p) { return new QuranRules(p); }
    @Bean AyahFactory ayahFactory(QuranRules r) { return new AyahFactory(r); }
}
```
Same wiring, zero framework bleed into the domain.

**Option B — make `QuranRules` a stateless utility** with `static` methods and pass the provider in. Less idiomatic for DDD but viable for very simple invariants.

Note: `AyahFactory` is currently **not** a Spring bean, while `QuranRules` is. So `AyahFactory` cannot be `@Autowired` anywhere today — the inconsistency hides a bug waiting to surface.

---

### 3.3 HIGH — Broken / incomplete `Reciter` entity

```java
public class Reciter {
    private ReciterId reciterId;
    private String reciterName;
    private String reciterPseudo;
    // no constructor, no getters, no behavior
}
```
- No constructor → cannot be instantiated.
- `reciterName`, `reciterPseudo` are raw `String` — should be value objects (`ReciterName`, `ReciterPseudo`) consistent with the rest of the model.
- No invariants declared.

**Suggested:**
```java
public final class Reciter {
    private final ReciterId id;
    private final ReciterName name;
    private final ReciterPseudo pseudo;
    public Reciter(ReciterId id, ReciterName name, ReciterPseudo pseudo) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.pseudo = Objects.requireNonNull(pseudo);
    }
    public ReciterId id() { return id; }
    public ReciterName name() { return name; }
    public ReciterPseudo pseudo() { return pseudo; }
}
```

---

### 3.4 MEDIUM — Aggregate boundary is unclear

`Surah` has a `createAyah(...)` factory method — that strongly implies **`Surah` is the aggregate root** of the `(Surah, Ayah)` cluster. But `AyahFactory` also creates `Ayah` directly, *without* loading the parent `Surah`. That bypasses the aggregate.

**Two coherent stories:**

**Story 1 — Surah is the aggregate root** (recommended):
- `Ayah` is created only via `Surah.createAyah(...)`.
- `AyahRepository` goes away; persistence happens through `SurahRepository.save(surah)`.
- Domain rule "ayah rank ≤ surah ayah count" lives on the aggregate root, no external metadata needed.

**Story 2 — Ayah and Surah are separate aggregates** (current implicit choice):
- Cross-aggregate invariants are coordinated by a domain service (`QuranRules`) using a metadata provider — exactly what is happening now.
- Then `Surah.createAyah` should not exist; the factory is the canonical path.

Pick one. Right now the codebase silently does both, which is the worst of both worlds: the rule is duplicated (`Surah.createAyah` checks `surahAyahCount`, `QuranRules.validateAyahBelongsToSurah` checks the metadata provider), and the two checks could disagree.

---

### 3.5 MEDIUM — Entities should be immutable

`Ayah` and `Surah` have private non-`final` fields, no setters, no replace methods. They are *de facto* immutable but not *declared* immutable. Mark fields `final` so the compiler enforces it. If state must change later (e.g. a `markMemorized()` method on a future entity), the model can switch to "create new instance" or expose explicit mutator methods that go through invariant checks.

---

### 3.6 MEDIUM — `PageNumber(0)` is allowed, but Quran pages start at 1

```java
public record PageNumber(int value) {
    public PageNumber{
        if (value < 0)  ...   // allows 0
        if (value > 604) ...
    }
}
```
Standard Mushaf pagination is **1..604**. `0` looks like an off-by-one. Either tighten to `[1, 604]` or document why `0` is valid (e.g. cover page).

---

### 3.7 MEDIUM — `Surah.SurahName` is a raw `String`

Field naming also breaks Java convention (capital `S`). Replace with a `SurahName` value object enforcing non-empty/length. Consistent with how the rest of the model uses VOs.

---

### 3.8 MEDIUM — Persistence story is unresolved

`pom.xml` includes `org.postgresql:postgresql` but:
- no `spring-boot-starter-data-jpa`
- no datasource configured in `application.yaml`
- no JPA entities under `infrastructure/out/persistence/jpa/` (just `.gitkeep`)
- no migration tool (Flyway/Liquibase)
- `infrastructure/Adapter/AlQuranApi*Repository` are empty classes named after a remote API, not the database

If the source of truth is **alquran.cloud / everyayah.com (remote)** the PostgreSQL dependency is dead weight — drop it.
If the source of truth is **PostgreSQL**, add the JPA starter and Flyway, and create JPA entities + mapper + adapter under `infrastructure/out/persistence/`.

Don't leave both signals in.

---

### 3.9 LOW — Package `infrastructure.Adapter` (capital A)

Java package convention is lowercase. The `quran` module also uses `provider`, `config`, etc. all lowercase. Rename to `infrastructure.adapter` to match. The other modules' templates already do.

---

### 3.10 LOW — `AyahFactory` arity & duplicate creation paths

```java
ayahFactory.create(surahId, surahRank, content, ayahRankInSurah, pageNumber)
```
Five parameters where two of them (`surahId`, `surahRank`) are correlated via the `Surah` aggregate. A caller could pass `surahId` of surah 2 and `surahRank` of surah 3 — the factory cannot detect the lie.

If you keep the factory, take a `Surah` directly:
```java
public Ayah create(Surah surah, AyahContent content, AyahRankInSurah rank, PageNumber page) { ... }
```
Or fold it into `Surah.createAyah(...)` and delete the factory.

---

### 3.11 LOW — Missing infrastructure pieces (expected, but call them out)

- No global `@RestControllerAdvice` exception handler.
- No `@ConfigurationProperties` for external API base URLs.
- No HTTP client configured (the planned `AlQuranApi*` adapters will need `RestClient` / `WebClient`).
- No CORS config (frontend is React + Vite — will be needed).
- No request/response DTOs, no controllers, no use cases.
- No ArchUnit test enforcing "domain depends on no Spring / no infrastructure".

ArchUnit is especially valuable here — given Spring annotations already leaked into `QuranRules`, an ArchUnit guard rule would have caught it.

---

### 3.12 LOW — `JsonQuranMetadataProvider` swallows IO errors

```java
} catch (IOException e) { throw new RuntimeException(e); }
```
Wrap in a domain-meaningful exception (`QuranMetadataLoadException`) so callers can react and logs are clearer. Using bare `RuntimeException` in a constructor will cause a `BeanCreationException` cascade with a cryptic root cause.

---

### 3.13 LOW — Two empty bounded contexts

`identity/` and `memorization/` are pure scaffolding. Given the project name **HIFD_QURAN** ("hifd" = memorization), `memorization` is the *core domain* and is empty. Whatever business value the app delivers (tracking memorization progress, scheduling revisions, awarding milestones) lives there. Until something is implemented, the architecture conversation is academic.

---

## 4. Recommended Architectural Direction

The hexagonal + DDD direction is correct. Concrete priorities, in order:

1. **Fix the compilation error** (`AyahRepository.java`).
2. **Remove `@Service` from `QuranRules`**; wire all domain beans from a `QuranDomainConfig` `@Configuration` class.
3. **Pick the aggregate story** (recommend: `Surah` is the aggregate root; remove `AyahFactory` or restrict it to internal aggregate use). Then the cross-context metadata provider is only needed for *validating user input* before reaching the aggregate, not for invariants the aggregate already owns.
4. **Decide the persistence boundary**: remote API only, PostgreSQL only, or both with PostgreSQL as a cache. Then either drop the postgres dep or add JPA + Flyway.
5. **Build the `memorization` context first** — that is the actual product. `quran` is a reference/lookup context.
6. **Add ArchUnit** to enforce: domain has no `org.springframework`, `jakarta.persistence`, or `tools.jackson` imports.
7. **Implement the application layer** for one slice end-to-end (e.g. `GetSurahById`) before adding more bounded contexts. A vertical slice teaches more than horizontal scaffolding.

---

## 5. Alternative Architectures Considered

### Alt A — Modulith with shared kernel (status quo, refined)
- Three Maven modules under one Spring Boot app, each with its own `domain/application/infrastructure`.
- A small `shared-kernel` module for cross-context VOs (`AyahId`, `SurahId`).
- Communication between contexts via published `domain events` (Spring Modulith or in-process publisher).
- **Strength**: low operational overhead, fast iteration, refactoring across contexts is cheap.
- **Weakness**: contexts can leak into each other if discipline slips — ArchUnit becomes essential.
- **Verdict**: best fit for the current scope.

### Alt B — Modulith with `spring-modulith` enforcement
- Same as Alt A but use the official `spring-modulith` starter to enforce module boundaries at runtime and document them automatically.
- **Strength**: machine-checked module boundaries, generated documentation.
- **Weakness**: another framework dependency; mild ramp-up.
- **Verdict**: worth adopting once a second context (`memorization`) starts depending on `quran`.

### Alt C — Microservices (`quran-svc` + `memorization-svc` + `identity-svc`)
- Each context becomes its own deployable.
- **Strength**: hard isolation, independent deployment, polyglot persistence possible.
- **Weakness**: massive operational tax for a project that has zero production users today; distributed transactions across "memorize an ayah" + "read ayah content" become real problems.
- **Verdict**: premature. Do not pursue.

### Alt D — Anemic CRUD Spring app (anti-pattern)
- Everything as `@Entity` + `JpaRepository` + `@Service` + `@RestController`. No value objects, no aggregates.
- **Strength**: very fast to start.
- **Weakness**: invariants spread thin across services, no model. The current code already invests in VOs and would be a step backwards.
- **Verdict**: rejected — the project has already chosen DDD.

---

## 6. Selected Architecture

**Modulith with shared kernel + DDD per context (Alt A)**, with `spring-modulith` adopted when a second bounded context starts referencing another (Alt B as a forward step).

**Why**: matches the existing scaffolding 1:1, lowest friction to remediate, keeps the door open to extracting services later if traffic ever justifies it. The fixes in §3 turn the current code into a clean version of this architecture without restructuring packages.

**Trade-off**: contexts share a JVM and (likely) a database. If `memorization` ever needs to scale independently of the Quran lookup workload, a future extraction is needed — but that is not today's problem.

---

## 7. Quick-Hit Action List

- [ ] Fix `AyahRepository.java` (compile blocker).
- [ ] Remove `@Service` from `QuranRules`; add `QuranDomainConfig`.
- [ ] Decide aggregate boundary (`Surah` root vs. separate); align factory accordingly.
- [ ] Make `Ayah`, `Surah` fields `final`; complete `Reciter`.
- [ ] Replace raw `String` fields with VOs (`SurahName`, `ReciterName`, `ReciterPseudo`).
- [ ] Tighten `PageNumber` lower bound to `1`.
- [ ] Rename `infrastructure.Adapter` → `infrastructure.adapter`.
- [ ] Decide persistence story; remove postgres dep or add JPA + Flyway.
- [ ] Add ArchUnit test guarding domain purity.
- [ ] Implement `AyahAudioUrlResolver` per `doc/ayah-audio-url-resolver.md` (port + at least one adapter).
- [ ] Stand up the application layer for one vertical slice (e.g. `GET /api/surahs/{rank}`).
- [ ] Start the `memorization` bounded context — that is the core domain.
