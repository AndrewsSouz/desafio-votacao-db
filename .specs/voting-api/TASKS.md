# TASKS - Sistema de Votacao para Cooperativas

**Design**: `.specs/voting-api/DESIGN.md`  
**Status**: Implemented

## Execution Plan

### Phase 1: Foundation

```text
T1 -> T2 -> T3 -> T4
```

### Phase 2: MVP API

```text
T4 -> T5 -> T6 -> T7 -> T8 -> T9
```

### Phase 3: MVP Quality

```text
T9 -> T10 -> T11
```

### Phase 4: CPF Bonus

```text
T11 -> T12 -> T13 -> T14
```

### Phase 5: Final Documentation and Performance

```text
T14 -> T15
T16
```

## Task Breakdown

### T1: Create Spring Boot Gradle project

**What**: Scaffold Java 21 Spring Boot project using Gradle.  
**Where**: project root and `src/main/java`.  
**Depends on**: None.  
**Requirement**: VOTE-17.

**Done when**:

- [x] Gradle wrapper and build files exist.
- [x] Java 21 is configured.
- [x] Spring Boot application starts locally.
- [x] Dependencies include web, validation, data JPA, PostgreSQL driver, tests and Springdoc OpenAPI.

**Tests**: context load test.  
**Gate**: `./gradlew test`.

### T2: Add Docker Compose runtime

**What**: Configure Docker Compose for app and PostgreSQL.  
**Where**: `docker-compose.yml`, Dockerfile if needed, application configuration.  
**Depends on**: T1.  
**Requirement**: VOTE-12, VOTE-17.

**Done when**:

- [x] `docker compose up --build` starts app and database.
- [x] PostgreSQL uses a named volume.
- [x] Datasource is configurable by environment variables.
- [x] App exposes port `8080`.

**Tests**: startup smoke check.  
**Gate**: `docker compose up --build`.

### T3: Create domain model and persistence

**What**: Implement `Agenda`, `VotingSession`, `Vote`, enums and repositories.  
**Where**: `src/main/java/.../domain` and `src/main/java/.../repository`.  
**Depends on**: T1.  
**Requirement**: VOTE-01, VOTE-03, VOTE-07, VOTE-10, VOTE-12.

**Done when**:

- [x] Entities map to PostgreSQL tables.
- [x] `VoteChoice` supports only `SIM` and `NAO`.
- [x] Unique constraint prevents duplicate vote by `(agenda_id, associate_id)`.
- [x] Repository methods support active session lookup and vote counts.

**Tests**: repository or service-backed persistence tests.  
**Gate**: `./gradlew test`.

### T4: Add API DTOs and validation

**What**: Create request/response DTOs and validation annotations.  
**Where**: `src/main/java/.../api/dto`.  
**Depends on**: T1.  
**Requirement**: VOTE-01, VOTE-03, VOTE-04, VOTE-07, VOTE-08, VOTE-13.

**Done when**:

- [x] `CreateAgendaRequest` requires non-blank title.
- [x] `OpenSessionRequest` accepts optional positive `durationMinutes`.
- [x] MVP `CreateVoteRequest` requires non-blank `associateId` and valid choice.
- [x] CPF bonus later extends `CreateVoteRequest` with required `cpf`.
- [x] Response DTOs match `.specs/voting-api/SPEC.md`.

**Tests**: MockMvc validation scenarios.  
**Gate**: `./gradlew test`.

### T5: Implement agenda service and endpoints

**What**: Create and retrieve agendas.  
**Where**: service and controller packages.  
**Depends on**: T3, T4.  
**Requirement**: VOTE-01, VOTE-02.

**Done when**:

- [x] `POST /api/v1/agendas` returns `201 Created`.
- [x] `GET /api/v1/agendas/{agendaId}` returns `200 OK` for existing agenda.
- [x] Missing agenda returns `404 Not Found`.
- [x] Logs include agenda creation.

**Tests**: MockMvc create/get agenda.  
**Gate**: `./gradlew test`.

### T6: Implement voting session service and endpoint

**What**: Open voting sessions with explicit or default duration.  
**Where**: service and controller packages.  
**Depends on**: T3, T4, T5.  
**Requirement**: VOTE-03, VOTE-04, VOTE-05, VOTE-06.

**Done when**:

- [x] `POST /api/v1/agendas/{agendaId}/sessions` returns `201 Created`.
- [x] Missing `durationMinutes` defaults to 1 minute.
- [x] Nonexistent agenda returns `404 Not Found`.
- [x] Existing active session returns `409 Conflict`.
- [x] Logs include session opening.

**Tests**: MockMvc session scenarios.  
**Gate**: `./gradlew test`.

### T7: Implement vote service and endpoint

**What**: Register votes during active sessions.  
**Where**: service and controller packages.  
**Depends on**: T3, T4, T6.  
**Requirement**: VOTE-07, VOTE-08, VOTE-09, VOTE-10.

**Done when**:

- [x] `POST /api/v1/agendas/{agendaId}/votes` returns `201 Created` for valid vote.
- [x] Invalid choice returns `400 Bad Request`.
- [x] Missing or expired session returns `409 Conflict`.
- [x] Duplicate vote returns `409 Conflict`.
- [x] Database uniqueness protects concurrent duplicate votes.
- [x] Logs include accepted and rejected votes.

**Tests**: MockMvc vote scenarios, including duplicate vote.  
**Gate**: `./gradlew test`.

### T8: Implement result endpoint

**What**: Return vote totals and final result.  
**Where**: service and controller packages.  
**Depends on**: T7.  
**Requirement**: VOTE-11.

**Done when**:

- [x] `GET /api/v1/agendas/{agendaId}/result` returns totals by choice.
- [x] `APROVADO` when `SIM > NAO`.
- [x] `REPROVADO` when `SIM <= NAO`.
- [x] Query counts votes in database instead of loading all rows.

**Tests**: MockMvc result scenarios.  
**Gate**: `./gradlew test`.

### T9: Implement consistent error handling

**What**: Add global exception handling and standard JSON errors.  
**Where**: `src/main/java/.../api/error`.  
**Depends on**: T5, T6, T7, T8.  
**Requirement**: VOTE-13, VOTE-14.

**Done when**:

- [x] Validation errors return `400`.
- [x] Not found errors return `404`.
- [x] Business conflicts return `409`.
- [x] Unexpected errors return `500` with safe message.
- [x] Error body includes `timestamp`, `status`, `error`, `message`, `path`.

**Tests**: MockMvc error response assertions.  
**Gate**: `./gradlew test`.

### T10: Add OpenAPI/Swagger documentation

**What**: Configure Springdoc and annotate endpoints where useful.  
**Where**: build config, controllers and OpenAPI config.  
**Depends on**: T5, T6, T7, T8, T9.  
**Requirement**: VOTE-15.

**Done when**:

- [x] Swagger UI is available at `/swagger-ui.html`.
- [x] OpenAPI JSON is available at `/v3/api-docs`.
- [x] Endpoints and schemas are visible and understandable.

**Tests**: MockMvc smoke check for OpenAPI docs endpoint.  
**Gate**: `./gradlew test`.

### T11: Complete MVP automated test suite

**What**: Ensure all required JUnit/MockMvc scenarios are covered.  
**Where**: `src/test/java`.  
**Depends on**: T9, T10.  
**Requirement**: VOTE-16.

**Done when**:

- [x] Create agenda success and invalid request are tested.
- [x] Open session with explicit and default duration is tested.
- [x] Session for missing agenda is tested.
- [x] `SIM` and `NAO` votes are tested.
- [x] Duplicate vote is tested.
- [x] Missing/expired session vote rejection is tested.
- [x] Result totals are tested.
- [x] Error format is tested.

**Tests**: JUnit and MockMvc.  
**Gate**: `./gradlew test`.

### T12: Add CPF eligibility interface and fake client

**What**: Create a CPF eligibility interface/facade and fake implementation.  
**Where**: `src/main/java/.../integration/cpf`.  
**Depends on**: T11.  
**Requirement**: VOTE-21.

**Done when**:

- [x] `CpfEligibilityClient` interface exists.
- [x] Fake implementation can represent invalid CPF, `ABLE_TO_VOTE` and `UNABLE_TO_VOTE`.
- [x] Voting code depends on the interface, not the concrete fake.
- [x] Test setup can control the returned CPF outcome deterministically.

**Tests**: unit tests for fake/client behavior where useful.  
**Gate**: `./gradlew test`.

### T13: Integrate CPF validation into vote flow

