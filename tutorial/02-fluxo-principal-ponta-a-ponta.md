# 02 — Fluxo principal ponta a ponta

No [capítulo anterior](01-setup-e-arquitetura.md), você colocou a aplicação para rodar, conheceu as camadas (`web`, `service`, `persistence`, `domain`) e entendeu onde cada decisão mora no código. Agora vamos percorrer o **método completo de trabalho das skills do Matt Pocock**, da ideia inicial até a entrega revisada.

Para não ficar na teoria, este capítulo acompanha um **estudo de caso vivo** já executado e versionado neste repositório: a feature **Reserva Temporária de Ingressos com Expiração e Controle de Concorrência**. Cada etapa mostra a skill usada, o prompt exato no OpenCode, o que observar nas respostas do agente, os arquivos reais produzidos em [`docs/`](../docs/agents/issue-tracker.md) e [`app/`](../app/src/main/java/br/dev/eventos/service/ReservaService.java), além de como adaptar o passo caso o seu projeto use **GitHub Issues e PRs via `gh` CLI**.

Neste capítulo:

1. Visão geral do fluxo e o estudo de caso vivo.
2. Etapa 0 — Configurar o repositório (`setup-matt-pocock-skills`).
3. Etapa 1 — Refinar o design e registrar decisões (`grill-with-docs`, `grill-me`, `domain-modeling` e quando usar `wayfinder`).
4. Etapa 2 — Sintetizar a conversa em especificação (`to-spec`).
5. Etapa 3 — Fatiar em tickets tracer-bullet (`to-tickets`).
6. Etapa 4 — Implementar cada fatia com TDD (`implement`, `tdd` e `implement-spec`).
7. Etapa 5 — Revisar em dois eixos (`code-review`).
8. Etapa 6 — Preparar o PR e conduzir a retrospectiva (`pr` e `retro`).
9. Verificação final e ponte para o Capítulo 03.

---

## 1. Visão geral do fluxo e o estudo de caso vivo

As skills formam um funil que transforma uma intenção vaga em código verificado por testes, sem pular diretamente para o editor:

```mermaid
flowchart LR
    S0["0. setup-matt-pocock-skills"] --> S1["1. grill-with-docs / wayfinder"]
    S1 --> S2["2. to-spec"]
    S2 --> S3["3. to-tickets"]
    S3 --> S4["4. implement + tdd"]
    S4 --> S5["5. code-review"]
    S5 --> S6["6. pr + retro"]
```

### O estudo de caso: Reserva Temporária de Ingressos

Antes desta feature, a Plataforma de Eventos e Ingressos apenas criava eventos, criava lotes e expunha `available_quantity`. Para impedir que dois compradores recebam a promessa do mesmo ingresso (overselling) antes de um futuro checkout, a feature entregou:

- reserva temporária com decremento atômico de disponibilidade (`POST /api/batches/{batchId}/reservations`);
- consulta com expiração preguiçosa (`GET /api/reservations/{id}`);
- cancelamento idempotente com devolução ao lote (`DELETE /api/reservations/{id}`);
- varredura idempotente de reservas vencidas (`ReservaService.expirarVencidas()`);
- prova de concorrência com 20 threads virtuais disputando 5 ingressos (`ReservaConcorrenciaTest`).

Você não precisa reescrever essa feature agora: o código e os documentos dela já estão no disco para você inspecionar como cada skill se materializa na prática.

> [!NOTE]
> No OpenCode, skills marcadas com `disable-model-invocation: true` são invocadas explicitamente por você — via slash command (ex.: `/to-spec`) ou mencionando o ID com `@` (ex.: `@to-spec`), conforme explicado na [visão geral](00-visao-geral.md). Skills `model-invoked` entram na lista que o modelo consulta e carrega automaticamente quando o contexto pede.

---

## 2. Etapa 0 — Configurar o repositório (`setup-matt-pocock-skills`)

1. **Objetivo da etapa:** declarar uma única vez onde vivem specs, tickets e decisões arquiteturais deste repositório, evitando que cada sessão invente caminhos diferentes.
2. **Skill invocada:** [`setup-matt-pocock-skills`](../mattpocock-skills-ptbr/setup-matt-pocock-skills/SKILL.md) — **user-invoked** (`/setup-matt-pocock-skills`).
3. **Prompt para o OpenCode:**

```text
/setup-matt-pocock-skills

Quero configurar este repositório no modo Markdown local (local-first), usando `docs/` para specs, tickets e decisões arquiteturais. Não precisamos da skill triage por enquanto.
```

