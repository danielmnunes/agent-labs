# 03 — Evoluindo a app na prática (exercícios)

Nos capítulos anteriores você conheceu a estrutura do monorepo em [00 — Visão geral](00-visao-geral.md) e subiu a aplicação entendendo suas camadas em [01 — Setup e arquitetura](01-setup-e-arquitetura.md). Agora é hora de sair da leitura e evoluir a **Plataforma de Eventos e Ingressos** no **OpenCode** e no **T3 Code** usando as skills em `mattpocock-skills-ptbr/`.

Este capítulo traz **três missões práticas ainda não implementadas no código**:

| Missão | O que você constrói ou exercita | Ponto de partida real no repo | Skills principais |
| --- | --- | --- | --- |
| **1 — Pedidos e Checkout Idempotente** | Converter reserva `ACTIVE` em pedido pago (`CONFIRMED`) com `Idempotency-Key` | [`Reserva.confirmar()`](../app/src/main/java/br/dev/eventos/domain/Reserva.java#L84-L89), [`ReservaService`](../app/src/main/java/br/dev/eventos/service/ReservaService.java), [`V2`](../app/src/main/resources/db/migration/V2__create_reservations.sql) | `grill-with-docs`, `to-spec`, `to-tickets`, `implement-spec`, `tdd`, `code-review` |
| **2 — Check-in de Participantes** | Emitir códigos únicos pós-checkout e validar entrada única sob concorrência | [`ReservaConcorrenciaTest`](../app/src/test/java/br/dev/eventos/web/ReservaConcorrenciaTest.java), [`LoteRepository`](../app/src/main/java/br/dev/eventos/persistence/LoteRepository.java), Virtual Threads | `wayfinder`, `grill-with-docs`, `to-spec`, `to-tickets`, `triage`, `implement-spec`, `tdd`, `code-review` |
| **3 — Refatoração, Qualidade e Debugging** | Aprofundar arquitetura, diagnosticar bugs com loop apertado, revisar e rodar retrospectiva | [`ReservaService`](../app/src/main/java/br/dev/eventos/service/ReservaService.java), [`EventoService`](../app/src/main/java/br/dev/eventos/service/EventoService.java), [`LoteService`](../app/src/main/java/br/dev/eventos/service/LoteService.java), [`ApiExceptionHandler`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java) | `improve-codebase-architecture`, `codebase-design`, `diagnosing-bugs`, `code-review`, `retro`, `domain-modeling` |

> [!NOTE]
> Este roteiro parte do estado atual verificado no repositório: os capítulos `00` e `01` existem em `tutorial/`, o spec [`01-reserva-ingressos.md`](../docs/specs/01-reserva-ingressos.md) e os tickets `001` a `004` em `docs/tickets/` já estão concluídos, e nenhum código de pedidos ou check-in foi escrito ainda.

---

## Antes de começar: regras do laboratório

Confirme estes quatro pontos antes de abrir a primeira sessão no OpenCode ou no T3 Code:

1. **Baseline verde no PowerShell.** Entre em `app\` e confirme que o projeto compila e todos os testes atuais passam antes de qualquer mudança:

   ```powershell
   Set-Location app
   .\gradlew.bat clean test
   ```

2. **Issue tracker local em Markdown.** Este repositório segue [docs/agents/issue-tracker.md](../docs/agents/issue-tracker.md). Specs vão para `docs/specs/NN-slug.md`, tickets para `docs/tickets/NNN-slug.md` (já existem `001` a `004`, então comece do `005`) e decisões arquiteturais para `docs/decisions/NN-slug.md` (convenção local que prevalece sobre `docs/adr/`). Todo ticket precisa dos campos `Status:`, `Blocked by:`, `Parent:` e `Acceptance criteria`.
3. **Banco e migrations travados por `validate`.** O arquivo [`application.properties`](../app/src/main/resources/application.properties) define `spring.flyway.enabled=true` e `spring.jpa.hibernate.ddl-auto=validate`. Alterar uma entidade JPA sem criar a migration sequencial (`V3__...`, `V4__...`) em `app/src/main/resources/db/migration/` faz o contexto Spring falhar na subida.
4. **Contrato de erro e testes de integração.** Todo erro HTTP deve passar por [`ApiExceptionHandler`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java) (`ProblemDetail` RFC 9457, `type` em `https://errors.eventos.dev/...`). Classes de teste de integração **não** usam `@Transactional` na classe e limpam as tabelas em `@BeforeEach` e `@AfterEach` respeitando a ordem das chaves estrangeiras.

### Como invocar as skills no OpenCode e no T3 Code

Conforme explicado em [00 — Visão geral](00-visao-geral.md), as skills ficam em `mattpocock-skills-ptbr/` e são descobertas pelo agente via junção `.opencode/skills/`.

- **Skills `user-invoked`** (`grill-with-docs`, `to-spec`, `to-tickets`, `wayfinder`, `triage`, `implement`, `implement-spec`, `improve-codebase-architecture`, `retro`): têm `disable-model-invocation: true` e devem ser chamadas explicitamente por você usando `@nome-da-skill` (ex.: `@grill-with-docs`) ou `/nome-da-skill`.
- **Skills `model-invoked`** (`tdd`, `code-review`, `codebase-design`, `diagnosing-bugs`, `domain-modeling`): o agente pode carregá-las sozinho pelo contexto, mas nos prompts abaixo nós as nomeamos explicitamente com `@nome-da-skill` para garantir que entrem na janela de contexto no momento exato.

---

## Missão 1 — Pedidos e Checkout Idempotente

### Contexto e ponto de partida no código atual

Hoje a reserva temporária termina no estado `ACTIVE`. O fluxo de confirmação existe apenas no domínio e nos testes:

- [`Reserva.java`](../app/src/main/java/br/dev/eventos/domain/Reserva.java#L84-L89) já possui o método `confirmar()`, que exige `status == ReservaStatus.ACTIVE`, muda para [`ReservaStatus.CONFIRMED`](../app/src/main/java/br/dev/eventos/domain/ReservaStatus.java) e lança `ReservationConflictException` caso contrário.
- [`ReservaRepository.java`](../app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java#L43-L48) já implementa `alterarStatusSeAtual(id, atual, novo)` com `@Modifying(flushAutomatically = true, clearAutomatically = true)` para transições atômicas no banco.
- [`ReservaService.java`](../app/src/main/java/br/dev/eventos/service/ReservaService.java#L76-L120) mostra o padrão transacional para lidar com tempo (`Clock`), expiração preguiçosa (`estaExpirada(agora)` + `expirar(reserva)`) e `@Transactional(noRollbackFor = ReservaExpiredException.class)`.
- [`ReservaApiIntegrationTest.java`](../app/src/test/java/br/dev/eventos/web/ReservaApiIntegrationTest.java#L315-L330) atualmente simula uma reserva confirmada executando `jdbcTemplate.update("UPDATE reservations SET status = 'CONFIRMED' WHERE id = ?", reservaId)` porque ainda não existe endpoint de checkout.
- [`01-reserva-ingressos.md`](../docs/specs/01-reserva-ingressos.md#L196-L206) deixa explícita a invariante futura: `available_quantity + Σ ACTIVE + Σ CONFIRMED = total_quantity` e coloca checkout/confirmação em "Fora de escopo".
- [`V1__create_events_and_batches.sql`](../app/src/main/resources/db/migration/V1__create_events_and_batches.sql) e [`V2__create_reservations.sql`](../app/src/main/resources/db/migration/V2__create_reservations.sql) formam o schema atual; sua próxima migration será `V3__...`.
- [`ReservaController.java`](../app/src/main/java/br/dev/eventos/web/ReservaController.java) e [`ApiExceptionHandler.java`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java) definem o contrato HTTP atual e o formato `ProblemDetail` RFC 9457.

O desafio desta missão é construir o fluxo de **checkout idempotente**: converter uma reserva `ACTIVE` em um **Pedido** confirmado (`CONFIRMED`), vinculado a uma chave de idempotência (`Idempotency-Key` no cabeçalho HTTP e coluna única no banco), evitando cobrança/criação dupla quando o cliente reenvia a requisição, e tratando corretamente reservas inexistentes (`404`), expiradas (`410`, devolvendo o saldo ao lote), canceladas (`409`) ou já confirmadas com outra chave (`409`).

### Sequência recomendada de skills

```text
grill-with-docs (chama grilling + domain-modeling)
  -> to-spec
  -> to-tickets
  -> implement-spec (ou implement + tdd + code-review)
```

### Prompts prontos para copiar e colar no OpenCode

#### Fase 1.1 — Refinar regras e modelo de domínio (`grill-with-docs`)

```text
@grill-with-docs Quero projetar a feature de Pedidos e Checkout Idempotente sobre a app Java em `app/`.
Leia antes `docs/specs/01-reserva-ingressos.md`, `docs/decisions/01-reserva-ingressos.md`, `app/src/main/java/br/dev/eventos/domain/Reserva.java`, `app/src/main/java/br/dev/eventos/service/ReservaService.java` e `app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java`.

Objetivo: converter uma reserva `ACTIVE` em um pedido pago usando `Reserva.confirmar()` (`ReservaStatus.CONFIRMED`) e uma chave de idempotência (`Idempotency-Key`).
Me faça uma rodada de perguntas por vez para fechar:
1. Qual é a rota HTTP, payload e resposta do checkout (ex.: `POST /api/orders` vs `POST /api/reservations/{id}/checkout`) e como o `Location` deve apontar para `GET /api/orders/{id}`.
2. Como a `Idempotency-Key` funciona quando repetida com o mesmo `reservationId` (retorna o pedido existente sem cobrar/confirmar de novo?) vs com outro `reservationId` (`409` ou `422`/`400`?) e quando a reserva já foi confirmada por outra chave (`409`).
3. Como tratar reserva vencida no momento do checkout (expiração preguiçosa + `410 Gone` sem criar pedido) e reserva cancelada/inexistente.
4. O que registrar em `GLOSSARY.md` e se vale criar `docs/decisions/02-checkout-idempotente.md`.
```

#### Fase 1.2 — Gerar a especificação (`to-spec`)

```text
@to-spec Transforme tudo o que decidimos nesta conversa na especificação `docs/specs/02-checkout-idempotente.md`.
Siga as convenções de `docs/agents/issue-tracker.md` e use o mesmo vocabulário de `docs/specs/01-reserva-ingressos.md`.
Antes de finalizar, confira comigo as seams escolhidas (espero testar pela seam HTTP via `MockMvc`, mais testes unitários de domínio para a entidade de Pedido, sem `@Transactional` na classe de integração e mantendo `ProblemDetail` RFC 9457).
```

#### Fase 1.3 — Fatiar em tickets verticais (`to-tickets`)

```text
@to-tickets Fatie `docs/specs/02-checkout-idempotente.md` em tickets verticais tracer-bullet em `docs/tickets/`, continuando a numeração após `004-teste-de-concorrencia.md` (a partir de `005`).
Respeite o template obrigatório de `docs/agents/issue-tracker.md` (`Status: Todo`, `Blocked by:`, `Parent:`, `Acceptance criteria`).
Sugira uma divisão onde:
- o primeiro ticket entregue o schema `V3__...`, o domínio de Pedido e o caminho feliz do checkout idempotente ponta a ponta;
- os próximos tickets cubram casos de erro/expiração/conflito de idempotência, consulta de pedido (`GET`) e teste de concorrência no checkout com Virtual Threads.
Pergunte minha aprovação antes de gravar os arquivos.
```

#### Fase 1.4 — Implementar a spec (`implement-spec` ou `implement` + `tdd`)

Se você estiver no T3 Code e quiser orquestrar os tickets com subagentes e worktrees:

```text
@implement-spec Implemente `docs/specs/02-checkout-idempotente.md` usando os tickets `005+` em `docs/tickets/`.
Regras de execução no monorepo:
- Crie uma integration branch a partir da branch atual.
- Use um subagente implementador com `@tdd` por ticket na fronteira desbloqueada, em worktree próprio.
- Cada subagente deve validar com `.\gradlew.bat test` dentro de `app\` antes de reportar conclusão.
- Ao final, rode `@code-review` comparando a integration branch com a branch base.
```

Se preferir conduzir ticket por ticket em uma única sessão no OpenCode:

```text
@implement Pegue o próximo ticket desbloqueado em `docs/tickets/` para `docs/specs/02-checkout-idempotente.md`.
Use `@tdd` na seam HTTP (`MockMvc`) e na seam de domínio: escreva um teste vermelho por vez, rode `.\gradlew.bat test --tests "..."` em `app\`, implemente o mínimo para ficar verde e atualize o status do ticket. Ao concluir o ticket, rode `@code-review`.
```

### Critérios objetivos de validação (Missão 1)

Confirme cada item abaixo no código e no terminal PowerShell (dentro de `app\`):

1. **Migration `V3__...` e JPA**: a tabela de pedidos possui constraint `UNIQUE` na chave de idempotência (ou par chave/escopo definido na spec) e `FOREIGN KEY` para `reservations(id)`; a aplicação sobe sem erro de `ddl-auto=validate`.
2. **Transição segura**: confirmar uma reserva `ACTIVE` chama/respeita o ciclo de `Reserva` (`ReservaStatus.CONFIRMED`) sem devolver `quantity` a `ticket_batches.available_quantity`. O invariante `available_quantity + Σ ACTIVE + Σ CONFIRMED = total_quantity` continua verdadeiro.
3. **Idempotência e concorrência**:
   - Repetir o checkout com a mesma `Idempotency-Key` para a mesma reserva devolve o mesmo pedido sem duplicar registro no banco.
   - Chamar checkout com outra `Idempotency-Key` em reserva já `CONFIRMED` responde `409 Conflict` (`ProblemDetail` com `type` adequado em `https://errors.eventos.dev/...`).
   - Chamar checkout em reserva `CANCELLED` responde `409 Conflict`; em reserva inexistente responde `404 Not Found`; em reserva vencida (`expiresAt <= agora`) executa expiração preguiçosa, devolve o saldo ao lote uma única vez e responde `410 Gone`.
   - `Idempotency-Key` ausente ou inválida responde `400 Bad Request` no formato `ProblemDetail` com `errors[]`.
4. **Comandos de verificação (PowerShell em `app\`)**:

   ```powershell
   .\gradlew.bat test --tests "*Pedido*"
   .\gradlew.bat test --tests "*ReservaApiIntegrationTest*"
   .\gradlew.bat clean test
   .\gradlew.bat clean test
   ```

   As duas execuções seguidas de `.\gradlew.bat clean test` devem terminar com `BUILD SUCCESSFUL` e sem falhas intermitentes.

### Dicas de paralelismo no T3 Code (worktrees e subagentes)

- **Separe o ticket de fundação dos tickets paralelizáveis.** Como `V3__...` e a entidade de Pedido são tocados por quase tudo, faça o ticket `005` (fundação + caminho feliz `POST`) fechar primeiro na integration branch. Assim que ele for mergeado, a **fronteira** abre para rodar em paralelo, em worktrees separados:
  - **Subagente A**: consulta do pedido (`GET /api/orders/{id}`) + testes de `Location` e `404`.
  - **Subagente B**: corrida de checkout simultâneo com `Executors.newVirtualThreadPerTaskExecutor()` (duas threads tentando confirmar a mesma reserva com chaves diferentes, e várias threads enviando a mesma `Idempotency-Key`).
- **Evite conflito em `ApiExceptionHandler.java`.** Se dois tickets precisarem de novos `type` em `ApiExceptionHandler`, inclua as exceções de domínio e os handlers necessários já no ticket base (`005`) ou atribua mudanças em `ApiExceptionHandler` a apenas um ticket por vez.
- **Mantenha um subagente focado só no escopo do seu ticket.** Passe no prompt apenas os ponteiros para o spec e para o arquivo do ticket (`docs/tickets/00X-...md`), seguindo a regra de contexto enxuto de `implement-spec`.

---

## Missão 2 — Check-in de Participantes

### Contexto e ponto de partida no código atual

Com a confirmação do pedido funcionando (Missão 1), uma reserva confirmada representa `quantity` ingressos vendidos (`Reserva.getQuantity()` pode ser `1`, `2`, `10`, etc.). O próximo passo natural do domínio é emitir **ingressos individuais com código único** após o checkout e expor um endpoint para **validar o check-in na portaria**.

Os principais pontos de apoio já presentes no código são:

- [`Reserva.java`](../app/src/main/java/br/dev/eventos/domain/Reserva.java) guarda `quantity` e o vínculo com [`Lote`](../app/src/main/java/br/dev/eventos/domain/Lote.java) (que por sua vez aponta para [`Evento`](../app/src/main/java/br/dev/eventos/domain/Evento.java) com `startsAt` e `endsAt`).
- [`ReservaConcorrenciaTest.java`](../app/src/test/java/br/dev/eventos/web/ReservaConcorrenciaTest.java) fornece o molde exato de teste de corrida neste projeto: `Executors.newVirtualThreadPerTaskExecutor()`, dois `CountDownLatch` (`prontas` e `largada`), timeouts explícitos (30s/60s) sem `Thread.sleep`, e asserções sobre contagem exata de respostas HTTP de sucesso vs conflito.
- [`LoteRepository.java`](../app/src/main/java/br/dev/eventos/persistence/LoteRepository.java#L24-L30) e [`ReservaRepository.java`](../app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java#L43-L48) mostram como o projeto evita leituras seguidas de gravação (check-then-act): usando `UPDATE ... WHERE ...` condicional atômico avaliado pelo banco.
- [`application.properties`](../app/src/main/resources/application.properties) já habilita `spring.threads.virtual.enabled=true` e `spring.jpa.hibernate.ddl-auto=validate`.
- [`004-teste-de-concorrencia.md`](../docs/tickets/004-teste-de-concorrencia.md) mostra como critérios de aceite de concorrência são escritos no issue tracker local.

O desafio desta missão é garantir que:
1. A confirmação de um pedido gere `quantity` ingressos individuais, cada um com um **código único** (ex.: UUID ou código legível único no banco).
2. Exista um endpoint de **check-in** (ex.: `POST /api/tickets/{code}/check-in` ou `POST /api/check-ins`) que marque o ingresso como utilizado em uma única transição atômica.
3. Duas ou mais leituras simultâneas do mesmo código (por exemplo, 10 ou 20 catracas/threads virtuais lendo o mesmo QR Code ao mesmo tempo) resultem em **exatamente 1 check-in aceito** e todos os demais rejeitados com `409 Conflict` (`ProblemDetail` RFC 9457).

### Sequência recomendada de skills

```text
wayfinder (opcional: quando houver decisões abertas sobre janela, estorno ou formato do código)
  -> grill-with-docs (chama grilling + domain-modeling)
  -> to-spec
  -> to-tickets
  -> triage (para gerar agent briefs limpos em tickets críticos)
  -> implement-spec (ou implement + tdd + code-review)
```

### Prompts prontos para copiar e colar no OpenCode

#### Fase 2.1 — Mapear decisões abertas (`wayfinder`) ou refinar direto (`grill-with-docs`)

Se quiser praticar `wayfinder` antes de fechar o spec (ótimo para separar pesquisa/decisões da implementação):

```text
@wayfinder Quero planejar a feature de Check-in de Participantes sobre o código atual em `app/` (considerando que já existe pedido confirmado ligando a uma `Reserva` `CONFIRMED`).
Use o issue tracker local em Markdown (`docs/agents/issue-tracker.md`) como padrão para o mapa e os tickets de decisão.
Quero descobrir e travar as decisões antes de escrever o spec:
- Quando e como os códigos únicos são gerados (um por unidade de `Reserva.getQuantity()`?).
- Qual o contrato HTTP do check-in e os códigos de erro (`404`, `409`, `400`).
- Se o check-in depende da janela do evento (`Evento.getStartsAt()` / `getEndsAt()` via `Clock`) ou só do status do ingresso.
Trace o mapa primeiro e pare antes de resolver os tickets.
```

Em seguida (ou diretamente, se preferir pular o mapa), feche o modelo com `grill-with-docs`:

```text
@grill-with-docs Quero projetar o domínio e o contrato HTTP de emissão de códigos únicos e Check-in de Participantes em `app/`.
Leia `app/src/main/java/br/dev/eventos/domain/Evento.java`, `app/src/main/java/br/dev/eventos/domain/Reserva.java`, `app/src/main/java/br/dev/eventos/persistence/ReservaRepository.java` e `app/src/test/java/br/dev/eventos/web/ReservaConcorrenciaTest.java`.
Me entreviste uma rodada por vez sobre:
1. Nome do agregado/entidade (ex.: `Ingresso` / `Ticket`) e formato do código único.
2. Momento da emissão (síncrona no checkout para cada unidade de `quantity`?) e endpoint de listagem/consulta.
3. Transição atômica de check-in único (`UPDATE ... WHERE code = :code AND checked_in_at IS NULL` ou status `AVAILABLE -> USED`) e o `ProblemDetail` para check-in duplicado (`409`).
Atualize `GLOSSARY.md` se definirmos termos novos e avalie se precisamos de um ADR em `docs/decisions/`.
```

#### Fase 2.2 — Spec, Tickets e Triagem (`to-spec` → `to-tickets` → `triage`)

```text
@to-spec Sintetize nossa conversa na spec `docs/specs/03-check-in-participantes.md`, seguindo `docs/agents/issue-tracker.md`.
Inclua as seams de teste: domínio (invariantes da entidade de ingresso e transições de check-in), integração HTTP via `MockMvc` e teste de concorrência com `Executors.newVirtualThreadPerTaskExecutor()`.
```

```text
@to-tickets Crie os tickets verticais em `docs/tickets/` para `docs/specs/03-check-in-participantes.md`, continuando a numeração sequencial após o último ticket existente.
Quero um ticket específico para o teste de concorrência do check-in (seguindo o padrão de `docs/tickets/004-teste-de-concorrencia.md`).
```

Opcional para praticar a criação de *agent briefs* prontos para delegação AFK:

```text
@triage Revise o ticket do teste de concorrência de check-in em `docs/tickets/` e gere um agent brief seguindo o padrão de `triage` (`AGENT-BRIEF.md`), apontando `ReservaConcorrenciaTest.java` como prior art e garantindo verificação de redundância na codebase antes de delegar.
```

#### Fase 2.3 — Implementar e validar corrida com Virtual Threads (`implement-spec` / `tdd` + `code-review`)

```text
@implement-spec Implemente `docs/specs/03-check-in-participantes.md` a partir dos novos tickets em `docs/tickets/`.
Cada subagente implementador deve trabalhar em um worktree isolado, usar `@tdd` na seam combinada e executar `.\gradlew.bat test` dentro de `app\`.
No ticket de concorrência, exija uso de `Executors.newVirtualThreadPerTaskExecutor()`, `CountDownLatch`, ausência de `@Transactional` na classe de teste e limpeza em `@BeforeEach`/`@AfterEach`.
Ao terminar todos os tickets, rode `@code-review` sobre a integration branch.
```

### Critérios objetivos de validação (Missão 2)

Verifique todos os pontos abaixo antes de considerar a missão concluída:

1. **Migration sequencial (`V4__...`)**: cria a tabela de ingressos emitidos com `UNIQUE` no código, `FOREIGN KEY` para o pedido/reserva e timestamps/status consistentes com as constraints `CHECK`; `ddl-auto=validate` passa na subida.
2. **Emissão pós-checkout**: confirmar uma reserva de `quantity = 3` gera exatamente 3 ingressos distintos ligados ao pedido confirmado.
3. **Check-in atômico e contrato HTTP**:
   - Primeira chamada para um código válido responde `200 OK` (ou `204 No Content`, conforme você travar no spec) e registra o instante via `Clock` injetado.
   - Segunda chamada sequencial para o mesmo código responde `409 Conflict` em `ProblemDetail` (`application/problem+json`).
   - Código desconhecido responde `404 Not Found` (`ProblemDetail` `resource-not-found` ou equivalente da spec); código malformado/vazio responde `400 Bad Request` com `errors[]`.
4. **Prova de concorrência com Virtual Threads**:
   - Com 1 ingresso emitido e 20 virtual threads tentando fazer check-in simultâneo no mesmo código, exatamente **1** chamada retorna sucesso e **19** retornam `409`.
5. **Comandos de verificação (PowerShell em `app\`)**:

   ```powershell
   .\gradlew.bat test --tests "*CheckIn*ConcorrenciaTest*"
   .\gradlew.bat test --tests "*ReservaConcorrenciaTest*"
   .\gradlew.bat clean test
   .\gradlew.bat clean test
   ```

   As duas execuções limpas consecutivas de `.\gradlew.bat clean test` devem finalizar com `BUILD SUCCESSFUL`.

### Dicas de paralelismo no T3 Code (worktrees e subagentes)

- **Parta dos contratos travados no spec.** Como a Missão 2 toca no checkout (para emitir os ingressos) e cria o endpoint de check-in, use `to-tickets` para criar:
  1. Um ticket inicial de schema (`V4__...`) + emissão de ingressos na confirmação do pedido (bloqueador).
  2. Dois tickets **independentes** que só dependem do primeiro e não compartilham controllers nem classes de teste:
     - **Worktree 1**: endpoint de consulta/listagem de ingressos emitidos por pedido (somente leitura) + `TicketIntegrationTest`.
     - **Worktree 2**: endpoint de check-in com `UPDATE` condicional atômico + `CheckInIntegrationTest` + `CheckInConcorrenciaTest`.
- **Use `triage` antes de disparar worktrees paralelos.** Se você já tiver mais de um ticket `Todo` desbloqueado, peça ao `triage` para checar redundância e anexar um brief preciso em cada arquivo (`## Comments`), deixando explícito qual arquivo de teste e qual controller pertencem a cada worktree.
- **Nunca crie duas migrations com o mesmo prefixo `V4__...` em paralelo.** Numere as migrations na etapa de planejamento/tickets ou concentre todas as alterações de schema da missão em um único ticket bloqueador.

---

## Missão 3 — Refatoração, Qualidade e Debugging

### Contexto e ponto de partida no código atual

Esta missão muda o foco de *construir features novas* para **avaliar, aprofundar, depurar e melhorar o processo** sobre o código real da app (tanto o código original quanto o que você adicionou nas Missões 1 e 2).

Observe os candidatos reais já presentes no repositório para exercitar cada skill:

- **Serviços com níveis diferentes de profundidade**: [`EventoService.java`](../app/src/main/java/br/dev/eventos/service/EventoService.java) e [`LoteService.java`](../app/src/main/java/br/dev/eventos/service/LoteService.java) são delegações bem finas sobre os repositórios, enquanto [`ReservaService.java`](../app/src/main/java/br/dev/eventos/service/ReservaService.java) concentra regra de concorrência (`decrementarDisponibilidade`, `alterarStatusSeAtual`, `resolverCorrida`), `Clock` e expiração preguiçosa (`@Transactional(noRollbackFor = ReservaExpiredException.class)`).
- **Entidades e invariantes**: [`Evento.java`](../app/src/main/java/br/dev/eventos/domain/Evento.java), [`Lote.java`](../app/src/main/java/br/dev/eventos/domain/Lote.java) e [`Reserva.java`](../app/src/main/java/br/dev/eventos/domain/Reserva.java) validam invariantes nas fábricas estáticas e lançam [`DomainValidationException`](../app/src/main/java/br/dev/eventos/domain/DomainValidationException.java).
- **Tratamento centralizado de erros**: [`ApiExceptionHandler.java`](../app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java) mapeia exceções de domínio e do Spring MVC para `ProblemDetail` RFC 9457.
- **Ausência proposital de arquivos de direcionamento de agente**: o repositório atual não possui `AGENTS.md`, `CLAUDE.md` nem `CODING_STANDARDS.md` na raiz — cenário real e rico para a skill `retro` sugerir guardrails e ponteiros de navegação concretos.

### Sequência recomendada de skills

Você pode executar as quatro fases abaixo na ordem, pois cada uma alimenta a seguinte:

```text
1. improve-codebase-architecture + codebase-design (+ domain-modeling / tdd)
2. diagnosing-bugs (+ tdd)
3. code-review
4. retro (chama writing-for-agents)
```

### Prompts prontos para copiar e colar no OpenCode

#### Fase 3.1 — Varrer fricção arquitetural e aprofundar módulos (`improve-codebase-architecture` + `codebase-design`)

A skill `improve-codebase-architecture` usa o vocabulário exato de `codebase-design` (`module`, `interface`, `depth`, `seam`, `adapter`, `leverage`, `locality`), gera um relatório HTML em `%TEMP%\architecture-review-<timestamp>.html` no Windows e abre um loop de grilling para o candidato que você escolher.

```text
@improve-codebase-architecture @codebase-design Faça uma varredura de arquitetura em `app/src/main/java/br/dev/eventos/` procurando oportunidades de deepening (módulos rasos, falta de locality ou seams que dificultam testar comportamento real).
Considere `docs/decisions/` (especialmente `docs/decisions/01-reserva-ingressos.md`) para não re-litigar decisões já fechadas sem fricção real.
Avalie especificamente:
- `ReservaService`, `LoteService` e `EventoService` em comparação com os controllers em `web/`.
- Os módulos novos que criei nas Missões 1 e 2 (se já existirem).
Gere o relatório HTML em `%TEMP%`, abra no navegador e me pergunte qual candidato quero explorar antes de propor interfaces.
```

Depois de escolher um candidato do relatório HTML, explore duas interfaces alternativas usando o padrão `DESIGN-IT-TWICE.md` de `codebase-design`:

```text
@codebase-design Quero explorar o candidato <NOME_DO_CANDIDATO> do relatório usando o padrão de design-it-twice (`DESIGN-IT-TWICE.md`).
Dispare subagentes em paralelo para propor 2 ou 3 desenhos de interface radicalmente diferentes para esse módulo, compare cada um em `depth`, `locality` e posicionamento de `seam`, e me ajude a escolher o melhor antes de aplicar com `@tdd`.
```

#### Fase 3.2 — Treinar o loop disciplinado de debugging (`diagnosing-bugs`)

A skill `diagnosing-bugs` proíbe pular para hipóteses antes de construir um **loop de feedback apertado que fica vermelho** (Fase 1), reproduzir + minimizar (Fase 2), levantar 3–5 hipóteses falseáveis (Fase 3), instrumentar com prefixo `[DEBUG-...]` (Fase 4), corrigir com teste de regressão (Fase 5) e limpar tudo (Fase 6).

Para praticar a skill sem depender de um bug aleatório, faça um **experimento controlado** em uma branch temporária (ou peça para um colega/subagente injetar um dos dois defeitos abaixo sem te contar qual foi):

- **Experimento A (transação e expiração preguiçosa)**: remover `noRollbackFor = ReservaExpiredException.class` de `ReservaService.consultar(Long id)`. O `GET` passa a devolver `410`, mas o rollback silencioso desfaz a marcação `EXPIRED` e a devolução de `available_quantity`!
- **Experimento B (concorrência)**: remover `AND available_quantity >= :quantity` em `LoteRepository.decrementarDisponibilidade` (ou o filtro equivalente no check-in) e disparar `ReservaConcorrenciaTest`.

Depois, rode o diagnóstico estrito no OpenCode:

```text
@diagnosing-bugs Estou investigando um comportamento inesperado na suíte de `app/` (sintoma: <descreva o sintoma observado, por exemplo: consultar uma reserva vencida responde 410, mas o saldo do lote continua bloqueado / o teste de concorrência falha de forma intermitente>).
Siga TODAS as 6 fases da skill sem pular etapas:
- Não leia o código para adivinhar a causa antes de me mostrar um comando `.\gradlew.bat test --tests "..."` (ou script HTTP) rápido, determinístico e vermelho.
- Minimize o repro na Fase 2.
- Apresente 3 a 5 hipóteses ranqueadas e falseáveis na Fase 3 e aguarde minha leitura antes de instrumentar.
- Se usar logs na Fase 4, marque todos com `[DEBUG-...]`.
- Ao final da Fase 6, prove que não sobrou nenhum `[DEBUG-...]` no código e que o repro original não falha mais.
```

#### Fase 3.3 — Revisão em dois eixos (`code-review`)

Quando terminar o refactor ou a correção de bug, rode `code-review` comparando sua branch atual com a branch base (ex.: `main`):

```text
@code-review Revise todas as mudanças desde `<branch-ou-commit-base>` usando os dois eixos em subagentes paralelos (`Standards` e `Spec`).
Fontes de spec: `docs/specs/01-reserva-ingressos.md` e quaisquer specs `02-...` / `03-...` criadas nas Missões 1 e 2.
Fontes de padrões: convenções documentadas em `docs/agents/issue-tracker.md`, `docs/decisions/`, o contrato `ProblemDetail` em `ApiExceptionHandler.java` e a linha de base de smells da skill.
```

Corrija os apontamentos reais encontrados nos relatórios `## Standards` e `## Spec` e revalide os testes.

#### Fase 3.4 — Retrospectiva e melhoria do ambiente (`retro`)

Por fim, rode `retro` para transformar as fricções que você viveu durante as 3 missões em melhorias duráveis para o agente:

```text
@retro Conduza uma retrospectiva desta sessão (e das missões anteriores neste repositório).
Use `writing-for-agents` para avaliar candidatos a melhoria em:
- Navegação: vale criar um `AGENTS.md` enxuto na raiz com ponteiros para `docs/specs/`, `docs/decisions/`, `docs/agents/issue-tracker.md` e `app/`?
- Checagens automatizadas: o `app/build.gradle.kts` ou hooks locais deveriam rodar formatação/lint/checagens extras junto com `.\gradlew.bat test`?
- Padrões de código: vale criar um `CODING_STANDARDS.md` curto para o subagente `Standards` de `code-review` (cobrindo regras como `noRollbackFor`, `@Modifying(flushAutomatically = true, clearAutomatically = true)`, ausência de `@Transactional` em testes de integração e contrato `ProblemDetail`)?
Apresente os candidatos em ordem de gravidade e pergunte quais devo aplicar.
```

### Critérios objetivos de validação (Missão 3)

Confirme todos os entregáveis e verificações no PowerShell (a partir da raiz ou de `app\` conforme indicado):

1. **Arquitetura (`improve-codebase-architecture` + `codebase-design`)**:
   - Relatório HTML visual gerado em `%TEMP%\architecture-review-*.html` e comparado com `docs/decisions/`.
   - Se aplicou um refactor de deepening, todas as invariantes de domínio e contratos HTTP existentes continuam preservados.
2. **Debugging (`diagnosing-bugs`)**:
   - Loop vermelho documentado antes de qualquer hipótese; teste de regressão adicionado e passando após a correção.
   - Zero logs temporários remanescentes no código. Confira no PowerShell a partir da raiz do monorepo:

     ```powershell
     Select-String -Path app\src\**\*.java -Pattern "DEBUG-"
     ```

     A saída deve ser vazia.
3. **Revisão (`code-review`)**:
   - Relatório gerado com as seções `## Standards` e `## Spec` separadas (sem mesclar achados entre eixos) e apontamentos críticos resolvidos.
4. **Retrospectiva (`retro`)**:
   - Lista priorizada por gravidade de melhorias concretas para navegação, guardrails automatizados e `CODING_STANDARDS.md` / `AGENTS.md`.
5. **Suíte limpa verde (PowerShell em `app\`)**:

   ```powershell
   .\gradlew.bat clean test
   ```

   Resultado esperado: `BUILD SUCCESSFUL` com todos os testes de domínio (`EventoTest`, `LoteTest`, `ReservaTest` e novos) e de integração (`EventoApiIntegrationTest`, `LoteApiIntegrationTest`, `ReservaApiIntegrationTest`, `ReservaConcorrenciaTest` e novos) passando.

### Dicas de paralelismo no T3 Code (worktrees e subagentes)

- **Design-it-twice em worktrees paralelos.** Ao explorar interfaces alternativas em `codebase-design`, cada subagente pode prototipar uma interface candidata em seu próprio worktree sem sujar sua branch principal. Você lê e compara os diffs reais em `depth` e `locality`, escolhe o vencedor e descarta os demais worktrees.
- **Revisão naturalmente paralela.** A própria `code-review` já dispara dois subagentes em paralelo com janelas de contexto isoladas (`Standards` e `Spec`) — não tente resumir um para o outro antes da agregação final.
- **Bugfix e refactoring em raias separadas via `triage` / `wayfinder`.** Se a sua `code-review` ou exploração revelar um bug pontual (ex.: tratamento de borda em `ReservaService`) ao mesmo tempo em que você quer aprofundar outro módulo (ex.: `EventoService`/`LoteService`), use `triage` para registrar e confirmar que os conjuntos de arquivos não se cruzam; só então rode cada correção/refactor em um worktree isolado no T3 Code.

---

## Resumo de encerramento

Ao concluir as três missões deste capítulo, você terá percorrido o ciclo completo das skills de engenharia sobre uma codebase Java 25 / Spring Boot real:

- **Missão 1** cobriu especificação, fatiamento vertical e implementação test-first de um caso de uso transacional idempotente (`V3__...`, `Reserva.confirmar()`, `Idempotency-Key` e `ProblemDetail`).
- **Missão 2** exercitou planejamento com névoa (`wayfinder`), triagem, emissão de ingressos e prova objetiva de exclusão mútua sob Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()` + `CountDownLatch`).
- **Missão 3** fechou o ciclo com análise visual de arquitetura (`improve-codebase-architecture` + `codebase-design`), debugging científico (`diagnosing-bugs`), revisão em dois eixos (`code-review`) e melhoria contínua do ambiente (`retro`).

Consulte a pasta `mattpocock-skills-ptbr/` sempre que quiser inspecionar os detalhes internos de qualquer skill utilizada nestes exercícios.
