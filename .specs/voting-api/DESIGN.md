# DESIGN - Sistema de Votacao para Cooperativas

**Spec**: `.specs/voting-api/SPEC.md`  
**Status**: Implemented

## Architecture Overview

A solucao sera uma API REST JSON simples com Spring Boot, organizada em camadas tradicionais. A regra de negocio fica nos services; controllers apenas traduzem HTTP/JSON; repositories encapsulam persistencia com Spring Data JPA; PostgreSQL e o banco persistente.

```mermaid
graph TD
    Client[Mobile/API Client] --> Controller[REST Controllers /api/v1]
    Controller --> Service[Application Services]
    Service --> CpfPort[CPF Eligibility Client Interface]
    CpfPort --> FakeCpf[Fake CPF Eligibility Client]
    Service --> Repository[Spring Data JPA Repositories]
    Repository --> Database[(PostgreSQL)]
    Controller --> ErrorHandler[Global Exception Handler]
    Controller --> OpenAPI[Swagger/OpenAPI]
```

## Technology Choices

| Area | Choice | Rationale |
| --- | --- | --- |
| Language | Java 21 | Versao moderna e estavel para Spring Boot. |
| Build | Gradle | Direcao tecnica definida para o projeto. |
| Framework | Spring Boot | API REST, validacao, JPA, testes e configuracao simples. |
| Database | PostgreSQL | Persistencia relacional confiavel. |
| Persistence | Spring Data JPA | Menos boilerplate e bom encaixe com Spring Boot. |
| Boilerplate | Lombok | Reduz getters, construtores de injecao e loggers sem alterar contratos REST. |
| API docs | Springdoc OpenAPI | Swagger UI e `/v3/api-docs` com baixa complexidade. |
| Tests | JUnit 5, MockMvc | Cobertura dos contratos REST e regras principais. |
| Runtime local | Docker Compose | Sobe app e banco com um comando. |

## Components

### REST Controllers

- **Purpose**: Expor endpoints HTTP versionados em `/api/v1`.
- **Location**: `src/main/java/.../api`
- **Interfaces**:
  - `POST /api/v1/agendas`
  - `GET /api/v1/agendas/{agendaId}`
  - `POST /api/v1/agendas/{agendaId}/sessions`
  - `POST /api/v1/agendas/{agendaId}/votes`
  - `GET /api/v1/agendas/{agendaId}/result`
- **Dependencies**: Services, DTOs, Bean Validation.

### Services

- **Purpose**: Concentrar regras de negocio e transacoes.
- **Location**: `src/main/java/.../domain` ou `src/main/java/.../service`
- **Responsibilities**:
  - criar e consultar pautas;
  - abrir sessoes com duracao default quando necessario;
  - validar elegibilidade do CPF antes de persistir voto;
  - verificar sessao ativa por horario;
  - registrar voto unico por pauta e associado;
  - calcular resultado por contagem no banco.
- **Dependencies**: Repositories, CPF eligibility client interface, clock/time provider se necessario para testes.

### CPF Eligibility Client

- **Purpose**: Simular a integracao externa de elegibilidade por CPF sem acoplar o voting service a uma implementacao concreta.
- **Location**: `src/main/java/.../integration/cpf`
- **Interface**: `CpfEligibilityClient`
- **Method**: `check(String cpf): CpfEligibilityResult`
- **Implementation**: `FakeCpfEligibilityClient`
- **Behavior**:
  - CPF invalido gera erro de dominio traduzido para `404 Not Found`.
  - CPF valido com status `UNABLE_TO_VOTE` bloqueia o voto.
  - CPF valido com status `ABLE_TO_VOTE` permite continuar o fluxo normal.
- **Testing**: Nos testes do voting service/controller, substituir a interface por fake controlado ou mock para evitar aleatoriedade.

### Repositories

- **Purpose**: Acessar PostgreSQL via Spring Data JPA.
- **Location**: `src/main/java/.../repository`
- **Responsibilities**:
  - buscar pauta por ID;
  - buscar sessao ativa da pauta;
  - verificar existencia de voto por pauta e associado;
  - contar votos por pauta e escolha.

### Error Handling

- **Purpose**: Padronizar respostas de erro JSON.
- **Location**: `src/main/java/.../api/error`
- **Approach**: `@RestControllerAdvice` para converter excecoes de dominio, validacao e persistencia em `ErrorResponse`.

### OpenAPI Configuration

- **Purpose**: Publicar documentacao Swagger da API.
- **Location**: `src/main/java/.../config`
- **URLs esperadas**:
  - Swagger UI: `/swagger-ui.html`
  - OpenAPI JSON: `/v3/api-docs`

## Data Model

### Agenda

| Field | Type | Notes |
| --- | --- | --- |
| `id` | `Long` | Primary key. |
| `title` | `String` | Obrigatorio. |
| `description` | `String` | Opcional. |
| `createdAt` | `OffsetDateTime` | Data de criacao. |

**Relationships**: Uma pauta pode ter sessoes e votos.

### VotingSession