4. **O que observar na resposta e nas decisões do agente:**
   - A skill explora o repositório antes de propor qualquer arquivo (verifica `git remote -v`, `AGENTS.md`, `CLAUDE.md`, `GLOSSARY.md`, `docs/agents/`).
   - No modo local-first, ela registra a convenção em `docs/agents/issue-tracker.md` e explica o formato obrigatório dos tickets (`Status`, `Blocked by`, `Parent`, `Acceptance criteria`).
   - Repare em uma decisão explícita deste monorepo documentada no próprio arquivo: as decisões arquiteturais (ADRs) ficam em `docs/decisions/` em vez do `docs/adr/` genérico descrito em [`ADR-FORMAT.md`](../mattpocock-skills-ptbr/domain-modeling/ADR-FORMAT.md).
5. **Arquivos reais resultantes:**
   - [issue-tracker.md](../docs/agents/issue-tracker.md)
   - [setup-matt-pocock-skills/SKILL.md](../mattpocock-skills-ptbr/setup-matt-pocock-skills/SKILL.md)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - Se você rodar `/setup-matt-pocock-skills` em um projeto conectado ao GitHub, escolha a opção **GitHub** na Seção A. O arquivo gerado passa a seguir o template [issue-tracker-github.md](../mattpocock-skills-ptbr/setup-matt-pocock-skills/issue-tracker-github.md), instruindo todas as skills posteriores a ler e publicar via `gh issue create`, `gh issue view`, `gh issue list` e `gh issue edit`.

---

## 3. Etapa 1 — Refinar o design e registrar decisões (`grill-with-docs`, `grill-me`, `domain-modeling` e `wayfinder`)

1. **Objetivo da etapa:** eliminar ambiguidades antes de escrever uma linha de spec ou código, validar invariantes de domínio e registrar decisões difíceis de reverter como ADR.
2. **Skills invocadas:**
   - [`grill-with-docs`](../mattpocock-skills-ptbr/grill-with-docs/SKILL.md) — **user-invoked** (`/grill-with-docs`), que aciona em conjunto [`grilling`](../mattpocock-skills-ptbr/grilling/SKILL.md) (**model-invoked**) e [`domain-modeling`](../mattpocock-skills-ptbr/domain-modeling/SKILL.md) (**model-invoked**).
   - Alternativa enxuta quando não há necessidade de ADR/glossário: [`grill-me`](../mattpocock-skills-ptbr/grill-me/SKILL.md) — **user-invoked** (`/grill-me`), que aciona apenas `grilling`.
   - Alternativa para ideias grandes demais (com "névoa de guerra", além de uma única sessão): [`wayfinder`](../mattpocock-skills-ptbr/wayfinder/SKILL.md) — **user-invoked** (`/wayfinder`). Em vez de fechar tudo de uma vez, ela cria um mapa (`wayfinder:map`) com tickets de decisão (`research`, `prototype`, `grilling`, `task`) e resolve **um ticket por sessão**.
3. **Prompt para o OpenCode:**

```text
/grill-with-docs

Quero adicionar reservas temporárias de ingressos aos lotes da Plataforma de Eventos e Ingressos. O usuário precisa segurar ingressos por alguns minutos antes de um futuro checkout, sem risco de overselling sob concorrência, e com devolução ao lote quando cancelar ou expirar. Me entreviste rodada por rodada até chegarmos a um design fechado.
```

4. **O que observar na resposta e nas decisões do agente:**
   - **Entrevista por fronteira em rodadas (`❓ Q1`, `➡️` resposta recomendada):** o agente não despeja 20 perguntas de uma vez nem decide por você; ele investiga os fatos da codebase sozinho (como o schema `V1` e `available_quantity` em `Lote`) e traz apenas as **decisões de negócio e arquitetura** que dependem de você.
   - **Critério estrito de ADR (`domain-modeling`):** a skill só propõe um ADR quando a escolha é difícil de reverter, surpreendente sem contexto e fruto de trade-off real. No nosso estudo de caso, quatro decisões cristalizaram em `01-reserva-ingressos.md`:
     - **`UPDATE` condicional vs `SELECT ... FOR UPDATE`:** `UPDATE ticket_batches SET available_quantity = available_quantity - :quantity WHERE id = :batchId AND available_quantity >= :quantity` em vez de lock pessimista (que mantém a linha travada durante toda a transação e convida a deadlocks), fila serializada por lote ou débito apenas no checkout. Zero linhas afetadas viram `409 Conflict`.
     - **Janela configurável + `Clock` injetável:** `app.reservas.expiracao` em `application.properties` (`10m`, com fallback `PT10M` em `ReservaService`) e um bean `Clock` em `EventosApplication` para testar vencimento sem `Thread.sleep`.
     - **Transição condicional de status:** `UPDATE Reserva r SET r.status = :novo WHERE r.id = :id AND r.status = :atual` (`alterarStatusSeAtual`) garante que cancelamento e expiração concorrentes nunca devolvam a mesma quantidade duas vezes.
     - **Desvio deliberado de HTTP-safety no `GET`:** `GET /api/reservations/{id}` executa expiração preguiçosa e grava no banco quando encontra uma reserva `ACTIVE` vencida (`expiresAt <= agora`), antes de responder `410 Gone`. Sem essa anotação no ADR, um revisor futuro tentaria "corrigir" o `GET` tornando-o somente leitura e quebraria CA-10 e CA-14.
