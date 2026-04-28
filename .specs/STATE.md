# State

**Last Updated:** 2026-04-27T21:45:41-03:00
**Current Work:** Documentation/spec review after Lombok refactor

## Recent Decisions

### AD-008: Lombok for boilerplate reduction (2026-04-27)

**Decision:** Use Lombok for entity getters/protected JPA constructors, constructor injection and SLF4J log fields.
**Reason:** Reduces boilerplate while keeping DTO records and domain constructors explicit.
**Trade-off:** Build now depends on Lombok annotation processing.
**Impact:** Avoid `@Data`, public setters or generated all-args constructors on JPA entities unless a future change explicitly needs them.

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

### AD-005: Performance bonus sequenced after MVP and CPF (2026-04-25)

**Decision:** Performance hardening was deferred until MVP and CPF bonus were complete, then implemented with database-side counts, indexes and repository-level high-volume coverage.
**Reason:** The project should stay simple and avoid premature optimization.  
**Trade-off:** Full load testing is not part of the implementation pass.
**Impact:** Keep database-side counts and constraints, but do not add cache, async processing or load tooling yet.

### AD-006: Database-backed vote invariants (2026-04-26)

**Decision:** Map `VoteChoice` as a string enum and enforce duplicate vote protection with a unique constraint on `(agenda_id, associate_id)`.  
**Reason:** Keeps persisted values readable and reinforces the service rule at database level for concurrent requests.  
**Trade-off:** Enum value names become part of the database contract.  
**Impact:** Future vote choices require an explicit enum/database compatibility review.

### AD-007: MVP vote DTO excludes CPF until bonus flow (2026-04-26)

**Decision:** Keep `CreateVoteRequest` with `associateId` and `choice` only for the MVP DTO task.  
**Reason:** T4 explicitly states that CPF is added later by the CPF bonus task sequence.  
**Trade-off:** The final vote request contract will change in T13.  
**Impact:** Vote controller/service tests before T13 should not require CPF.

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

### T3 domain model and persistence (2026-04-26)

**Scope Completed:** Added `Agenda`, `VotingSession`, `Vote`, `VoteChoice` and Spring Data JPA repositories.  
**Rules Covered:** `VoteChoice` only supports `SIM` and `NAO`; duplicate votes are constrained by `(agenda_id, associate_id)`; repositories support active session lookup, duplicate vote checks and database-side vote counts.  
**Verification:** Repository-focused JPA tests passed; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T4 API DTOs and validation (2026-04-26)

**Scope Completed:** Added request and response DTOs for agenda creation, session opening, voting, result and standard error responses.  
**Rules Covered:** Agenda title is non-blank; session duration is optional but positive when present; MVP vote request requires associate ID and valid `SIM`/`NAO` choice.  
**Verification:** MockMvc DTO validation tests passed; `./gradlew test` passed.  
**Deviation:** None from TASKS. CPF remains deferred to T13 as planned.

### T5 agenda service and endpoints (2026-04-26)

**Scope Completed:** Added agenda service and REST controller for `POST /api/v1/agendas` and `GET /api/v1/agendas/{agendaId}`.  
**Rules Covered:** Agenda creation returns `201 Created`; existing agenda lookup returns `200 OK`; missing agenda returns `404 Not Found`; agenda creation is logged.  
**Verification:** Agenda MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** Error body is not standardized yet because global error handling is planned for T9.

### T6 voting session service and endpoint (2026-04-27)

**Scope Completed:** Added session opening flow under `POST /api/v1/agendas/{agendaId}/sessions`.  
**Rules Covered:** Explicit duration returns `201 Created`; missing duration defaults to 1 minute; nonexistent agenda returns `404 Not Found`; an existing active session returns `409 Conflict`; session opening is logged.  
**Verification:** Session MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** Error body is not standardized yet because global error handling is planned for T9.

### T7 vote service and endpoint (2026-04-27)

**Scope Completed:** Added vote registration flow under `POST /api/v1/agendas/{agendaId}/votes`.  
**Rules Covered:** Valid vote during an active session returns `201 Created`; invalid enum choice returns `400 Bad Request`; missing or expired session returns `409 Conflict`; duplicate vote returns `409 Conflict`; database uniqueness still reinforces duplicate protection.  
**Verification:** Vote MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** Error body is not standardized yet because global error handling is planned for T9.

### T8 result service and endpoint (2026-04-27)

**Scope Completed:** Added result lookup under `GET /api/v1/agendas/{agendaId}/result`.  
**Rules Covered:** Returns `SIM`, `NAO`, total votes and final result; `APROVADO` when `SIM > NAO`; `REPROVADO` when `SIM <= NAO`; missing agenda returns `404 Not Found`.  
**Verification:** Result MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T9 consistent error handling (2026-04-27)

