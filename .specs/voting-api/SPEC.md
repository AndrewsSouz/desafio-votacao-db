# SPEC - Sistema de Votacao para Cooperativas

## Problem Statement

Cooperativas precisam registrar pautas, abrir sessoes de votacao e contabilizar votos de associados de forma confiavel, rastreavel e persistente. A solucao deve expor uma API REST JSON simples para ser consumida por um aplicativo mobile, sem incluir autenticacao nem interface cliente nesta entrega.

## Goals

- Criar uma API REST JSON versionada em `/api/v1`.
- Permitir cadastro e consulta de pautas.
- Permitir abertura de sessoes de votacao com duracao definida ou default de 1 minuto.
- Permitir votos `SIM` ou `NAO` de associados identificados por ID unico.
- Garantir que cada associado vote apenas uma vez por pauta.
- Contabilizar votos e retornar resultado aprovado/reprovado.
- Persistir pautas, sessoes e votos em PostgreSQL.
- Validar elegibilidade de voto por CPF usando um client/facade fake.
- Documentar a API com OpenAPI/Swagger.
- Cobrir regras principais com testes automatizados JUnit e MockMvc.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Autenticacao e autorizacao | O desafio permite abstrair seguranca das interfaces. |
| Aplicativo mobile | O cliente nao faz parte da avaliacao. |
| Integracao real com sistemas externos | O CPF sera validado por client/facade fake, sem chamada externa real. |
| Mensagens de tela FORMULARIO/SELECAO | A decisao atual e usar REST JSON simples para a API v1. |
| Testes de carga completos | Performance fica como evolucao P3, com desenho preparado para indices e consultas eficientes. |

## User Stories

### P1: Criar pauta MVP

**User Story**: Como usuario da cooperativa, quero cadastrar uma pauta para que ela possa receber uma sessao de votacao.

**Why P1**: Sem pauta nao existe unidade de votacao.

**Acceptance Criteria**:

1. WHEN o cliente enviar `POST /api/v1/agendas` com titulo valido THEN o sistema SHALL criar a pauta e retornar `201 Created`.
2. WHEN a pauta for criada THEN o sistema SHALL retornar `id`, `title`, `description`, `createdAt` e status inicial.
3. WHEN o titulo estiver ausente ou vazio THEN o sistema SHALL retornar `400 Bad Request` com erro JSON padronizado.
4. WHEN o cliente consultar `GET /api/v1/agendas/{agendaId}` para uma pauta existente THEN o sistema SHALL retornar `200 OK` com os dados da pauta.
5. WHEN o cliente consultar uma pauta inexistente THEN o sistema SHALL retornar `404 Not Found`.

**Independent Test**: Criar uma pauta via MockMvc e consultar o mesmo ID em seguida.

### P1: Abrir sessao de votacao MVP

**User Story**: Como usuario da cooperativa, quero abrir uma sessao para uma pauta para que associados possam votar por tempo determinado.

**Why P1**: A sessao define a janela valida de votos.

**Acceptance Criteria**:

1. WHEN o cliente enviar `POST /api/v1/agendas/{agendaId}/sessions` com `durationMinutes` positivo THEN o sistema SHALL abrir a sessao e retornar `201 Created`.
2. WHEN `durationMinutes` nao for informado THEN o sistema SHALL usar duracao default de 1 minuto.
3. WHEN a pauta nao existir THEN o sistema SHALL retornar `404 Not Found`.
4. WHEN ja existir sessao ativa para a pauta THEN o sistema SHALL retornar `409 Conflict`.
5. WHEN o horario atual for maior ou igual a `endsAt` THEN o sistema SHALL considerar a sessao encerrada automaticamente, sem depender de job agendado.

**Independent Test**: Abrir sessao com duracao informada e abrir outra sem duracao, validando `startsAt` e `endsAt`.

### P1: Registrar voto MVP

**User Story**: Como associado, quero votar `SIM` ou `NAO` em uma pauta para participar da decisao.

**Why P1**: O voto e o evento central do dominio.

**Acceptance Criteria**:

1. WHEN o cliente enviar `POST /api/v1/agendas/{agendaId}/votes` com `associateId` e `choice` validos durante sessao aberta THEN o sistema SHALL registrar o voto e retornar `201 Created`.
2. WHEN `choice` for diferente de `SIM` ou `NAO` THEN o sistema SHALL retornar `400 Bad Request`.
3. WHEN nao houver sessao aberta para a pauta THEN o sistema SHALL retornar `409 Conflict`.
4. WHEN a sessao estiver encerrada THEN o sistema SHALL retornar `409 Conflict`.
5. WHEN o mesmo `associateId` tentar votar novamente na mesma pauta THEN o sistema SHALL retornar `409 Conflict`.
6. WHEN votos simultaneos forem enviados pelo mesmo associado para a mesma pauta THEN o sistema SHALL persistir apenas um voto.

**Independent Test**: Registrar voto valido e tentar repetir o voto do mesmo associado na mesma pauta.

### P1: Consultar resultado MVP

**User Story**: Como usuario da cooperativa, quero consultar o resultado da pauta para saber a decisao final.

**Why P1**: O resultado fecha o ciclo de valor da votacao.

**Acceptance Criteria**:

1. WHEN o cliente enviar `GET /api/v1/agendas/{agendaId}/result` para pauta existente THEN o sistema SHALL retornar totais de `SIM`, `NAO`, total geral e resultado.
2. WHEN votos `SIM` forem maiores que votos `NAO` THEN o resultado SHALL ser `APROVADO`.
3. WHEN votos `SIM` forem menores ou iguais a votos `NAO` THEN o resultado SHALL ser `REPROVADO`.
4. WHEN nao houver votos THEN o sistema SHALL retornar totais zerados e resultado `REPROVADO`.
5. WHEN a pauta nao existir THEN o sistema SHALL retornar `404 Not Found`.