5. **Arquivos reais resultantes:**
   - [01-reserva-ingressos.md (ADR)](../docs/decisions/01-reserva-ingressos.md)
   - [application.properties](../app/src/main/resources/application.properties)
   - [EventosApplication.java](../app/src/main/java/br/dev/eventos/EventosApplication.java)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - O ADR continua sendo um arquivo Markdown versionado no repositório (`docs/decisions/` ou `docs/adr/`), pois precisa viajar junto do código no Git. Já no caso de usar `/wayfinder`, o mapa e os tickets de decisão são criados como GitHub Issues (`gh issue create --label wayfinder:map` e sub-issues `wayfinder:<type>`), reivindicados com `gh issue edit <n> --add-assignee @me` e consultados pela fronteira via `gh api`.

---

## 4. Etapa 2 — Sintetizar a conversa em especificação (`to-spec`)

1. **Objetivo da etapa:** consolidar tudo o que foi decidido na entrevista em uma especificação testável, definindo o contrato HTTP, as invariantes, o que fica fora de escopo e as **seams** (fronteiras públicas) de teste.
2. **Skill invocada:** [`to-spec`](../mattpocock-skills-ptbr/to-spec/SKILL.md) — **user-invoked** (`/to-spec`).
3. **Prompt para o OpenCode:**

```text
/to-spec

Transforme o design que fechamos para a Reserva Temporária de Ingressos em uma spec completa e publique no nosso issue tracker local (`docs/specs/`). Antes de publicar, confirme comigo as seams de teste propostas.
```

4. **O que observar na resposta e nas decisões do agente:**
   - **Sem nova entrevista:** `to-spec` sintetiza o contexto existente; a única checagem com você é confirmar as **seams** de teste antes de publicar.
   - **Seam mais alta possível:** a spec define `MockMvc` sobre a API HTTP como seam principal (exercitando controller, Bean Validation, transações reais do serviço, Flyway e H2 sem `@Transactional` na classe de teste), complementada por `ReservaTest` para invariantes de domínio sem Spring.
   - **Contrato completo em `01-reserva-ingressos.md`:**
     - fluxos de `POST /api/batches/{batchId}/reservations` (`201`, `400`, `404`, `409`), `GET /api/reservations/{id}` (`200`, `404`, `410`) e `DELETE /api/reservations/{id}` (`204`, `404`, `409`, `410`);
     - envelope `ProblemDetail` (RFC 9457) com `type` (`validation-error`, `resource-not-found`, `reservation-conflict`, `reservation-expired`);
     - semântica inclusiva do vencimento (`expiresAt <= agora`) e invariante `available_quantity + Σ quantity(reservas ACTIVE) = total_quantity`;
     - **20 critérios de aceite verificáveis** (`CA-01` a `CA-20`), tabela de rastreabilidade e lista explícita de **Fora de escopo** (checkout/confirmação HTTP, `@Scheduled`, janela `saleStart`/`saleEnd`, autenticação, reserva multi-lote).
   - **Sem caminhos de arquivo ou snippets soltos:** a spec descreve contratos e invariantes, não nomes de classes internas que envelhecem rápido.
5. **Arquivos reais resultantes:**
   - [01-reserva-ingressos.md (Spec)](../docs/specs/01-reserva-ingressos.md)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - No modo GitHub, `/to-spec` publica a spec como uma GitHub Issue via `gh issue create --title "..." --body "..."` (usando heredoc) e aplica a label `ready-for-agent`.

---

## 5. Etapa 3 — Fatiar em tickets tracer-bullet (`to-tickets`)

1. **Objetivo da etapa:** quebrar a spec em fatias verticais pequenas e independentemente verificáveis ("tracer bullets"), declarando dependências explícitas na linha `Blocked by:`.
2. **Skill invocada:** [`to-tickets`](../mattpocock-skills-ptbr/to-tickets/SKILL.md) — **user-invoked** (`/to-tickets`).
3. **Prompt para o OpenCode:**