**Scope Completed:** Added global REST exception handling with standard `ErrorResponse` bodies for validation failures, malformed JSON/enum payloads, not found responses, business conflicts and unexpected errors.  
**Rules Covered:** Error responses include `timestamp`, `status`, `error`, `message` and `path`; expected domain rejections are logged without stack traces; unexpected errors are logged at `ERROR` with stack trace and return a safe message.  
**Verification:** Error handling MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T10 OpenAPI/Swagger documentation (2026-04-27)

**Scope Completed:** Added OpenAPI metadata configuration, endpoint summaries/descriptions and smoke tests for `/v3/api-docs` and `/swagger-ui.html`.  
**Rules Covered:** OpenAPI JSON exposes the public `/api/v1` agenda, session, vote and result endpoints with readable operation text; schemas for request/response/error DTOs are present; Swagger UI shortcut redirects to the Springdoc UI.  
**Verification:** OpenAPI MockMvc tests passed; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T11 MVP automated test suite (2026-04-27)

**Scope Completed:** Reviewed MVP MockMvc/JUnit coverage and added the missing valid `NAO` vote endpoint scenario.  
**Rules Covered:** Agenda creation/validation, session durations and missing agenda, `SIM` and `NAO` votes, duplicate votes, missing/expired session rejections, result totals and standard error format are covered by automated tests.  
**Verification:** Full test suite passed with `./gradlew test`.  
**Deviation:** None from SPEC/DESIGN.

### T12 CPF eligibility interface and fake client (2026-04-27)

**Scope Completed:** Added `CpfEligibilityClient`, `CpfEligibilityResult` and deterministic `FakeCpfEligibilityClient`.  
**Rules Covered:** Fake client can represent invalid CPF, `UNABLE_TO_VOTE` and `ABLE_TO_VOTE` through fixed CPF inputs; implementation is behind the interface for T13 integration.  
**Decision:** The fake returns `INVALID` for null, non-numeric or non-11-digit CPFs, `UNABLE_TO_VOTE` for valid CPFs ending in `0`, and `ABLE_TO_VOTE` for other valid CPFs.  
**Verification:** Fake CPF unit tests passed; `./gradlew test` passed.  
**Deviation:** Voting service integration remains intentionally deferred to T13.

### T13 CPF validation integration (2026-04-27)

**Scope Completed:** Added required `cpf` to `CreateVoteRequest` and integrated `CpfEligibilityClient` into `VotingService` before normal agenda/session/duplicate vote validations.  
**Rules Covered:** Invalid CPF returns `404 Not Found`; valid CPF with `UNABLE_TO_VOTE` returns `409 Conflict`; valid CPF with `ABLE_TO_VOTE` continues the existing vote flow; vote responses still omit CPF.  
**Verification:** CPF vote MockMvc scenarios passed; `./gradlew test` passed.  
**Deviation:** None from SPEC/DESIGN.

### T14 CPF bonus automated tests (2026-04-27)

**Scope Completed:** Strengthened CPF voting tests with deterministic CPF inputs, persistence assertions and response assertions that CPF is not returned.  
**Rules Covered:** Invalid CPF returns `404 Not Found` without persisting a vote; `UNABLE_TO_VOTE` returns `409 Conflict` without persisting a vote; `ABLE_TO_VOTE` allows vote persistence and keeps CPF out of `VoteResponse`.  
**Verification:** Full test suite passed with `./gradlew test`.  
**Deviation:** None from SPEC/DESIGN.

### T15 README execution instructions (2026-04-27)

**Scope Completed:** Updated README execution guidance to match the implemented Docker Compose runtime, API URLs, Swagger URLs, CPF vote request contract and persistence behavior.  
**Rules Covered:** README uses real `docker compose up --build`, `docker compose down`, `docker compose down -v`, `/api/v1` endpoint examples with CPF, Swagger/OpenAPI URLs and a stale Swagger UI troubleshooting note.  
**Verification:** `./gradlew test` passed; `./gradlew test --tests OpenApiDocumentationTests` passed; Docker Compose configuration validated with `docker compose config`.  
**Deviation:** Full `docker compose up --build` was not completed in this environment because Docker daemon socket access failed with `permission denied`.

### T16 performance hardening (2026-04-27)

**Scope Completed:** Reviewed result counting and index strategy, documented performance constraints and added a high-volume repository count test.  
**Rules Covered:** Result totals remain database-side via `countByAgendaIdAndChoice`; votes keep unique constraint `(agenda_id, associate_id)`, index `agenda_id` and index `(agenda_id, choice)`; no cache, async processing or messaging was added without measurement.  
**Verification:** High-volume repository test passed; `./gradlew test` passed.  
**Deviation:** No load-testing tool was added; the MVP keeps performance validation at repository/query strategy level.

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

- [ ] Consider Testcontainers for PostgreSQL integration tests after basic MockMvc coverage is stable.
- [ ] Add database migration tooling if schema evolution becomes necessary.

## Todos

- [ ] Final delivery review.

## Preferences

**Model Guidance Shown:** never
