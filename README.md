# Desafio Votacao

API REST JSON para gerenciamento de pautas, sessoes de votacao e votos de associados em cooperativas.

Implementacao simples com Java 21, Spring Boot, Gradle, PostgreSQL, Docker Compose, Lombok, testes automatizados com JUnit/MockMvc e documentacao OpenAPI/Swagger.

## Documentacao de planejamento

- [.specs/PROJECT.md](.specs/PROJECT.md): resumo de alto nivel do projeto.
- [.specs/STATE.md](.specs/STATE.md): decisoes, riscos e proximos passos.
- [.specs/voting-api/PRD.md](.specs/voting-api/PRD.md): contexto de produto e requisitos originais.
- [.specs/voting-api/SPEC.md](.specs/voting-api/SPEC.md): especificacao funcional rastreavel.
- [.specs/voting-api/DESIGN.md](.specs/voting-api/DESIGN.md): desenho tecnico da solucao.
- [.specs/voting-api/TASKS.md](.specs/voting-api/TASKS.md): plano de tarefas e matriz de validacao da implementacao.

## API v1

Todos os endpoints sao versionados com o prefixo `/api/v1`.

| Metodo | Endpoint | Descricao |
| --- | --- | --- |
| `POST` | `/api/v1/agendas` | Criar uma pauta |
| `GET` | `/api/v1/agendas/{agendaId}` | Consultar uma pauta |
| `POST` | `/api/v1/agendas/{agendaId}/sessions` | Abrir uma sessao de votacao |
| `POST` | `/api/v1/agendas/{agendaId}/votes` | Registrar voto de associado |
| `GET` | `/api/v1/agendas/{agendaId}/result` | Consultar resultado da pauta |

## Exemplos de uso

Criar pauta:

```bash
curl -i -X POST http://localhost:8080/api/v1/agendas \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Aprovar prestacao de contas",
    "description": "Votacao da prestacao de contas anual"
  }'
```

Abrir sessao com duracao informada:

```bash
curl -i -X POST http://localhost:8080/api/v1/agendas/1/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "durationMinutes": 5
  }'
```

`durationMinutes` e uma duracao em minutos. Nao envie timestamp ou data nesse campo.
O backend calcula `startsAt` e `endsAt` automaticamente e retorna esses campos na resposta.

Abrir sessao com duracao default de 1 minuto:

```bash
curl -i -X POST http://localhost:8080/api/v1/agendas/1/sessions \
  -H "Content-Type: application/json" \
  -d '{}'
```

Registrar voto:

```bash
curl -i -X POST http://localhost:8080/api/v1/agendas/1/votes \
  -H "Content-Type: application/json" \
  -d '{
    "associateId": "associate-123",
    "cpf": "12345678901",
    "choice": "SIM"
  }'
```

CPFs usados pelo client fake:

- `12345678901`: CPF valido e apto a votar.
- `12345678900`: CPF valido, mas sem permissao para votar.
- `123`: CPF invalido.

Consultar resultado:

```bash
curl -i http://localhost:8080/api/v1/agendas/1/result
```

## Respostas de erro

Erros retornam JSON consistente:

```json
{
  "timestamp": "2026-04-24T19:30:00-03:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Sessao de votacao encerrada",
  "path": "/api/v1/agendas/1/votes"
}
```

O campo `timestamp` aparece apenas em respostas de erro. Ele nao deve ser enviado em requests.

## Como executar com Docker

Pre-requisitos:

- Docker
- Docker Compose

Subir aplicacao e banco PostgreSQL:

```bash
docker compose up --build
```

A aplicacao fica disponivel em:

- API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Se o Swagger UI exibir `No operations defined in spec!` ou o titulo `OpenAPI definition`,
pare qualquer container antigo e recrie a aplicacao:

```bash
docker compose down
docker compose up --build --force-recreate
```

Parar os containers:

```bash
docker compose down
```

Remover tambem os dados persistidos do PostgreSQL local:

```bash
docker compose down -v
```

## Persistencia

No Docker Compose, a aplicacao usa PostgreSQL no servico `postgres`, com banco `desafio_votacao`, usuario `desafio` e senha `desafio`.

Pautas, sessoes e votos sao persistidos no volume nomeado `postgres-data`, entao os dados continuam disponiveis apos `docker compose stop` ou restart dos containers.

Para apagar os dados locais, execute:

```bash
docker compose down -v
```

## Performance

O resultado da votacao usa contagens no banco por `agenda_id` e `choice`, sem carregar votos em memoria. A tabela `votes` possui:

- restricao unica em `(agenda_id, associate_id)` para bloquear votos duplicados;
- indice em `agenda_id`;
- indice em `(agenda_id, choice)` para consultas de resultado.

Nao ha cache, mensageria ou processamento assincrono no MVP. Essas opcoes devem ser consideradas apenas com medicao real de carga.

## Testes

A implementacao inclui testes automatizados com JUnit e MockMvc para os fluxos principais:

- criar pauta;
- abrir sessao com duracao informada;
- abrir sessao com duracao default;
- registrar votos `SIM` e `NAO`;
- bloquear voto duplicado;
- bloquear voto sem sessao aberta ou com sessao expirada;
- consultar resultado;
- validar formato de erros;
- validar CPF fake invalido, sem permissao e apto a votar.

Rodar os testes:

```bash
./gradlew test
```