```text
/to-tickets docs/specs/01-reserva-ingressos.md

Fatie esta spec em tickets tracer-bullet verticais e me apresente a lista com `Blocked by` antes de publicar em `docs/tickets/`.
```

4. **O que observar na resposta e nas decisões do agente:**
   - **Fatias verticais, nunca horizontais:** você não vê um ticket "criar migration", outro "criar repositórios" e outro "criar controller". Cada ticket entrega um comportamento observável ponta a ponta, atravessando banco, domínio, serviço, HTTP e testes.
   - **Negociação da granularidade:** antes de gravar os arquivos, o agente apresenta a lista proposta e pergunta se a granularidade e as arestas bloqueadoras estão certas.
   - **Grafo de fronteira (`Blocked by`):** na feature real, a divisão gerou 4 tickets com uma raiz e três fatias desbloqueadas em paralelo após ela:

```mermaid
flowchart TD
    T1["001: Disponibilidade e reserva (CA-01 a CA-07)"] --> T2["002: Consulta e cancelamento (CA-08 a CA-14)"]
    T1 --> T3["003: Expiração de reservas (CA-15 a CA-17)"]
    T1 --> T4["004: Teste de concorrência (CA-18 a CA-20)"]
```

   - Repare no campo exato `**Blocked by:**` exigido por [`issue-tracker.md`](../docs/agents/issue-tracker.md): o `001` traz `None (can start immediately)` e os tickets `002`, `003` e `004` apontam para `001-disponibilidade-e-reserva`.
5. **Arquivos reais resultantes:**
   - [001-disponibilidade-e-reserva.md](../docs/tickets/001-disponibilidade-e-reserva.md)
   - [002-consulta-e-cancelamento.md](../docs/tickets/002-consulta-e-cancelamento.md)
   - [003-expiracao-de-reservas.md](../docs/tickets/003-expiracao-de-reservas.md)
   - [004-teste-de-concorrencia.md](../docs/tickets/004-teste-de-concorrencia.md)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - Em um projeto no GitHub, `/to-tickets` cria os bloqueadores primeiro para obter os números reais de issue e depois cria ou edita os filhos com `--parent <spec-issue>` e `--blocked-by <n>` (ou os endpoints de `sub_issues` e `dependencies/blocked_by` documentados em [issue-tracker-github.md](../mattpocock-skills-ptbr/setup-matt-pocock-skills/issue-tracker-github.md)), aplicando a label `ready-for-agent`.

---

## 6. Etapa 4 — Implementar cada fatia com TDD (`implement`, `tdd` e `implement-spec`)

1. **Objetivo da etapa:** implementar os tickets respeitando o grafo de dependências, sempre com o ciclo **red → green** sobre as seams pré-acordadas e sem mocks internos.
2. **Skills invocadas:**
   - [`implement`](../mattpocock-skills-ptbr/implement/SKILL.md) — **user-invoked** (`/implement`), ideal para executar um ticket por vez na branch atual com controle total de cada ciclo.
   - [`tdd`](../mattpocock-skills-ptbr/tdd/SKILL.md) — **model-invoked**, chamada automaticamente dentro de `implement` e `implement-spec` (e apoiada por [`tests.md`](../mattpocock-skills-ptbr/tdd/tests.md) e [`mocking.md`](../mattpocock-skills-ptbr/tdd/mocking.md)).
   - Alternativa paralela para rodar uma spec inteira: [`implement-spec`](../mattpocock-skills-ptbr/implement-spec/SKILL.md) — **user-invoked** (`/implement-spec`). Ela cria uma *integration branch*, dispara um subagente implementador em worktree isolado para cada ticket desbloqueado da fronteira (por exemplo `002`, `003` e `004` ao mesmo tempo após o merge do `001`), faz merge na *integration branch* e aciona `code-review` ao final.
3. **Prompts para o OpenCode:**

Para conduzir ticket a ticket com `/implement`:

```text
/implement docs/tickets/001-disponibilidade-e-reserva.md

Implemente este ticket usando TDD nas seams combinadas (`ReservaTest` para invariantes de domínio e `ReservaApiIntegrationTest` via `MockMvc` para o contrato HTTP e transacional). Marque o ticket como `In Progress` ao começar e `Done` ao verificar todos os CAs.
```

E, para os tickets seguintes desbloqueados pelo `001`, basta repetir `/implement` apontando para `002-consulta-e-cancelamento.md`, `003-expiracao-de-reservas.md` e `004-teste-de-concorrencia.md` — ou, se quiser delegar toda a spec de uma vez em subagentes paralelos:

```text
/implement-spec docs/specs/01-reserva-ingressos.md
```