**Independent Test**: Criar pauta, abrir sessao, registrar votos e consultar contagem final.

### P2: CPF fake client bonus

**User Story**: Como avaliador, quero ver um client fake de CPF para validar a extensibilidade da regra de voto.

**Why P2**: E uma tarefa bonus dentro do escopo de implementacao, executada depois do MVP para preservar simplicidade.

**Acceptance Criteria**:

1. WHEN o cliente votar THEN o request SHALL incluir `cpf`.
2. WHEN o CPF fake client considerar o CPF invalido THEN o sistema SHALL retornar `404 Not Found`.
3. WHEN o CPF fake client considerar o CPF valido e retornar `UNABLE_TO_VOTE` THEN o sistema SHALL bloquear o voto com erro consistente.
4. WHEN o CPF fake client considerar o CPF valido e retornar `ABLE_TO_VOTE` THEN o sistema SHALL continuar as validacoes normais de sessao, voto duplicado e persistencia.
5. WHEN a regra de CPF for integrada THEN o voting service SHALL depender de uma interface/facade, nao de uma implementacao concreta.

**Independent Test**: Simular respostas do client fake para CPF invalido, `UNABLE_TO_VOTE` e `ABLE_TO_VOTE`.

### P3: Performance bonus

**User Story**: Como avaliador, quero que a solucao tenha caminho simples para suportar alto volume de votos.

**Why P3**: Performance e bonus; o MVP deve apenas evitar escolhas que prejudiquem evolucao.

**Acceptance Criteria**:

1. WHEN houver muitos votos THEN as consultas de resultado SHALL usar contagem no banco em vez de carregar todos os votos em memoria.
2. WHEN o schema for criado THEN o sistema SHALL incluir restricao unica para voto por pauta e associado.
3. WHEN a implementacao evoluir para performance THEN o plano SHALL considerar indices em `agenda_id`, `associate_id` e `choice`.

**Independent Test**: Validar SQL gerado/consultas de contagem e restricoes de unicidade.

## API Contracts

### CreateAgendaRequest

```json
{
  "title": "Aprovar prestacao de contas",
  "description": "Votacao da prestacao de contas anual"
}
```

### OpenSessionRequest

```json
{
  "durationMinutes": 5
}
```

`durationMinutes` e opcional. Quando ausente, usar 1 minuto.

### CreateVoteRequest

```json
{
  "associateId": "associate-123",
  "cpf": "12345678901",
  "choice": "SIM"
}
```

### ResultResponse

```json
{
  "agendaId": 1,
  "yesVotes": 10,
  "noVotes": 3,
  "totalVotes": 13,
  "result": "APROVADO"
}
```

### ErrorResponse

```json
{
  "timestamp": "2026-04-24T19:30:00-03:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Titulo da pauta e obrigatorio",
  "path": "/api/v1/agendas"
}
```

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| VOTE-01 | Criar pauta | Design | Pending |
| VOTE-02 | Consultar pauta | Design | Pending |
| VOTE-03 | Abrir sessao com duracao informada | Design | Pending |
| VOTE-04 | Abrir sessao com duracao default | Design | Pending |
| VOTE-05 | Bloquear sessao para pauta inexistente | Design | Pending |
| VOTE-06 | Bloquear sessao ativa duplicada | Design | Pending |
| VOTE-07 | Registrar voto valido | Design | Pending |
| VOTE-08 | Bloquear voto invalido | Design | Pending |
| VOTE-09 | Bloquear voto sem sessao aberta ou expirada | Design | Pending |
| VOTE-10 | Bloquear voto duplicado por associado e pauta | Design | Pending |
| VOTE-11 | Consultar resultado | Design | Pending |
| VOTE-12 | Persistir dados em PostgreSQL | Design | Pending |
| VOTE-13 | Padronizar erros JSON | Design | Pending |
| VOTE-14 | Registrar logs relevantes | Design | Pending |
| VOTE-15 | Documentar API com OpenAPI/Swagger | Design | Pending |
| VOTE-16 | Cobrir fluxos com JUnit e MockMvc | Tasks | Pending |
| VOTE-17 | Executar com Docker Compose | Tasks | Pending |
| VOTE-18 | Validar CPF invalido via fake client | Tasks | Pending |
| VOTE-19 | Bloquear CPF valido com status `UNABLE_TO_VOTE` | Tasks | Pending |
| VOTE-20 | Permitir CPF valido com status `ABLE_TO_VOTE` | Tasks | Pending |
| VOTE-21 | Manter CPF client atras de interface/facade | Design | Pending |
| VOTE-22 | Planejar bonus performance | Tasks | Deferred |

**Coverage**: 22 total, 17 mapeados para MVP, 4 mapeados para CPF bonus, 1 diferido como performance bonus.

## Success Criteria

- Todos os endpoints P1 funcionam sob `/api/v1`.
- Dados persistem apos restart da aplicacao quando executada com PostgreSQL.
- Votos duplicados sao bloqueados por regra de banco e regra de servico.
- Sessoes respeitam duracao configurada ou default de 1 minuto.
- Erros seguem formato JSON consistente.
- Swagger UI expoe todos os endpoints publicos.
- Testes JUnit/MockMvc cobrem os cenarios MVP e os cenarios de CPF invalido, `UNABLE_TO_VOTE` e `ABLE_TO_VOTE`.
