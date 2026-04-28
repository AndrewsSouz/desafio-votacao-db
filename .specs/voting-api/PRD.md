# PRD — Sistema de Votação para Cooperativas

## 1. Visão Geral

Este projeto tem como objetivo desenvolver uma API REST para gerenciamento de sessões de votação em cooperativas, permitindo que associados votem em pautas e que os resultados sejam contabilizados de forma consistente, confiável e persistente.

A solução será consumida por um aplicativo mobile, responsável pela interface com o usuário.

---

## 2. Problema

Atualmente, processos de votação em cooperativas podem ser manuais, pouco escaláveis ou não centralizados, dificultando:

* A participação dos associados
* A confiabilidade dos resultados
* A rastreabilidade das decisões

---

## 3. Objetivos

* Permitir o cadastro de pautas para votação
* Permitir abertura de sessões de votação com tempo definido
* Permitir que associados votem em pautas
* Garantir que cada associado vote apenas uma vez por pauta
* Encerrar automaticamente sessões após o tempo definido
* Contabilizar votos e fornecer resultado final
* Garantir persistência dos dados mesmo após reinício da aplicação

---

## 4. Fora de Escopo

* Autenticação e autorização de usuários
* Interface mobile (cliente)
* Integrações reais com sistemas externos (apenas simulação no bônus)

---

## 5. Regras de Negócio

### 5.1 Pauta

* Uma pauta pode ser cadastrada com título e descrição
* Uma pauta pode ter apenas uma sessão ativa por vez

### 5.2 Sessão de Votação

* Pode ser aberta para uma pauta existente
* Deve ter duração definida pelo usuário ou default de 1 minuto
* Após o tempo, a sessão deve ser automaticamente encerrada
* Não deve permitir votos após encerramento

### 5.3 Voto

* Tipos permitidos: `SIM` ou `NAO`
* Cada associado é identificado por um ID único
* Um associado pode votar apenas uma vez por pauta
* Votos devem ser rejeitados se:

  * A sessão estiver encerrada
  * O associado já tiver votado

### 5.4 Resultado

* Deve retornar:

  * Total de votos "SIM"
  * Total de votos "NAO"
  * Resultado final (aprovado/reprovado)

---

## 6. Casos de Uso

### UC1 — Criar pauta

Usuário cria uma nova pauta para votação

### UC2 — Abrir sessão

Usuário abre uma sessão para uma pauta existente

### UC3 — Votar

Associado envia voto para uma pauta

### UC4 — Consultar resultado

Usuário consulta resultado da votação

---

## 7. Requisitos Funcionais

* RF01: Criar pauta
* RF02: Abrir sessão de votação
* RF03: Receber votos
* RF04: Garantir voto único por associado
* RF05: Encerrar sessão automaticamente
* RF06: Contabilizar votos
* RF07: Expor resultado da votação
* RF08: Persistir dados

---

## 8. Requisitos Não Funcionais

* RNF01: API REST em JSON
* RNF02: Baixa complexidade (evitar overengineering)
* RNF03: Código organizado, legível e com baixo boilerplate
* RNF04: Tratamento de erros consistente
* RNF05: Logs de execução
* RNF06: Testes automatizados
* RNF07: Documentação da API

---

## 9. Bônus

### 9.1 Integração com CPF

* Criar client fake que valida CPF
* Retornar:

  * `ABLE_TO_VOTE`
  * `UNABLE_TO_VOTE`

### 9.2 Performance

* Suportar grande volume de votos
* Avaliar uso de índices e otimizações

### 9.3 Versionamento

* Definir estratégia de versionamento da API (ex: `/v1`)

---

## 10. Critérios de Aceite

* Todos os endpoints funcionam conforme esperado
* Regras de negócio são respeitadas
* Dados persistem após restart
* Votos duplicados são bloqueados
* Sessões respeitam tempo de duração
* Código é claro e bem estruturado

---

## 11. Observações Técnicas

* Backend em Java com Spring Boot
* Banco relacional recomendado
* Uso de JPA para persistência
* API documentada via Swagger/OpenAPI

---

## 12. Riscos

* Concorrência em votos simultâneos
* Controle de tempo de sessão
* Consistência de dados

---