4. **O que observar na resposta e nas decisões do agente (ticket a ticket):**

   - **Regras da skill `tdd` na prática:**
     - **Um slice por vez, red antes do green:** o agente escreve um teste que falha (por exemplo `criaReservaCom201LocationECorpoCompleto`), vê falhar e escreve apenas o código mínimo para passar, sem antecipar os outros tickets.
     - **Sem mock de colaboradores internos:** conforme [`mocking.md`](../mattpocock-skills-ptbr/tdd/mocking.md), `ReservaService`, `ReservaRepository` e `LoteRepository` são reais contra o H2 em memória. O único ponto substituído na fronteira do sistema é o **tempo**, via [`MutableClock`](../app/src/test/java/br/dev/eventos/support/MutableClock.java) injetado como `@Primary` em [`ReservaApiIntegrationTest`](../app/src/test/java/br/dev/eventos/web/ReservaApiIntegrationTest.java).
     - **Sem `@Transactional` na classe de teste:** cada `mockMvc.perform(...)` atravessa o `@Transactional` real do `ReservaService` e confirma no H2, com limpeza explícita em `@BeforeEach`/`@AfterEach` (reservas → lotes → eventos).

   - **Ticket 001 — Disponibilidade e reserva (`CA-01` a `CA-07`):**
     - Schema: [`V2__create_reservations.sql`](../app/src/main/resources/db/migration/V2__create_reservations.sql) cria `reservations` com constraints de integridade (`quantity > 0`, `status IN ('ACTIVE', 'CONFIRMED', 'CANCELLED', 'EXPIRED')`, `expires_at > created_at`) e índices em `batch_id`, `status` e `expires_at`, compatíveis com `spring.jpa.hibernate.ddl-auto=validate`.
     - Domínio: [`Reserva.java`](../app/src/main/java/br/dev/eventos/domain/Reserva.java) concentra as invariantes na fábrica `Reserva.criar(...)` (acumulando `ValidationError`), implementa `confirmar()`, `cancelar()`, `expirar()` e `estaExpirada(LocalDateTime agora)`, usando [`ReservaStatus`](../app/src/main/java/br/dev/eventos/domain/ReservaStatus.java), [`ReservationConflictException`](../app/src/main/java/br/dev/eventos/domain/ReservationConflictException.java) e [`ReservaExpiredException`](../app/src/main/java/br/dev/eventos/domain/ReservaExpiredException.java) — tudo verificado sem Spring em [`ReservaTest`](../app/src/test/java/br/dev/eventos/domain/ReservaTest.java).
     - Persistência e serviço: [`LoteRepository.decrementarDisponibilidade`](../app/src/main/java/br/dev/eventos/persistence/LoteRepository.java) executa o `UPDATE` condicional nativo com `@Modifying(flushAutomatically = true)`; [`ReservaService.criar`](../app/src/main/java/br/dev/eventos/service/ReservaService.java) lê `@Value("${app.reservas.expiracao:PT10M}")` (`10m` em [`application.properties`](../app/src/main/resources/application.properties)) e calcula `expiresAt` com `Clock`.
     - Web e erros: [`ReservaController.criar`](../app/src/main/java/br/dev/eventos/web/ReservaController.java), [`ReservaRequest`](../app/src/main/java/br/dev/eventos/web/dto/ReservaRequest.java), [`ReservaResponse`](../app/src/main/java/br/dev/eventos/web/dto/ReservaResponse.java) e [`ApiExceptionHandler`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java) mapeiam `409` (`https://errors.eventos.dev/reservation-conflict`) e `410` (`https://errors.eventos.dev/reservation-expired`).

   - **Ticket 002 — Consulta e cancelamento (`CA-08` a `CA-14`):**
     - `GET /api/reservations/{id}` e `DELETE /api/reservations/{id}` em [`ReservaController`](../app/src/main/java/br/dev/eventos/web/ReservaController.java).
     - **Detalhe crítico de transação (`noRollbackFor`):** tanto `ReservaService.consultar` quanto `ReservaService.cancelar` usam `@Transactional(noRollbackFor = ReservaExpiredException.class)`. Sem isso, o Spring faria rollback da transição `ACTIVE → EXPIRED` e da devolução de ingressos ao lançar `ReservaExpiredException` para retornar HTTP `410`.
     - **Corrida no `consultar`:** se a reserva está vencida, `consultar` chama `expirar(reserva)`, que tenta `alterarStatusSeAtual(id, ACTIVE, EXPIRED)` em [`ReservaRepository`](../app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java). Como a query tem `@Modifying(flushAutomatically = true, clearAutomatically = true)`, se `alteradas == 0` (outra requisição cancelou ou confirmou milissegundos antes), `consultar` recarrega o banco com `buscar(id)` e responde `200` para `CANCELLED`/`CONFIRMED` ou `410` para `EXPIRED`.
     - **Corrida e idempotência no `cancelar`:** `cancelar` responde `204` se já estiver `CANCELLED` (sem estornar de novo), `409` se `CONFIRMED`, `410` se expirada, e resolve eventuais corridas em `cancelarAtiva` via `resolverCorrida`.

   - **Ticket 003 — Expiração de reservas (`CA-15` a `CA-17`):**
     - [`ReservaRepository.findVencidas`](../app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java) projeta apenas `id`, `loteId` e `quantity` (`ReservaVencida`) para não depender de proxies *detached* após o `clearAutomatically = true`.
     - [`ReservaService.expirarVencidas`](../app/src/main/java/br/dev/eventos/service/ReservaService.java) aplica `alterarStatusSeAtual(..., ACTIVE, EXPIRED)` para cada item e só chama `loteRepository.devolverDisponibilidade(...)` quando `alteradas == 1`. Repetir a varredura devolve `0` e não toca em `CANCELLED` nem `CONFIRMED`.

   - **Ticket 004 — Teste de concorrência (`CA-18` a `CA-20`):**
     - [`ReservaConcorrenciaTest`](../app/src/test/java/br/dev/eventos/web/ReservaConcorrenciaTest.java) cria um lote com `INGRESSOS = 5` e dispara `TENTATIVAS = 20` requisições simultâneas com `Executors.newVirtualThreadPerTaskExecutor()`, combinando com `spring.threads.virtual.enabled=true` em `application.properties`.
     - Dois `CountDownLatch` (`prontas` e `largada`) alinham todas as 20 threads na linha de partida sem usar `Thread.sleep`. Asserção final: exatamente 5 respostas `201`, 15 respostas `409`, `availableQuantity == 0` (nunca negativa) e soma das reservas `ACTIVE` igual a `5`.