**What**: Validate CPF before normal vote validations and persistence.  
**Where**: vote request DTO and voting service.  
**Depends on**: T12.  
**Requirement**: VOTE-18, VOTE-19, VOTE-20, VOTE-21.

**Done when**:

- [x] `CreateVoteRequest` includes required `cpf`.
- [x] Invalid CPF returns `404 Not Found`.
- [x] Valid CPF with `UNABLE_TO_VOTE` blocks the vote.
- [x] Valid CPF with `ABLE_TO_VOTE` continues normal session, duplicate-vote and persistence validations.
- [x] CPF is not required to be returned in vote responses.

**Tests**: MockMvc vote scenarios with controlled CPF outcomes.  
**Gate**: `./gradlew test`.

### T14: Add CPF bonus automated tests

**What**: Cover CPF invalid, unable and able-to-vote flows.  
**Where**: `src/test/java`.  
**Depends on**: T13.  
**Requirement**: VOTE-18, VOTE-19, VOTE-20.

**Done when**:

- [x] CPF invalid returns `404 Not Found`.
- [x] CPF valid with `UNABLE_TO_VOTE` blocks the vote and does not persist it.
- [x] CPF valid with `ABLE_TO_VOTE` allows the existing valid vote flow.
- [x] Tests do not depend on random outcomes.

**Tests**: JUnit and MockMvc.  
**Gate**: `./gradlew test`.

### T15: Finalize README execution instructions

**What**: Update README after implementation details are real.  
**Where**: `README.md`.  
**Depends on**: T2, T10, T14.  
**Requirement**: VOTE-17.

**Done when**:

- [x] README commands match actual Docker Compose setup.
- [x] API and Swagger URLs are correct.
- [x] Example curl commands work.
- [x] Persistence behavior is documented.

**Tests**: Manually run README commands.  
**Gate**: `docker compose up --build` and `./gradlew test`.

### T16: Performance hardening

**What**: Add performance-focused checks and optional load/performance notes.  
**Where**: repositories, database indexes, docs/tests.  
**Depends on**: MVP complete.  
**Requirement**: VOTE-22.

**Done when**:

- [x] Result counts remain database-side.
- [x] Index strategy is reviewed.
- [x] High-volume vote scenario is documented or tested.
- [x] No cache or async processing is added without measured need.

**Tests**: targeted performance or repository tests.  
**Gate**: `./gradlew test`.

## Validation Matrix

| Requirement | Covered by Tasks | Test Type |
| --- | --- | --- |
| VOTE-01 | T3, T4, T5 | MockMvc |
| VOTE-02 | T5 | MockMvc |
| VOTE-03 | T3, T4, T6 | MockMvc |
| VOTE-04 | T4, T6 | MockMvc |
| VOTE-05 | T6 | MockMvc |
| VOTE-06 | T6 | MockMvc |
| VOTE-07 | T3, T4, T7 | MockMvc |
| VOTE-08 | T4, T7, T9 | MockMvc |
| VOTE-09 | T6, T7, T9 | MockMvc |
| VOTE-10 | T3, T7 | MockMvc + persistence |
| VOTE-11 | T8 | MockMvc |
| VOTE-12 | T2, T3 | startup/persistence |
| VOTE-13 | T9 | MockMvc |
| VOTE-14 | T5, T6, T7, T9 | review + tests where applicable |
| VOTE-15 | T10 | MockMvc smoke |
| VOTE-16 | T11 | JUnit/MockMvc |
| VOTE-17 | T1, T2, T15 | Docker + Gradle |
| VOTE-18 | T13, T14 | MockMvc |
| VOTE-19 | T13, T14 | MockMvc |
| VOTE-20 | T13, T14 | MockMvc |
| VOTE-21 | T12, T13 | unit + review |
| VOTE-22 | T16 | repository/performance documentation |

## Implementation Guardrails

- Keep the design simple; do not add CQRS, messaging, cache or separate modules for the MVP.
- Prefer service-level transaction boundaries.
- Let database constraints reinforce important invariants.
- Implement CPF fake only after the MVP test suite is passing.
- Keep CPF integration behind `CpfEligibilityClient`; do not call the fake implementation directly from the voting service.
- Keep performance extras limited to measured/simple improvements unless a future load test justifies more complexity.
- Do not change API versioning away from `/api/v1` without updating SPEC, DESIGN, TASKS and README.
