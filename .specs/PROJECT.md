# Project - Sistema de Votacao para Cooperativas

## Summary

API REST JSON para cooperativas criarem pautas, abrirem sessoes de votacao, registrarem votos de associados e consultarem resultados de forma persistente.

## Technical Direction

- Java 21, Spring Boot e Gradle.
- PostgreSQL como banco persistente.
- Docker Compose para execucao local da aplicacao e banco.
- API versionada em `/api/v1`.
- OpenAPI/Swagger para documentacao.
- JUnit e MockMvc para testes automatizados.

## Current Scope

- MVP: pautas, sessoes, votos unicos por associado e resultado.
- Bonus em escopo: client/facade fake de CPF, implementado depois do MVP.
- Deferred: performance hardening alem de consultas/indices simples.