5. **Arquivos reais resultantes:**
   - Banco e config: [V2__create_reservations.sql](../app/src/main/resources/db/migration/V2__create_reservations.sql), [application.properties](../app/src/main/resources/application.properties)
   - Domínio: [Reserva.java](../app/src/main/java/br/dev/eventos/domain/Reserva.java), [ReservaStatus.java](../app/src/main/java/br/dev/eventos/domain/ReservaStatus.java), [ReservationConflictException.java](../app/src/main/java/br/dev/eventos/domain/ReservationConflictException.java), [ReservaExpiredException.java](../app/src/main/java/br/dev/eventos/domain/ReservaExpiredException.java)
   - Persistência e serviço: [LoteRepository.java](../app/src/main/java/br/dev/eventos/persistence/LoteRepository.java), [ReservaRepository.java](../app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java), [ReservaService.java](../app/src/main/java/br/dev/eventos/service/ReservaService.java)
   - Web e DTOs: [ReservaController.java](../app/src/main/java/br/dev/eventos/web/ReservaController.java), [ApiExceptionHandler.java](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java), [ReservaRequest.java](../app/src/main/java/br/dev/eventos/web/dto/ReservaRequest.java), [ReservaResponse.java](../app/src/main/java/br/dev/eventos/web/dto/ReservaResponse.java)
   - Testes: [ReservaTest.java](../app/src/test/java/br/dev/eventos/domain/ReservaTest.java), [ReservaApiIntegrationTest.java](../app/src/test/java/br/dev/eventos/web/ReservaApiIntegrationTest.java), [ReservaConcorrenciaTest.java](../app/src/test/java/br/dev/eventos/web/ReservaConcorrenciaTest.java), [MutableClock.java](../app/src/test/java/br/dev/eventos/support/MutableClock.java)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - `/implement` lê a issue com `gh issue view <n> --json number,title,body,labels,comments` em vez de abrir `docs/tickets/NNN.md`, e referencia a issue no commit (`Closes #<n>`). Com `/implement-spec`, um *draft PR* é aberto na *integration branch* após o primeiro merge de ticket e fechado com a spec inteira ao final.

---

## 7. Etapa 5 — Revisar em dois eixos (`code-review`)

1. **Objetivo da etapa:** inspecionar o diff completo desde um ponto fixo (`main` ou um commit base) sob duas lentes independentes — **Standards** e **Spec** — antes de considerar a entrega pronta.
2. **Skill invocada:** [`code-review`](../mattpocock-skills-ptbr/code-review/SKILL.md) — **model-invoked** (também chamada automaticamente ao final de `implement` e `implement-spec`, ou acionada explicitamente com `@code-review`).
3. **Prompt para o OpenCode:**

