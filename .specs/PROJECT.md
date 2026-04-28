# Project - Sistema de Votacao para Cooperativas

## Summary

API REST JSON para cooperativas criarem pautas, abrirem sessoes de votacao, registrarem votos de associados e consultarem resultados de forma persistente.

## Technical Direction

- Java 21, Spring Boot e Gradle.
- PostgreSQL como banco persistente.
- Docker Compose para execucao local da aplicacao e banco.
- Lombok para reduzir boilerplate em entidades, injecao de dependencias e loggers.
- API versionada em `/api/v1`.
- OpenAPI/Swagger para documentacao.
- JUnit e MockMvc para testes automatizados.

## Current Scope

- MVP concluido: pautas, sessoes, votos unicos por associado e resultado.
- Bonus CPF concluido: client/facade fake integrado ao fluxo de voto.
- Performance hardening concluido no nivel do desafio: contagens no banco, indices e teste de alto volume no repositorio.
