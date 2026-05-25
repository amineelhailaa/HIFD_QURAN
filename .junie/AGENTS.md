# Project Documentation for Agents

This document provides project-specific details to aid development and debugging.

## Build/Configuration Instructions

### Backend (Spring Boot)
- **Requirements**: Java 21, Maven.
- **Build**: Run `./mvnw clean install` from the `backend` directory.
- **Run**: Run `./mvnw spring-boot:run` from the `backend` directory.
- **Environment**: Ensure a PostgreSQL instance is available if running the full application, as configured in `pom.xml`.

### Frontend (React + Vite)
- **Requirements**: Node.js, npm/yarn.
- **Setup**: Run `npm install` in the `frontend` directory.
- **Run**: Run `npm run dev` in the `frontend` directory for development.
- **Build**: Run `npm run build` for production assets.

## Testing Information

### Backend Tests
- **Running Tests**: Execute `./mvnw test` in the `backend` directory to run all tests.
- **Test Types**:
  - **Unit Tests**: Located in `src/test/java/...` alongside the classes they test. Preferred for domain logic.
  - **Integration Tests**: Use `@SpringBootTest` for tests requiring the full Spring context (e.g., `JsonQuranMetadataProviderTest`).
- **Guidelines**:
  - Use JUnit 5 and AssertJ/JUnit assertions.
  - Mock external dependencies where possible to keep tests fast.
  - Place tests in the same package structure as the source code under `src/test/java`.

### Frontend Tests
- Currently, no automated test suite is configured for the frontend. Recommended to use Vitest or Jest if added.

### Demonstration Test Example (Backend)
To add a new unit test, create a class in `src/test/java` matching the package and name of the class under test + `Test` suffix.

Example for a Domain Value Object:
```java
package com.quranhifd.backend.quran.domain.values;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AyahRankInSurahTest {
    @Test
    void shouldCreateAyahRankInSurahForValidValue() {
        AyahRankInSurah rank = new AyahRankInSurah(1);
        assertEquals(1, rank.value());
    }

    @Test
    void shouldThrowExceptionForInvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> new AyahRankInSurah(0));
    }
}
```

## Additional Development Information

### Code Style
- **Backend**: Follows standard Spring Boot / Java conventions. Records are used for Value Objects (e.g., `AyahRankInSurah`, `SurahRank`).
- **Frontend**: Uses Functional Components with React hooks. Vite is used as the build tool.
- **Project Structure**:
  - `backend`: Java Spring Boot application.
  - `frontend`: React frontend application.
  - Domain-Driven Design (DDD) patterns are evident in the backend (e.g., `domain` vs `infrastructure` packages).

### Debugging
- Backend logs are visible in the console when running via Maven.
- Frontend debugging can be done via browser developer tools.