```text
@code-review

Revise todas as mudanças da feature de reserva de ingressos desde `main`, comparando com `docs/specs/01-reserva-ingressos.md` e `docs/decisions/01-reserva-ingressos.md`.
```

4. **O que observar na resposta e nas decisões do agente:**
   - **Dois subagentes paralelos, dois relatórios separados (`## Standards` e `## Spec`):** a skill não mistura os dois vereditos, porque código limpo que implementa o requisito errado passa em Standards e falha em Spec (e vice-versa).
   - **Eixo Standards:** procura arquivos de padrões do repositório (como `CODING_STANDARDS.md` ou `CONTRIBUTING.md`, que hoje não existem na raiz) e aplica a **linha de base de 12 code smells** de Fowler (*Mysterious Name*, *Duplicated Code*, *Feature Envy*, *Speculative Generality*, etc.) sempre como decisão de julgamento.
   - **Eixo Spec:** confere cada requisito de [`01-reserva-ingressos.md`](../docs/specs/01-reserva-ingressos.md) linha a linha, apontando requisitos ausentes, *scope creep* (ex.: alguém teria adicionado `@Scheduled` fora do escopo?) ou desvios de comportamento.
   - **Por que o ADR salva falsos positivos:** sem ler [`01-reserva-ingressos.md` (ADR)](../docs/decisions/01-reserva-ingressos.md), um revisor acusaria o `GET /api/reservations/{id}` por fazer `UPDATE` no banco. Com o ADR e os critérios CA-10/CA-14 na spec, o desvio aparece como decisão consciente e validada.
5. **Arquivos reais usados como referência na revisão:**
   - [01-reserva-ingressos.md (Spec)](../docs/specs/01-reserva-ingressos.md)
   - [01-reserva-ingressos.md (ADR)](../docs/decisions/01-reserva-ingressos.md)
   - [code-review/SKILL.md](../mattpocock-skills-ptbr/code-review/SKILL.md)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - O subagente de **Spec** busca a spec de origem pelas referências `#123` / `Closes #45` nos commits usando `gh issue view`, e o resultado final dos relatórios `## Standards` e `## Spec` pode ser publicado direto no PR via `gh pr comment <pr> --body "..."` (como faz o passo 8 do `implement-spec`).

---

## 8. Etapa 6 — Preparar o PR e conduzir a retrospectiva (`pr` e `retro`)

### 8.1 Corpo do PR (`pr`)

1. **Objetivo da etapa:** resumir a mudança para revisores humanos sem prosa inflada, destacando o fluxo real, a evidência executável e o risco de merge.
2. **Skill invocada:** [`pr`](../mattpocock-skills-ptbr/pr/SKILL.md) — **model-invoked** (acionável por `@pr` ou ao pedir para redigir a descrição de um PR).
3. **Prompt para o OpenCode:**

```text
@pr

Escreva o corpo do PR para a feature de Reserva Temporária de Ingressos usando `docs/specs/01-reserva-ingressos.md` e a saída atual de `.\gradlew.bat clean test`.
```

4. **O que observar na resposta e nas decisões do agente:**
   - **Template fixo em três blocos (`Summary`, `Evidence`, `Merge Danger`):**
     - `Summary`: usa o menor visual informativo (por exemplo, um `sequenceDiagram` Mermaid ou árvore de chamadas mostrando `ReservaController` → `ReservaService` → `LoteRepository.decrementarDisponibilidade` + `ReservaRepository.alterarStatusSeAtual`).
     - `Evidence`: evidência de execução **Before / After** com o resultado real de `.\gradlew.bat clean test`, incluindo `ReservaConcorrenciaTest`.
     - `Merge Danger`: avalia **Door** (*one-way* vs *two-way*) e **Blast Radius**. Como a feature inclui a migration Flyway [`V2__create_reservations.sql`](../app/src/main/resources/db/migration/V2__create_reservations.sql) e `ddl-auto=validate`, um rollback após aplicar a tabela `reservations` em ambiente compartilhado exige atenção ao schema (não é um simples revert de método isolado).
5. **Arquivos reais referenciados:**
   - [pr/SKILL.md](../mattpocock-skills-ptbr/pr/SKILL.md)
   - [V2__create_reservations.sql](../app/src/main/resources/db/migration/V2__create_reservations.sql)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - Passe o texto gerado diretamente para `gh pr create --title "..." --body "..."` (ou `gh pr edit <n> --body "..."` ao promover um *draft PR* para *ready* com `gh pr ready <n>`).

### 8.2 Retrospectiva da sessão (`retro`)

