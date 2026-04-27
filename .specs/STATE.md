# State

**Last Updated:** 2026-04-26T21:15:19-03:00  
**Current Work:** T2 complete; starting T3

## Recent Decisions

### AD-001: REST JSON API v1 (2026-04-24)

**Decision:** Use conventional REST JSON endpoints under `/api/v1`.  
**Reason:** Keeps the backend simple and clear for mobile consumption.  
**Trade-off:** Does not implement the README annex screen-message model in the MVP.  
**Impact:** Controllers, Swagger docs and tests should use `/api/v1` paths.

### AD-002: PostgreSQL persistence (2026-04-24)

**Decision:** Use PostgreSQL as the persistent database.  
**Reason:** The challenge requires durable storage across restarts and the user selected PostgreSQL.  
**Trade-off:** Local execution depends on Docker Compose or a configured PostgreSQL instance.  
**Impact:** Entities and repositories should be designed for relational constraints and indexes.

### AD-003: Simple layered Spring Boot architecture (2026-04-24)

**Decision:** Use Controller -> Service -> Repository -> PostgreSQL.  
**Reason:** The challenge values simplicity and maintainability.  
**Trade-off:** No CQRS, messaging, cache or extra architectural layers in the MVP.  
**Impact:** Business rules live in services; controllers stay thin.

### AD-004: CPF fake included after MVP (2026-04-25)

**Decision:** CPF fake client/facade is part of the implementation scope, executed after the MVP.  
**Reason:** The bonus is required now, but the core voting flow should still be built and tested first.  
**Trade-off:** Vote request will gain CPF validation after the initial MVP task sequence.  
**Impact:** Voting service must depend on a `CpfEligibilityClient` interface and tests must cover invalid CPF, `UNABLE_TO_VOTE` and `ABLE_TO_VOTE`.

### AD-005: Performance bonus remains deferred (2026-04-25)

**Decision:** Performance hardening remains deferred until MVP and CPF bonus are complete.  
**Reason:** The project should stay simple and avoid premature optimization.  
**Trade-off:** High-volume tests are not part of the first implementation pass.  
**Impact:** Keep database-side counts and constraints, but do not add cache, async processing or load tooling yet.

## Active Blockers

None.

## Completed Work

### T1 scaffold implementation (2026-04-26)

**Scope Completed:** Added Gradle/Spring Boot project scaffold, Java 21 toolchain configuration, required dependencies, Spring Boot application entrypoint, default application config and context load test.  
**Fix Applied:** Replaced an incorrect Gradle wrapper JAR that caused `NoClassDefFoundError: org/gradle/wrapper/IDownload`.  
**Verification:** `./gradlew --version` starts Gradle 8.14.2 with Java 21; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T2 Docker Compose runtime (2026-04-26)

**Scope Completed:** Added Dockerfile, Docker Compose services for app and PostgreSQL, named PostgreSQL volume, datasource environment variables and explicit app port `8080`.  
**Automated Verification:** `./gradlew test` passed; `./gradlew bootJar` passed.  
**Gate Status:** `docker compose up --build` confirmed by user in Docker-enabled environment.  
**Deviation:** None from SPEC/DESIGN.

## Known Risks

### R-001: Duplicate votes under concurrency

**Impact:** Two simultaneous requests from the same associate could bypass service checks.  
**Mitigation:** Add database unique constraint on `(agenda_id, associate_id)` and translate constraint violations to `409 Conflict`.

### R-002: Session expiration timing

**Impact:** Votes near session boundary can be accepted or rejected incorrectly if time handling is inconsistent.  
**Mitigation:** Use one consistent time source in services and compare `now` against `endsAt`.

### R-003: Result performance with high vote volume

**Impact:** Loading all votes into memory would not scale.  
**Mitigation:** Count votes in the database and add indexes for agenda and choice.

## Deferred Ideas

- [ ] Add high-volume/performance test scenario after MVP.
- [ ] Consider Testcontainers for PostgreSQL integration tests after basic MockMvc coverage is stable.
- [ ] Add database migration tooling if schema evolution becomes necessary.

## Todos

- [ ] Implement T3 domain model and persistence.
- [ ] Implement CPF bonus after the MVP test suite is passing.
- [ ] Keep README commands aligned with the real Docker/Gradle setup once code exists.

## Preferences

**Model Guidance Shown:** never