| Field | Type | Notes |
| --- | --- | --- |
| `id` | `Long` | Primary key. |
| `agenda` | `Agenda` | Pauta associada. |
| `startsAt` | `OffsetDateTime` | Inicio da sessao. |
| `endsAt` | `OffsetDateTime` | Fim calculado pela duracao. |

**Rule**: Sessao ativa e determinada por `startsAt <= now < endsAt`. Nao e necessario job para encerrar.

### Vote

| Field | Type | Notes |
| --- | --- | --- |
| `id` | `Long` | Primary key. |
| `agenda` | `Agenda` | Pauta votada. |
| `associateId` | `String` | Identificador unico do associado. |
| `choice` | `VoteChoice` | Enum `SIM` ou `NAO`. |
| `createdAt` | `OffsetDateTime` | Data do voto. |

**Constraints**:

- Unique constraint em `(agenda_id, associate_id)`.
- Indice em `agenda_id`.
- Indice em `(agenda_id, choice)` para contagem.

## REST Contracts

### Create agenda

`POST /api/v1/agendas`

Request:

```json
{
  "title": "Aprovar prestacao de contas",
  "description": "Votacao da prestacao de contas anual"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "title": "Aprovar prestacao de contas",
  "description": "Votacao da prestacao de contas anual",
  "createdAt": "2026-04-24T19:30:00-03:00"
}
```

### Open voting session

`POST /api/v1/agendas/{agendaId}/sessions`

Request:

```json
{
  "durationMinutes": 5
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "agendaId": 1,
  "startsAt": "2026-04-24T19:30:00-03:00",
  "endsAt": "2026-04-24T19:35:00-03:00"
}
```

### Create vote

`POST /api/v1/agendas/{agendaId}/votes`

Request:

```json
{
  "associateId": "associate-123",
  "cpf": "12345678901",
  "choice": "SIM"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "agendaId": 1,
  "associateId": "associate-123",
  "choice": "SIM",
  "createdAt": "2026-04-24T19:31:00-03:00"
}
```

### Get result

`GET /api/v1/agendas/{agendaId}/result`

Response `200 OK`:

```json
{
  "agendaId": 1,
  "yesVotes": 10,
  "noVotes": 3,
  "totalVotes": 13,
  "result": "APROVADO"
}
```

## Error Handling Strategy

| Error Scenario | HTTP | Handling |
| --- | --- | --- |
| Payload invalido | `400 Bad Request` | Bean Validation + `ErrorResponse`. |
| Pauta inexistente | `404 Not Found` | `ResponseStatusException` traduzida pelo handler global. |
| Sessao ativa duplicada | `409 Conflict` | Service rejeita se houver sessao ativa. |
| Voto sem sessao aberta | `409 Conflict` | Service verifica sessao antes de persistir. |
| Voto em sessao expirada | `409 Conflict` | Service compara `now` com `endsAt`. |
| CPF invalido | `404 Not Found` | CPF client/facade sinaliza CPF inexistente ou invalido. |
| CPF valido sem permissao | `409 Conflict` | CPF client/facade retorna `UNABLE_TO_VOTE`. |
| Voto duplicado | `409 Conflict` | Service verifica existencia e banco reforca com unique constraint. |
| Erro inesperado | `500 Internal Server Error` | Log com stack trace; resposta sem detalhes internos. |

## Logging

- Logar criacao de pauta em nivel `INFO` com `agendaId`.
- Logar abertura de sessao em nivel `INFO` com `agendaId`, `startsAt` e `endsAt`.
- Logar voto aceito em nivel `INFO` com `agendaId` e `associateId`.
- Logar rejeicao por CPF em nivel `WARN`, sem expor dados sensiveis alem do minimo necessario.
- Logar rejeicoes esperadas em nivel `WARN` sem stack trace.
- Logar erros inesperados em nivel `ERROR` com stack trace.

## Docker and Configuration

- `docker-compose.yml` devera subir `app` e `postgres`.
- Variaveis esperadas:
  - `SPRING_DATASOURCE_URL`
  - `SPRING_DATASOURCE_USERNAME`
  - `SPRING_DATASOURCE_PASSWORD`
- PostgreSQL devera usar volume nomeado para persistir dados localmente.
- Aplicacao exposta em `localhost:8080`.

## Testing Design

- Testes de controller com MockMvc para contratos HTTP e JSON.
- Testes de service para regras de negocio quando agregarem valor.
- Testes de repository podem ser incluidos se a configuracao usar banco de teste ou Testcontainers em evolucao futura.
- O MVP deve garantir ao menos a cobertura dos fluxos listados em `.specs/voting-api/SPEC.md`.
- CPF bonus deve ter testes para CPF invalido, `UNABLE_TO_VOTE` e `ABLE_TO_VOTE`, usando mock/fake deterministico da interface.

## Bonus Design

- CPF fake deve entrar atras de uma interface simples, por exemplo `CpfEligibilityClient`, para nao contaminar a regra principal.
- CPF bonus deve ser implementado depois do MVP e antes do fechamento final.
- Performance deve priorizar contagens no banco e restricoes/indices, sem cache ou mensageria no MVP.