1. **Objetivo da etapa:** melhorar o **ambiente do agente** após a entrega (navegação, checagens automatizadas, padrões de código, economia de ferramentas), para que as próximas sessões errem menos e explorem mais rápido.
2. **Skill invocada:** [`retro`](../mattpocock-skills-ptbr/retro/SKILL.md) — **user-invoked** (`/retro`), que chama [`writing-for-agents`](../mattpocock-skills-ptbr/writing-for-agents/SKILL.md).
3. **Prompt para o OpenCode:**

```text
/retro

Analise esta sessão de implementação da feature de reserva de ingressos e liste melhorias concretas para o ambiente do agente neste repositório, em ordem de gravidade.
```

4. **O que observar na resposta e nas decisões do agente:**
   - A skill distingue **implementação** (alta pressão de contexto) de **revisão** (baixa pressão de contexto): regras mecânicas devem virar checagem determinística (compiler, linter, teste, hook), enquanto julgamentos estilísticos vão para `CODING_STANDARDS.md`, e `AGENTS.md` deve permanecer mínimo, funcionando apenas como ponteiro de navegação.
   - **Achado real observável hoje neste monorepo:** atualmente não existem `AGENTS.md` nem `CODING_STANDARDS.md` na raiz (nem workflow de CI configurado). Uma `/retro` honesta provavelmente apontaria, em ordem de prioridade:
     1. adicionar um guardrail automatizado (ex.: job de CI rodando `.\gradlew.bat clean test`);
     2. criar um `AGENTS.md` mínimo apontando para [`docs/agents/issue-tracker.md`](../docs/agents/issue-tracker.md) e para a convenção de `app/` (sem `@Transactional` em testes de integração, uso de `.\gradlew.bat`);
     3. registrar decisões recorrentes de estilo (como o contrato `ProblemDetail` em [`ApiExceptionHandler`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java)) em um futuro `CODING_STANDARDS.md`.
5. **Arquivos reais referenciados:**
   - [retro/SKILL.md](../mattpocock-skills-ptbr/retro/SKILL.md)
   - [writing-for-agents/SKILL.md](../mattpocock-skills-ptbr/writing-for-agents/SKILL.md)
   - [issue-tracker.md](../docs/agents/issue-tracker.md)
6. **Adaptação para GitHub Issues/PRs via `gh` CLI:**
   - Os aprendizados da `/retro` viram commits no próprio repositório (em `AGENTS.md`, `CODING_STANDARDS.md`, scripts de check ou workflows em `.github/workflows/`) em um PR separado ou no próximo ciclo.

---

## 9. Verificação final e o que ficou pronto para o Capítulo 03

Antes de partir para as missões práticas do próximo capítulo, confirme no PowerShell, a partir de `app\`, que a suíte inteira (domínio, integração e concorrência) está verde em uma execução limpa:

```powershell
Set-Location app
.\gradlew.bat clean test
```

Para inspecionar apenas os testes específicos da feature de reserva:

```powershell
.\gradlew.bat test --tests "*ReservaTest*"
.\gradlew.bat test --tests "*ReservaApiIntegrationTest*"
.\gradlew.bat test --tests "*ReservaConcorrenciaTest*"
```

Em caso de sucesso, o Gradle termina com `BUILD SUCCESSFUL`, e você pode abrir o relatório HTML atualizado em `app\build\reports\tests\test\index.html`:

```powershell
Start-Process .\build\reports\tests\test\index.html
```

### Checklist antes do Capítulo 03

Você concluiu o fluxo ponta a ponta se consegue responder com segurança:

1. Quando usar `/grill-me`, `/grill-with-docs` e `/wayfinder`?
2. Por que `/to-spec` confirma as **seams** antes de escrever a spec e por que `/to-tickets` exige fatias verticais com `Blocked by:`?
3. Por que `ReservaService` usa `UPDATE` condicional, `Clock` injetável, `@Transactional(noRollbackFor = ReservaExpiredException.class)` e `alterarStatusSeAtual`?
4. Como `ReservaConcorrenciaTest` prova ausência de overselling sem `Thread.sleep` e sem `@Transactional` na classe de teste?
5. Como `code-review` separa **Standards** de **Spec**, e como `pr` e `retro` fecham o ciclo?

### O que ficou pronto para o Capítulo 03

Com o fluxo dominado sobre um caso real já resolvido, no **Capítulo 03** você deixará de apenas ler o estudo de caso e assumirá o volante em **três missões práticas** sobre a Plataforma de Eventos e Ingressos — aplicando `grill-with-docs`, `to-spec`, `to-tickets`, `implement` (`tdd`), `code-review`, `pr` e `retro` para evoluir a API com novos requisitos de negócio em `docs/` e `app/`.
