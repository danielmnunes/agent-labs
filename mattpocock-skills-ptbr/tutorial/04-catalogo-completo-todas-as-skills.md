# 04 — Catálogo completo de todas as 40 skills

Este capítulo é o guia de referência do monorepo. Aqui estão catalogadas **todas as 40 skills** traduzidas em `mattpocock-skills-ptbr/`, organizadas por fluxo de uso e acompanhadas de orientação prática, dependência de issue tracker e um prompt pronto para aplicar diretamente na **Plataforma de Eventos e Ingressos** (`app/` e `docs/`).

Você não precisa ler este arquivo de ponta a ponta antes de começar a praticar. Use a tabela-resumo na seção 2 para localizar a skill certa no momento em que o trabalho pedir e pule direto para a ficha dela.

---

## 1. Como ler e usar este catálogo

### Modos de invocação: `user-invoked` vs. `model-invoked`

Cada skill possui um `SKILL.md` com frontmatter YAML (`name`, `description` e, quando aplicável, `disable-model-invocation: true`). Isso define quem decide carregá-la:

| Modo | Como funciona | Como acionar na prática |
| --- | --- | --- |
| `user-invoked` | Traz `disable-model-invocation: true` no frontmatter do `SKILL.md`. O agente **não** carrega a skill por conta própria durante a conversa, evitando interrupções em decisões de fluxo (como virar spec, fatiar tickets ou iniciar retrospectiva). | Invoque explicitamente pelo comando slash (`/nome-da-skill`) ou mencionando `@nome-da-skill` na sua mensagem. |
| `model-invoked` | **Não** traz `disable-model-invocation: true`. O campo `description` fica visível no catálogo do agente a cada turno e ele decide carregar o `SKILL.md` automaticamente quando o contexto combina. | Basta descrever o pedido em linguagem natural (ou citar o nome da skill / palavra-gatilho, como TDD, code review, protótipo ou PR) para o agente carregá-la. |

> [!NOTE]
> **Divergência documentada entre `.tmp-inventory.json` e `SKILL.md`:** três skills experimentais de escrita (`writing-beats`, `writing-fragments` e `writing-shape`) constam como `model-invoked` no inventário inicial `.tmp-inventory.json`, mas possuem `disable-model-invocation: true` no próprio `SKILL.md` traduzido. Nas fichas abaixo, a invocação reflete o `SKILL.md` real (`/writing-beats`, `/writing-fragments`, `/writing-shape`), sinalizando essa diferença explicitamente.

### Convenção de issue tracker: local-first (`docs/`) vs. GitHub (`gh` CLI)

Várias skills de engenharia falam em "publicar no issue tracker" ou "buscar o ticket". O comportamento depende do que está configurado em `docs/agents/issue-tracker.md` (criado por `/setup-matt-pocock-skills`):

- **Neste monorepo (local-first em `docs/`):** [`docs/agents/issue-tracker.md`](../docs/agents/issue-tracker.md) define Markdown versionado junto do código como fonte da verdade — specs em [`docs/specs/`](../docs/specs/01-reserva-ingressos.md), tickets em [`docs/tickets/`](../docs/tickets/001-disponibilidade-e-reserva.md) e decisões arquiteturais em [`docs/decisions/`](../docs/decisions/01-reserva-ingressos.md). Não há board externo nem sincronização.
- **Padrão local alternativo do upstream (`.scratch/`):** quando `/setup-matt-pocock-skills` configura o template `issue-tracker-local.md` sem personalização de diretório, o agente usa `.scratch/<feature-slug>/spec.md` e `.scratch/<feature-slug>/issues/<NN>-<slug>.md`.
- **Trackers externos (`gh` / `glab` / Linear):** em repositórios ligados ao GitHub, as skills usam a CLI `gh` (`gh issue create`, `gh issue edit --add-blocked-by`, `gh pr create`, `gh label create`); no GitLab usam `glab`; em outros trackers seguem o doc configurado em `docs/agents/issue-tracker.md`.

Cada ficha abaixo informa exatamente se a skill depende de tracker/GitHub ou se opera de forma 100% independente.

---

## 2. Tabela-resumo: quando usar qual skill

| Skill | Fluxo / Categoria | Invocação | Resumo de 1 linha |
| --- | --- | --- | --- |
| [`ask-matt`](#ask-matt) | Getting Started | `user-invoked` (`/ask-matt`) | Roteador que indica qual skill ou fluxo usar para a situação atual. |
| [`setup-matt-pocock-skills`](#setup-matt-pocock-skills) | Getting Started | `user-invoked` (`/setup-matt-pocock-skills`) | Configura issue tracker, labels de triagem e layout de docs de domínio do repositório. |
| [`grill-with-docs`](#grill-with-docs) | The Main Flow | `user-invoked` (`/grill-with-docs`) | Entrevista implacável sobre uma ideia que também cria/atualiza `GLOSSARY.md` e ADRs. |
| [`to-spec`](#to-spec) | The Main Flow | `user-invoked` (`/to-spec`) | Sintetiza a conversa atual (sem entrevistar) em uma especificação formal no tracker. |
| [`to-tickets`](#to-tickets) | The Main Flow | `user-invoked` (`/to-tickets`) | Quebra um plano ou spec em fatias verticais tracer-bullet com arestas `Blocked by`. |
| [`implement`](#implement) | The Main Flow | `user-invoked` (`/implement`) | Implementa um ticket ou spec usando `/tdd`, commits e `/code-review` ao final. |
| [`code-review`](#code-review) | The Main Flow | `model-invoked` | Revisa mudanças desde um ponto fixo em dois eixos paralelos: Standards e Spec. |
| [`retro`](#retro) | The Main Flow | `user-invoked` (`/retro`) | Faz retrospectiva da sessão propondo melhorias no ambiente do agente, não no código. |
| [`wayfinder`](#wayfinder) | Shaping | `user-invoked` (`/wayfinder`) | Mapeia esforços grandes e nebulosos em um grafo de tickets de decisão no tracker. |
| [`prototype`](#prototype) | Shaping | `model-invoked` | Constrói código descartável de lógica ou UI para responder rápido a uma dúvida de design. |
| [`research`](#research) | Shaping | `model-invoked` | Delega a um subagente em background pesquisa em fontes primárias e gera um Markdown citado. |
| [`implement-spec`](#implement-spec) | Engineering | `user-invoked` (`/implement-spec`) | Orquestra todos os tickets de uma spec em paralelo por subagentes até uma integration branch. |
| [`triage`](#triage) | Engineering | `user-invoked` (`/triage`) | Conduz issues e PRs externos por papéis de triagem, verifica alegações e gera agent briefs. |
| [`diagnosing-bugs`](#diagnosing-bugs) | Engineering | `model-invoked` | Disciplina em 6 fases para bugs difíceis, centrada em construir um loop de reprodução apertado. |
| [`improve-codebase-architecture`](#improve-codebase-architecture) | Engineering | `user-invoked` (`/improve-codebase-architecture`) | Varre a codebase em busca de módulos rasos, gera relatório HTML e faz grilling do refactor. |
| [`wizard`](#wizard) | Engineering | `model-invoked` | Gera script bash interativo para passos manuais humanos (`.env`, dashboards, `gh secret`). |
| [`grill-me`](#grill-me) | Productivity Skills | `user-invoked` (`/grill-me`) | Entrevista implacável stateless para refinar um plano ou decisão sem gravar docs. |
| [`handoff`](#handoff) | Productivity Skills | `user-invoked` (`/handoff`) | Compacta o estado da conversa em um documento portátil no diretório temporário do SO. |
| [`teach`](#teach) | Productivity Skills | `user-invoked` (`/teach`) | Cria um workspace de ensino contínuo com missão, lições HTML, referências e registros. |
| [`to-questionnaire`](#to-questionnaire) | Productivity Skills | `user-invoked` (`/to-questionnaire`) | Transforma decisões bloqueadas em terceiros em um questionário Markdown assíncrono. |
| [`wait-what`](#wait-what) | Productivity Skills | `user-invoked` (`/wait-what`) | Pede ao agente para reexplicar a última mensagem com contexto claro e termos do `GLOSSARY.md`. |
| [`writing-for-agents`](#writing-for-agents) | Productivity Skills | `model-invoked` | Guia de estilo e mecânica para escrever skills, `AGENTS.md`, `CLAUDE.md` e docs apontados. |
| [`grilling`](#grilling) | Reference Skills | `model-invoked` | Primitiva pura de entrevista em rodadas pela fronteira de decisões da árvore de design. |
| [`domain-modeling`](#domain-modeling) | Reference Skills | `model-invoked` | Disciplina ativa de linguagem ubíqua para manter `GLOSSARY.md` e ADRs consistentes. |
| [`codebase-design`](#codebase-design) | Reference Skills | `model-invoked` | Vocabulário compartilhado de deep modules (`module`, `interface`, `depth`, `seam`, `adapter`). |
| [`tdd`](#tdd) | Reference Skills | `model-invoked` | Referência de red-green-refactor em fatias verticais testadas apenas em seams pré-acordadas. |
| [`pr`](#pr) | Reference Skills | `model-invoked` | Template padronizado de corpo de PR/MR com visual, evidência antes/depois e Merge Danger. |
| [`chief-of-staff`](#chief-of-staff) | In-Progress | `user-invoked` (`/chief-of-staff`) | Delega tarefas a subagentes e registra aprendizado durável em um wiki Markdown datado. |
| [`claude-handoff`](#claude-handoff) | In-Progress | `user-invoked` (`/claude-handoff`) | Gera resumo de handoff no temp do SO e inicia imediatamente um agente `claude --bg`. |
| [`loop-me`](#loop-me) | In-Progress | `user-invoked` (`/loop-me`) | Faz grilling focado em transformar rotinas repetitivas em specs de `workflows/*.md`. |
| [`perfect-docs`](#perfect-docs) | In-Progress | `model-invoked` | Define o alvo completo e checagens de CI para sites de documentação (Learn, Guides, Reference). |
| [`setup-ts-deep-modules`](#setup-ts-deep-modules) | In-Progress | `user-invoked` (`/setup-ts-deep-modules`) | Configura `dependency-cruiser` em repos TypeScript para impor deep modules por entry points. |
| [`software-factory`](#software-factory) | In-Progress | `user-invoked` (`/software-factory`) | Linguagem compartilhada para projetar fábricas autônomas de tickets, runners e git hosts. |
| [`writing-beats`](#writing-beats) | In-Progress | `user-invoked` (`/writing-beats`)* | Constrói artigos a partir de material bruto em beats estilo escolha-sua-aventura. |
| [`writing-fragments`](#writing-fragments) | In-Progress | `user-invoked` (`/writing-fragments`)* | Sessão de exploração para minerar fragmentos de texto brutos sem impor estrutura. |
| [`writing-shape`](#writing-shape) | In-Progress | `user-invoked` (`/writing-shape`)* | Transforma material bruto em artigo parágrafo por parágrafo, negociando cada formato. |
| [`git-guardrails-claude-code`](#git-guardrails-claude-code) | Misc | `model-invoked` | Instala hook `PreToolUse` no Claude Code bloqueando comandos git destrutivos. |
| [`migrate-to-shoehorn`](#migrate-to-shoehorn) | Misc | `model-invoked` | Migra asserções `as` em testes TypeScript para `@total-typescript/shoehorn`. |
| [`scaffold-exercises`](#scaffold-exercises) | Misc | `model-invoked` | Cria diretórios de exercícios (`problem/`, `solution/`, `explainer/`) com lint válido. |
| [`setup-pre-commit`](#setup-pre-commit) | Misc | `model-invoked` | Configura Husky, `lint-staged`, Prettier, typecheck e testes em projetos JS/TS. |

*\* Nota: `writing-beats`, `writing-fragments` e `writing-shape` têm `disable-model-invocation: true` em seus `SKILL.md` (invocação manual), embora figurem como `model-invoked` no `.tmp-inventory.json`.*

---

## 3. Catálogo completo por fluxo e categoria

---

### Getting Started

#### ask-matt

- **Invocação:** `/ask-matt` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Getting Started` (`repoCategory`: `engineering` | arquivos auxiliares: `PHASE-BOUNDARIES.md`, `agents/openai.yaml`)
- **Quando usar:** quando você não lembra qual skill ou sequência de skills se encaixa no estágio atual do trabalho — por exemplo, se deve abrir um `/wayfinder`, partir para `/grill-with-docs`, desviar para um protótipo ou decidir na fronteira de fase entre continuar, compactar ou usar `/handoff`.
- **Dependência de tracker / GitHub:** **Independente.** Não lê nem escreve no tracker; apenas orienta considerando se o repositório usa tracker local ou externo e cita `/setup-matt-pocock-skills` como pré-requisito quando necessário.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/ask-matt Quero adicionar à Plataforma de Eventos e Ingressos o fluxo de checkout/confirmação de reserva (transição ACTIVE -> CONFIRMED mencionada como fora de escopo em docs/specs/01-reserva-ingressos.md), incluindo pagamento simulado e validação da janela de venda do Lote (saleStart/saleEnd). Ainda tenho dúvidas sobre idempotência do pagamento e se devo quebrar isso em vários tickets em docs/tickets/. Qual caminho de skills devo seguir agora?
```

- **O que o agente produz:** uma recomendação objetiva do caminho no fluxo de skills (por exemplo, começar em `/grill-with-docs` para alinhar termos e eventual ADR, avaliar se a máquina de estados de checkout pede um `/prototype`, depois `/to-spec` e `/to-tickets`), lendo o `SKILL.md` das skills citadas antes de recomendar pular qualquer etapa.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/ask-matt/SKILL.md`](../mattpocock-skills-ptbr/ask-matt/SKILL.md)

---

#### setup-matt-pocock-skills

- **Invocação:** `/setup-matt-pocock-skills` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Getting Started` (`repoCategory`: `engineering` | arquivos auxiliares: `domain.md`, `issue-tracker-github.md`, `issue-tracker-gitlab.md`, `issue-tracker-local.md`, `triage-labels.md`, `agents/openai.yaml`)
- **Quando usar:** uma única vez ao preparar um repositório para as skills de engenharia, ou quando você quiser trocar o backend de issue tracker, revisar o mapeamento de labels de triagem ou configurar a leitura de `GLOSSARY.md` e ADRs.
- **Dependência de tracker / GitHub:** **Configura o tracker.** Detecta `git remote -v` e suporta GitHub (`gh` CLI, criando labels com `gh label create`), GitLab (`glab` CLI), outro tracker customizado ou **Markdown local** (como o configurado neste monorepo em [`docs/agents/issue-tracker.md`](../docs/agents/issue-tracker.md)).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/setup-matt-pocock-skills Inspecione este monorepo da Plataforma de Eventos e Ingressos (já temos docs/agents/issue-tracker.md, docs/specs/01-reserva-ingressos.md, docs/decisions/01-reserva-ingressos.md e docs/tickets/001..004.md). Quero manter o modo local-first em docs/ sem depender de GitHub remoto, conferir se falta docs/agents/domain.md para GLOSSARY.md e docs/decisions/, e gerar/atualizar o bloco ## Agent skills no AGENTS.md sem sobrescrever nossa convenção de docs/tickets/.
```

- **O que o agente produz:** um diagnóstico do estado atual do repositório, confirmação em rodadas curtas com você e a criação/atualização de `docs/agents/issue-tracker.md`, `docs/agents/domain.md`, `docs/agents/triage-labels.md` (se `triage` estiver instalada e você optar) e da seção `## Agent skills` em `CLAUDE.md` ou `AGENTS.md`.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/setup-matt-pocock-skills/SKILL.md`](../mattpocock-skills-ptbr/setup-matt-pocock-skills/SKILL.md)

---

### The Main Flow

#### grill-with-docs

- **Invocação:** `/grill-with-docs` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** no início de qualquer feature ou mudança não trivial dentro de um repositório, para explorar a árvore de decisões por entrevista e já deixar rastro documental durável (glossário e ADRs) à medida que os conceitos fecham.
- **Dependência de tracker / GitHub:** **Independente de tracker externo.** Opera apenas com arquivos locais de domínio (`GLOSSARY.md` e ADRs em `docs/decisions/` neste monorepo ou `docs/adr/` por padrão), além de inspecionar o código em `app/`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/grill-with-docs Quero planejar a confirmação de reserva (checkout) e a validação da janela de venda (saleStart/saleEnd de Lote.java) na Plataforma de Eventos e Ingressos. Leia antes docs/specs/01-reserva-ingressos.md, docs/decisions/01-reserva-ingressos.md, Reserva.java e ReservaService.java. Faça o grilling em rodadas e registre termos novos no GLOSSARY.md (e ADR em docs/decisions/ só se surgir uma decisão difícil de reverter).
```

- **O que o agente produz:** uma entrevista estruturada em rodadas numeradas com respostas recomendadas (investigando fatos no código por conta própria), consolidando um entendimento compartilhado e atualizando `GLOSSARY.md` / ADRs em `docs/decisions/` quando houver decisões arquiteturais relevantes.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/grill-with-docs/SKILL.md`](../mattpocock-skills-ptbr/grill-with-docs/SKILL.md)

---

#### to-spec

- **Invocação:** `/to-spec` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** logo após alinhar uma feature (por exemplo, depois de `/grill-with-docs`), quando você quer transformar o contexto já discutido em uma especificação estruturada sem passar por outra entrevista.
- **Dependência de tracker / GitHub:** **Depende do tracker configurado** em `docs/agents/issue-tracker.md`. No GitHub/GitLab/Linear publica uma issue marcada com `ready-for-agent`; neste monorepo local-first, grava a spec em `docs/specs/NN-slug-em-portugues.md` seguindo o padrão de [`docs/specs/01-reserva-ingressos.md`](../docs/specs/01-reserva-ingressos.md).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/to-spec Sintetize o que acabamos de fechar sobre confirmação de reserva (POST /api/reservations/{id}/confirm) e validação de saleStart/saleEnd em POST /api/batches/{batchId}/reservations. Confirme comigo a seam mais alta (MockMvc sobre ReservaController e LoteController, preservando o contrato RFC 9457 de ApiExceptionHandler) e publique a spec em docs/specs/02-confirmacao-e-janela-venda.md seguindo o template e a rastreabilidade de docs/specs/01-reserva-ingressos.md.
```

- **O que o agente produz:** proposta e validação das seams de teste com você e geração da spec completa (Problema, Solução, Histórias de usuário, Decisões de implementação sem snippets frágeis, Decisões de teste com prior art em `ReservaApiIntegrationTest`/`LoteApiIntegrationTest`, Fora de escopo) salva no tracker (`docs/specs/`).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/to-spec/SKILL.md`](../mattpocock-skills-ptbr/to-spec/SKILL.md)

---

#### to-tickets

- **Invocação:** `/to-tickets` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você já tem uma spec ou plano fechado e quer dividi-lo em fatias verticais (*tracer bullets*) pequenas o bastante para caber em uma janela de contexto limpa, com dependências explícitas em `Blocked by`.
- **Dependência de tracker / GitHub:** **Depende do tracker configurado** em `docs/agents/issue-tracker.md`. No GitHub usa `gh issue create --blocked-by` e sub-issues; no Linear usa bloqueios nativos; neste monorepo local-first cria arquivos sequenciais `docs/tickets/NNN-slug-em-portugues.md` (como `001`..`004`) com os campos `Status`, `Blocked by`, `Parent` e `Acceptance criteria`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/to-tickets Quebre a spec docs/specs/01-reserva-ingressos.md (ou nossa spec mais recente em docs/specs/) em tickets tracer-bullet seguindo as convenções de docs/agents/issue-tracker.md. Antes de gravar os arquivos em docs/tickets/, me mostre a lista numerada com Título, Blocked by e o comportamento ponta a ponta de cada fatia para eu aprovar a granularidade.
```

- **O que o agente produz:** uma proposta iterativa da quebra em fatias verticais (validada com você antes da publicação) e, após aprovação, um arquivo Markdown por ticket em `docs/tickets/NNN-*.md` (ou issues no tracker externo) com arestas `Blocked by` e critérios de aceite testáveis.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/to-tickets/SKILL.md`](../mattpocock-skills-ptbr/to-tickets/SKILL.md)

---

#### implement

- **Invocação:** `/implement` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** para implementar um único ticket desbloqueado ou uma spec pequena em uma sessão limpa, conduzindo TDD nas seams acordadas, rodando os testes, fazendo commit e fechando com `/code-review`.
- **Dependência de tracker / GitHub:** **Usa o tracker quando recebe referência de ticket.** Lê o ticket/spec no tracker configurado (`docs/tickets/NNN-*.md` localmente, ou `gh issue view` / `glab` / Linear) e declara o título antes de começar; se você passar o escopo direto na conversa, funciona sem tracker.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/implement Pegue o próximo ticket desbloqueado em docs/tickets/ (ou execute novamente o escopo de docs/tickets/002-consulta-e-cancelamento.md para adicionar paginação ou filtro, caso exista um novo ticket Todo). Confirme comigo as seams de teste em ReservaController e ReservaService, aplique TDD, rode a suíte com .\gradlew.bat test em app/ e finalize com /code-review.
```

- **O que o agente produz:** atualização do código de produção e testes em `app/` guiada por ciclos red-green de `/tdd`, verificação completa da suíte de testes, commit no branch atual e relatório de revisão em dois eixos via `/code-review` (com eventuais correções commitadas por cima).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/implement/SKILL.md`](../mattpocock-skills-ptbr/implement/SKILL.md)

---

#### code-review

- **Invocação:** `code-review` (`model-invoked` — carregada automaticamente pelo contexto ao pedir revisão de branch, diff ou PR)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** sempre que quiser revisar alterações desde um ponto fixo (`main`, commit, tag ou `HEAD~N`) sem deixar o viés de implementação mascarar desvios de spec ou de padrão do repositório.
- **Dependência de tracker / GitHub:** **Leitura opcional do tracker.** Usa `git diff --merge-base <ponto-fixo>` e `git log`; tenta localizar a spec de origem por referências `#123` / `!67` no tracker configurado (via `docs/agents/issue-tracker.md`) ou diretamente por arquivos locais em `docs/specs/`, `specs/` ou `.scratch/`. Se não houver spec, o subagente de Spec registra `"no spec available"`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Revise minhas mudanças na branch atual desde main ("review since main") comparando contra a spec docs/specs/01-reserva-ingressos.md e a decisão docs/decisions/01-reserva-ingressos.md. Verifique aderência aos padrões de ApiExceptionHandler (RFC 9457), LoteRepository (UPDATE condicional) e ReservaConcorrenciaTest.
```

- **O que o agente produz:** dois subagentes paralelos em contexto limpo cujos relatórios são exibidos lado a lado sob `## Standards` (conformidade com padrões e convenções do repo) e `## Spec` (requisitos ausentes, *scope creep* ou implementação incorreta citando linhas da spec), encerrando com contagem e pior achado por eixo.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/code-review/SKILL.md`](../mattpocock-skills-ptbr/code-review/SKILL.md)

---

#### retro

- **Invocação:** `/retro` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `The Main Flow` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** ao fim de uma entrega (e principalmente quando o agente patinou, demorou para achar arquivos ou cometeu erros evitáveis), para transformar atritos da sessão em melhorias concretas no ambiente (checagens, ponteiros, padrões de código, ferramentas).
- **Dependência de tracker / GitHub:** **Independente.** Lê os logs/histórico da sessão e os arquivos de configuração/checagem do repositório (`app/build.gradle.kts`, `AGENTS.md`, hooks, docs), usando `writing-for-agents` para guiar sugestões de direcionamento.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/retro Analise esta última sessão em que trabalhamos em ReservaService, LoteRepository e V2__create_reservations.sql. Quais falhas mecânicas poderiam virar checagens determinísticas no Gradle ou hooks, onde faltaram ponteiros de navegação entre docs/decisions/01-reserva-ingressos.md e app/, e o que devemos ajustar no ambiente do agente antes do próximo ciclo?
```

- **O que o agente produz:** uma lista priorizada por gravidade de candidatos de melhoria no ambiente (Navegação, Checagens automatizadas, Padrões de código, `AGENTS.md` global, Economia de ferramentas, No-ops, Acesso à informação), separando claramente o que deve virar guardrail determinístico do que é decisão de julgamento para revisão.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/retro/SKILL.md`](../mattpocock-skills-ptbr/retro/SKILL.md)

---

### Shaping

#### wayfinder

- **Invocação:** `/wayfinder` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Shaping` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando chega uma iniciativa grande e nebulosa demais para uma única sessão ou para `/to-spec` direto (muitas perguntas em aberto e "névoa de guerra"), exigindo um mapa compartilhado de **tickets de decisão** (`research`, `prototype`, `grilling`, `task`) antes da execução.
- **Dependência de tracker / GitHub:** **Depende do tracker configurado** (ou usa Markdown local por padrão se nenhum estiver definido). No GitHub cria uma issue `wayfinder:map` e sub-issues com labels `wayfinder:<type>` via `gh`; localmente cria um mapa e tickets filhos com `Blocked by` e `Status: claimed`/`resolved` (ex.: em `.scratch/<effort>/map.md` ou diretório local equivalente em `docs/`).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/wayfinder Quero evoluir a Plataforma de Eventos e Ingressos para suportar checkout com gateway de pagamento assíncrono, emissão de ingressos com QR Code, cancelamento parcial e política de reembolso, mas há muita névoa técnica e de negócio. Trace apenas o mapa compartilhado usando o tracker local em Markdown (sem começar a implementar código em app/), destacando os primeiros tickets de research e grilling na fronteira.
```

- **O que o agente produz:** no modo "Traçar o mapa", fixa o destino com `/grilling` + `/domain-modeling`, cria o mapa (`Destination`, `Notes`, `Decisions so far`, `Not yet specified`), gera os primeiros tickets de decisão ligados por `Blocked by` e dispara subagentes paralelos de `/research` para tickets de pesquisa na fronteira; em sessões seguintes, resolve um ticket da fronteira por vez.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/wayfinder/SKILL.md`](../mattpocock-skills-ptbr/wayfinder/SKILL.md)

---

#### prototype

- **Invocação:** `prototype` (`model-invoked` — carregada automaticamente quando você pede um protótipo descartável para validar estado, lógica ou UI)
- **Fluxo / Categoria:** `Shaping` (`repoCategory`: `engineering` | arquivos auxiliares: `LOGIC.md`, `UI.md`, `agents/openai.yaml`)
- **Quando usar:** durante o refinamento de uma ideia, quando uma pergunta sobre máquina de estados, concorrência ou interface visual é difícil de resolver só conversando e precisa de código executável descartável para provar o comportamento.
- **Dependência de tracker / GitHub:** **Independente na execução; ponteiro opcional ao finalizar.** O protótipo roda localmente em memória (HTML único ou runner do projeto); ao concluir, a skill orienta commitar o protótipo em branch descartável (`prototype/<name>`) e opcionalmente deixar o ponteiro na issue de implementação.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Construa um protótipo descartável de lógica (não altere ainda as classes de produção em app/) para testar se faz sentido estender ReservaStatus (ACTIVE, CONFIRMED, CANCELLED, EXPIRED) com um estado intermediário PAYMENT_PENDING e expiração em duas fases quando o webhook de pagamento atrasar. Mostre o estado completo da reserva e do available_quantity do Lote após cada transição.
```

- **O que o agente produz:** um artefato descartável e claramente marcado como protótipo, trivial de rodar em memória sem persistência real (conforme `LOGIC.md` ou `UI.md`), exibindo o estado completo a cada ação para validar a decisão antes de incorporá-la ao código real.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/prototype/SKILL.md`](../mattpocock-skills-ptbr/prototype/SKILL.md)

---

#### research

- **Invocação:** `research` (`model-invoked` — carregada automaticamente quando você delega investigação em fontes primárias ou coleta de fatos de docs/APIs)
- **Fluxo / Categoria:** `Shaping` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você precisa reunir fatos confiáveis direto de fontes primárias (código-fonte, docs oficiais, specs, configurações do projeto) sem poluir a janela de contexto principal nem interromper seu raciocínio atual.
- **Dependência de tracker / GitHub:** **Independente.** Um subagente em background investiga as fontes primárias e grava um arquivo Markdown local no repositório citando a fonte de cada afirmação.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Pesquise em background contra fontes primárias (Spring Boot 4.2.0, Hibernate/JPA em app/build.gradle.kts, application.properties e docs oficiais) como `spring.threads.virtual.enabled=true` interage com pool de conexões HikariCP e transações JDBC no H2 durante corridas como a de ReservaConcorrenciaTest. Salve os achados citando cada fonte em docs/research/virtual-threads-hikari-h2.md.
```

- **O que o agente produz:** delega a pesquisa a um subagente em contexto novo e grava um documento Markdown estruturado no repositório (seguindo a convenção local ou local sugerido) onde cada afirmação é rastreável à sua fonte primária.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/research/SKILL.md`](../mattpocock-skills-ptbr/research/SKILL.md)

---

### Engineering

#### implement-spec

- **Invocação:** `/implement-spec` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Engineering` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você já tem uma spec e o grafo de tickets prontos (resultado de `/to-spec` + `/to-tickets`) e quer orquestrar a entrega completa da spec em uma única execução, disparando subagentes em paralelo para os tickets desbloqueados da fronteira.
- **Dependência de tracker / GitHub:** **Depende do tracker configurado** em `docs/agents/issue-tracker.md` (lê a spec e o grafo `Blocked by` de `docs/tickets/`, `.scratch/`, GitHub `gh`, GitLab `glab` ou Linear). Também usa git worktrees, uma `integration branch` e abre draft PR via `gh`/`glab` quando o fluxo do tracker encerra trabalho por PR.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/implement-spec Orquestre a implementação de uma nova spec docs/specs/02-confirmacao-e-janela-venda.md usando os tickets em docs/tickets/005..008.md como grafo de tarefas. Crie uma integration branch, dispare subagentes implementadores em paralelo para a fronteira desbloqueada usando TDD em app/, faça merge na integration branch conforme concluírem e rode /code-review ao final.
```

- **O que o agente produz:** notas de exploração (quando necessárias), uma integration branch reunindo os worktrees de cada ticket implementado via `/tdd`, atualização de status dos tickets conforme o tracker e revisão final consolidada na integration branch (e draft PR, se aplicável).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/implement-spec/SKILL.md`](../mattpocock-skills-ptbr/implement-spec/SKILL.md)

---

#### triage

- **Invocação:** `/triage` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Engineering` (`repoCategory`: `engineering` | arquivos auxiliares: `AGENT-BRIEF.md`, `OUT-OF-SCOPE.md`, `agents/openai.yaml`)
- **Quando usar:** para triar pedidos, bugs, melhorias ou PRs externos na fila do projeto: listar o que precisa de atenção, checar se já existe na codebase ou em `.out-of-scope/`, reproduzir o problema, fazer grilling se faltar detalhe e produzir briefs prontos para agente (`ready-for-agent`).
- **Dependência de tracker / GitHub:** **Fortemente ligada ao tracker configurado.** No GitHub consulta e edita issues/PRs com `gh` (`gh issue list`, `gh pr view`, `gh pr diff`, labels mapeadas em `docs/agents/triage-labels.md`); no GitLab usa `glab`; em modo local opera sobre os arquivos de ticket e suas linhas `Status:` (e `.out-of-scope/*.md` para rejeições).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/triage Analise este relato de bug recebido para o endpoint GET /api/reservations/{id}: "quando duas requisições simultâneas consultam uma reserva ACTIVE vencida, a disponibilidade do lote é devolvida duas vezes". Verifique contra ReservaService.consultar, ReservaRepository.alterarStatusSeAtual e docs/decisions/01-reserva-ingressos.md se o comportamento já está protegido por CAS ou se falta algum caso de borda, recomende categoria/estado e monte um agent brief se for válido.
```

- **O que o agente produz:** diagnóstico de redundância/escopo contra o código e `.out-of-scope/`, verificação reproduzível da alegação, recomendação de categoria (`bug`/`enhancement`) e estado (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`), além de comentário padronizado com aviso de IA e agent brief durável quando aplicável.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/triage/SKILL.md`](../mattpocock-skills-ptbr/triage/SKILL.md)

---

#### diagnosing-bugs

- **Invocação:** `diagnosing-bugs` (`model-invoked` — carregada automaticamente ao relatar erro, falha intermitente, comportamento quebrado ou lentidão e pedir diagnóstico/debug)
- **Fluxo / Categoria:** `Engineering` (`repoCategory`: `engineering` | arquivos auxiliares: `agents/openai.yaml`, `scripts/hitl-loop.template.sh`)
- **Quando usar:** diante de bugs difíceis, não determinísticos ou regressões de performance em que ler código no olho não basta — especialmente quando você precisa isolar uma condição de corrida, erro de transação ou inconsistência de schema.
- **Dependência de tracker / GitHub:** **Independente.** Tudo acontece localmente (testes, scripts HTTP/`curl`, bisseção, instrumentação `[DEBUG-...]`, limpeza final); opcionalmente registra a hipótese vencedora na mensagem de commit ou PR.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Diagnostique este bug na Plataforma de Eventos e Ingressos: após chamar DELETE /api/reservations/{id} em uma reserva expirada cujo expires_at é exatamente igual ao Clock atual, o teste intermitente às vezes retorna 204 em vez de 410 Gone e não devolve a quantidade ao Lote. Construa primeiro um loop de feedback vermelho em ReservaApiIntegrationTest usando MutableClock, minimize a reprodução, ache a causa raiz e só então corrija com teste de regressão.
```

- **O que o agente produz:** execução disciplinada das 6 fases (Loop de feedback apertado → Reproduzir e minimizar → Hipóteses → Instrumentação temporária → Teste de regressão + correção → Limpeza removendo logs `[DEBUG-...]` e provando que o loop original ficou verde), respeitando redação de eventuais segredos.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/diagnosing-bugs/SKILL.md`](../mattpocock-skills-ptbr/diagnosing-bugs/SKILL.md)

---

#### improve-codebase-architecture

- **Invocação:** `/improve-codebase-architecture` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Engineering` (`repoCategory`: `engineering` | arquivos auxiliares: `HTML-REPORT.md`, `agents/openai.yaml`)
- **Quando usar:** quando a codebase acumula módulos rasos, indireções excessivas ou costuras difíceis de testar e você quer mapear oportunidades concretas de *deepening* sem quebrar ADRs existentes, escolhendo depois qual candidato refatorar.
- **Dependência de tracker / GitHub:** **Independente.** Lê `git log`, `GLOSSARY.md` e ADRs (`docs/decisions/` ou `docs/adr/`), dispara subagente explorador, gera um relatório HTML local e depois roda `/grilling` + `/domain-modeling` sobre o candidato que você escolher.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/improve-codebase-architecture Varra app/src/main/java/br/dev/eventos/ (focando em ReservaService, LoteService, EventoService, LoteRepository e controllers) aplicando o vocabulário de codebase-design e respeitando docs/decisions/01-reserva-ingressos.md. Gere o relatório HTML visual listando candidatos de deepening e pergunte qual quero explorar antes de propor interfaces.
```

- **O que o agente produz:** um relatório HTML visual (seguindo `HTML-REPORT.md`) com cards de candidatos, diagramas Antes/Depois, benefícios em *locality* e *leverage*, badges de força da recomendação (`Strong`, `Worth exploring`, `Speculative`) e indicação da recomendação principal, seguido de sessão de grilling sobre o candidato escolhido.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/improve-codebase-architecture/SKILL.md`](../mattpocock-skills-ptbr/improve-codebase-architecture/SKILL.md)

---

#### wizard

- **Invocação:** `wizard` (`model-invoked` — carregada automaticamente quando surge um procedimento manual que só um humano pode executar, como configurar credenciais, dashboards externos ou secrets de CI)
- **Fluxo / Categoria:** `Engineering` (`repoCategory`: `engineering` | arquivos auxiliares: `template.sh`, `agents/openai.yaml`)
- **Quando usar:** quando um setup ou cutover exige passos manuais inevitáveis no navegador ou em provedores externos (ex.: criar chaves em gateway de pagamento, configurar variáveis em `.env` e secrets de CI), para não reexplicar o passo a passo toda vez.
- **Dependência de tracker / GitHub:** **Opcional com GitHub CLI (`gh`).** O `template.sh` traz helpers para `.env` local e também para `gh secret` / `gh variable` (se o projeto usar GitHub Actions); em uso 100% local, grava apenas nos arquivos `.env` sem exigir GitHub.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Precisamos preparar um wizard interativo em scripts/setup-pagamento-sandbox.sh para o time configurar localmente no .env (e, se houver GitHub Actions, via gh secret) as credenciais de um provedor sandbox de pagamento e a variável APP_RESERVAS_EXPIRACAO usada por ReservaService em app/src/main/resources/application.properties. Liste os estágios primeiro para eu confirmar antes de gerar o script a partir do template.sh.
```

- **O que o agente produz:** levantamento prévio dos estágios e valores esperados, confirmação da jornada de telas/URLs com você, criação do script bash baseado em `template.sh` (com `open_url`, `ask_secret`, `write_env`, `set_secret` quando aplicável), validação estática (`bash -n` / `shellcheck`) e instruções de execução.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/wizard/SKILL.md`](../mattpocock-skills-ptbr/wizard/SKILL.md)

---

### Productivity Skills

#### grill-me

- **Invocação:** `/grill-me` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** para estressar uma ideia, plano ou arquitetura em rodadas implacáveis de perguntas **sem criar nem editar arquivos de documentação** (`stateless`), ideal para decisões rápidas ou fora de um repositório estruturado. (Quando você *quiser* deixar rastro em `GLOSSARY.md` e ADRs no repo, prefira `/grill-with-docs`.)
- **Dependência de tracker / GitHub:** **Independente.** Apenas aciona a primitiva `/grilling` em conversa.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/grill-me Antes de decidir se vale adicionar @Scheduled para expiração automática de reservas na Plataforma de Eventos e Ingressos (atualmente fora de escopo em docs/specs/01-reserva-ingressos.md e feita via ReservaService.expirarVencidas()), me entreviste em rodadas sobre locks distribuídos, impacto no H2/Postgres, observabilidade e custo operacional, sem alterar nenhum arquivo ainda.
```

- **O que o agente produz:** uma sequência de rodadas de perguntas numeradas na fronteira da árvore de design (cada uma com resposta recomendada para aceitar com "sim"), fechando todos os ramos até atingir entendimento compartilhado sem escrever arquivos.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/grill-me/SKILL.md`](../mattpocock-skills-ptbr/grill-me/SKILL.md)

---

#### handoff

- **Invocação:** `/handoff` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** na transição entre sessões ou quando você quer passar o bastão para outro agente/colega/diretório (por exemplo, ao sair para construir um `/prototype` em outra janela, ou antes de encerrar uma janela com contexto cheio).
- **Dependência de tracker / GitHub:** **Independente.** Grava um documento Markdown portátil no diretório temporário do sistema operacional (`%TEMP%` no Windows ou `$TMPDIR`/`/tmp` no Unix), nunca dentro do workspace, referenciando specs/tickets/commits por caminho sem duplicar conteúdo.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/handoff A próxima sessão vai implementar um novo ticket de listagem paginada de eventos em EventoController e EventoService preservando o contrato de ApiExceptionHandler. Gere o documento de handoff no %TEMP% referenciando docs/specs/01-reserva-ingressos.md, EventoApiIntegrationTest e as skills sugeridas (/implement e /tdd), sem copiar trechos longos dos arquivos.
```

- **O que o agente produz:** um arquivo Markdown datado no diretório temporário do SO contendo o estado atual verificável, ponteiros de contexto para arquivos/artefatos relevantes, alertas para checar estado vivo antes de agir, segredos redigidos e a seção `suggested skills` para a próxima sessão.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/handoff/SKILL.md`](../mattpocock-skills-ptbr/handoff/SKILL.md)

---

#### teach

- **Invocação:** `/teach` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `LEARNING-RECORD-FORMAT.md`, `MISSION-FORMAT.md`, `RESOURCES-FORMAT.md`, `agents/openai.yaml`)
- **Quando usar:** quando você quer aprender um tema em profundidade ao longo de múltiplas sessões com estado persistente no diretório atual — unindo missão pessoal, fontes primárias, lições interativas em HTML, materiais de referência e registros de aprendizado.
- **Dependência de tracker / GitHub:** **Independente.** Opera inteiramente no workspace local criando e mantendo `MISSION.md`, `RESOURCES.md`, `NOTES.md`, `./lessons/*.html`, `./reference/*.html`, `./learning-records/*.md` e `./assets/*`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/teach Quero usar o código real de app/ (especialmente ReservaService, LoteRepository, V2__create_reservations.sql e ReservaConcorrenciaTest) como estudo de caso para aprender concorrência em bancos SQL, Compare-And-Swap (CAS) e Virtual Threads do Java 25 ao longo de várias sessões. Monte o workspace de ensino em uma pasta dedicada (ex.: study-concorrencia/) começando por MISSION.md e RESOURCES.md.
```

- **O que o agente produz:** estrutura inicial de aprendizado alinhada à sua missão (`MISSION.md`, `RESOURCES.md`), lições HTML autocontidas em `./lessons/`, fichas rápidas em `./reference/*.html` e registros incrementais em `./learning-records/0001-*.md` calibrados para sua zona de desenvolvimento proximal.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/teach/SKILL.md`](../mattpocock-skills-ptbr/teach/SKILL.md)

---

#### to-questionnaire

- **Invocação:** `/to-questionnaire` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando o bloqueio não está no código nem em você, mas no conhecimento de outra pessoa (PM, jurídico, financeiro, DBA, cliente) que precisa responder de forma assíncrona ou em uma reunião rápida.
- **Dependência de tracker / GitHub:** **Independente.** Gera um arquivo local `to-questionnaire-<slug>.md` no diretório atual; as respostas depois podem alimentar `/grill-with-docs` ou `/to-spec`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/to-questionnaire Preciso definir com o time de produto e financeiro as regras de janela de expiração (hoje PT10M em app.reservas.expiracao), limite máximo de ingressos por reserva em POST /api/batches/{batchId}/reservations e política de estorno após confirmação antes de escrever a próxima spec em docs/specs/. Faça primeiro as duas perguntas de envio (para quem vai e o que preciso de volta) e gere to-questionnaire-regras-checkout.md.
```

- **O que o agente produz:** após duas trocas rápidas para mapear destinatário e decisões necessárias, cria `to-questionnaire-<slug>.md` estruturado por tema, ordenado por prioridade, com contexto enxuto, espaço direto para resposta e nota de *"Por que isso importa"* onde necessário.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/to-questionnaire/SKILL.md`](../mattpocock-skills-ptbr/to-questionnaire/SKILL.md)

---

#### wait-what

- **Invocação:** `/wait-what` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** no meio de qualquer conversa (inclusive dentro de outras skills como `/grilling` ou `/improve-codebase-architecture`) quando a última resposta do agente ficou densa, confusa ou cheia de jargão e você quer que ele reformule tudo de forma cristalina.
- **Dependência de tracker / GitHub:** **Independente.** Lê apenas `GLOSSARY.md` (ou `GLOSSARY-MAP.md` se houver) caso existam no repositório para manter linguagem ubíqua.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/wait-what Não ficou claro por que você sugeriu manter GET /api/reservations/{id} fazendo expiração preguiçosa com noRollbackFor em ReservaService.consultar e ao mesmo tempo falou em seam de repositório. Explique de novo com contexto do nosso fluxo de reserva e usando os termos exatos de docs/decisions/01-reserva-ingressos.md.
```

- **O que o agente produz:** uma reapresentação da última explicação em linguagem direta, simples e contextualizada (inspirada em ASD-STE100 Simplified Technical English e no vocabulário do domínio do projeto), eliminando saltos lógicos.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/wait-what/SKILL.md`](../mattpocock-skills-ptbr/wait-what/SKILL.md)

---

#### writing-for-agents

- **Invocação:** `writing-for-agents` (`model-invoked` — carregada automaticamente ao criar/editar skills, `AGENTS.md`, `CLAUDE.md` ou docs consumidos por agentes; também chamada internamente por `/retro`)
- **Fluxo / Categoria:** `Productivity Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `SKILL-MECHANICS.md`, `agents/openai.yaml`)
- **Quando usar:** sempre que for redigir ou podar instruções para agentes — avaliando ponteiros de contexto, *context load* vs. *cognitive load*, hierarquia da informação, palavras principais, formulação positiva e remoção de *no-ops*.
- **Dependência de tracker / GitHub:** **Independente.** Referência editorial aplicável a qualquer arquivo de instrução local do repositório.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Revise o arquivo docs/agents/issue-tracker.md (e rascunhe um AGENTS.md enxuto na raiz apontando para app/ e docs/) seguindo writing-for-agents: corte no-ops, garanta ponteiros de contexto claros para docs/specs/01-reserva-ingressos.md e docs/decisions/01-reserva-ingressos.md e separe o que deve ficar inline do que deve ser referência revelada sob demanda.
```

- **O que o agente produz:** revisão ou redação de documentos para agentes com ponteiros de contexto afiados no topo, steps ordenados, ausência de duplicações/sedimentação e frontmatter adequado (consultando `SKILL-MECHANICS.md` quando o alvo for uma skill).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/writing-for-agents/SKILL.md`](../mattpocock-skills-ptbr/writing-for-agents/SKILL.md)

---

### Reference Skills

#### grilling

- **Invocação:** `grilling` (`model-invoked` — carregada automaticamente quando você usa frases-gatilho de "grill" ou como primitiva interna de `/grill-me`, `/grill-with-docs`, `/triage`, `/wayfinder` e `/improve-codebase-architecture`)
- **Fluxo / Categoria:** `Reference Skills` (`repoCategory`: `productivity` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você quer exclusivamente o motor de entrevista implacável por árvore de design — rodadas apenas com perguntas cuja dependência anterior já foi resolvida, onde o agente investiga fatos no código sozinho e só pergunta decisões a você.
- **Dependência de tracker / GitHub:** **Independente.** Opera apenas no diálogo da sessão.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Faça grilling comigo sobre a ideia de permitir atualizar a quantidade de uma reserva ACTIVE (PATCH /api/reservations/{id}) sem cancelar e recriar. Investigue primeiro LoteRepository e ReservaService.java para não me perguntar fatos do código, e faça apenas as perguntas da fronteira atual com sua resposta recomendada em cada uma.
```

- **O que o agente produz:** rodadas estruturadas no formato `❓ **Q1** ... ➡️ <resposta recomendada>`, expandindo a fronteira da árvore de decisões conforme você responde, sem agir nem assumir premissas ocultas até o entendimento completo.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/grilling/SKILL.md`](../mattpocock-skills-ptbr/grilling/SKILL.md)

---

#### domain-modeling

- **Invocação:** `domain-modeling` (`model-invoked` — carregada automaticamente ao discutir terminologia de domínio, `GLOSSARY.md` ou ADRs; também chamada por `/grill-with-docs`, `/triage`, `/wayfinder` e `/improve-codebase-architecture`)
- **Fluxo / Categoria:** `Reference Skills` (`repoCategory`: `engineering` | arquivos auxiliares: `ADR-FORMAT.md`, `GLOSSARY-FORMAT.md`, `agents/openai.yaml`)
- **Quando usar:** quando termos de negócio estão vagos ou divergindo do código (ex.: misturar "lote" com "evento", "reserva vencida" com "cancelada", "disponibilidade" com "capacidade"), exigindo alinhar o glossário e registrar decisões duráveis.
- **Dependência de tracker / GitHub:** **Independente de tracker externo.** Atualiza `GLOSSARY.md` (ou `GLOSSARY-MAP.md`) e ADRs locais (`ADR-FORMAT.md` usa `docs/adr/`, enquanto neste monorepo [`docs/agents/issue-tracker.md`](../docs/agents/issue-tracker.md) define `docs/decisions/` como caminho oficial).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Modele o domínio atual da Plataforma de Eventos e Ingressos cruzando docs/specs/01-reserva-ingressos.md, Evento.java, Lote.java e Reserva.java. Afie termos difusos (como "disponibilidade", "janela de venda", "reserva vencida" vs. "expirada" e "estorno") e crie um GLOSSARY.md na raiz seguindo GLOSSARY-FORMAT.md, sem detalhes de implementação; só proponha novo ADR em docs/decisions/ se encontrarmos uma decisão ainda não registrada em 01-reserva-ingressos.md.
```

- **O que o agente produz:** confrontação de inconsistências entre código e conversa com cenários concretos de borda, criação/atualização imediata de `GLOSSARY.md` e criação criteriosa de ADRs (somente quando difíceis de reverter, surpreendentes sem contexto e fruto de trade-off real).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/domain-modeling/SKILL.md`](../mattpocock-skills-ptbr/domain-modeling/SKILL.md)

---

#### codebase-design

- **Invocação:** `codebase-design` (`model-invoked` — carregada automaticamente ao projetar interfaces de módulos, decidir seams ou buscar oportunidades de *deepening*; também referenciada por `/tdd`, `/improve-codebase-architecture` e `/setup-ts-deep-modules`)
- **Fluxo / Categoria:** `Reference Skills` (`repoCategory`: `engineering` | arquivos auxiliares: `DEEPENING.md`, `DESIGN-IT-TWICE.md`, `agents/openai.yaml`)
- **Quando usar:** sempre que estiver decidindo onde colocar uma *seam* ou como desenhar a interface de um módulo para maximizar *leverage* para quem chama, *locality* para quem mantém e testabilidade sem mocks frágeis.
- **Dependência de tracker / GitHub:** **Independente.** Atua como vocabulário técnico e referência de design (`module`, `interface`, `implementation`, `depth`, `seam`, `adapter`, `leverage`, `locality`).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Usando o vocabulário exato de codebase-design (e o padrão de DESIGN-IT-TWICE.md), avalie as seams atuais entre ReservaController, ReservaService, LoteRepository e ReservaRepository. Faz sentido extrair um adapter de pagamento ou manter um módulo mais profundo antes de implementar o checkout? Compare duas interfaces alternativas em depth, locality e posicionamento de seam.
```

- **O que o agente produz:** análise comparativa de design (inclusive com subagentes paralelos via `DESIGN-IT-TWICE.md` quando solicitado) usando estritamente os termos canônicos da skill e recomendando seams testáveis sem vazamento de implementação.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/codebase-design/SKILL.md`](../mattpocock-skills-ptbr/codebase-design/SKILL.md)

---

#### tdd

- **Invocação:** `tdd` (`model-invoked` — carregada automaticamente ao construir features ou corrigir bugs *test-first*, mencionar red-green-refactor ou escrever testes de integração; também chamada por `/implement` e `/implement-spec`)
- **Fluxo / Categoria:** `Reference Skills` (`repoCategory`: `engineering` | arquivos auxiliares: `mocking.md`, `tests.md`, `agents/openai.yaml`)
- **Quando usar:** durante toda implementação ou correção guiada por testes, garantindo fatias verticais (*tracer bullets*), asserções com fonte independente de verdade, respeito às *seams* acordadas e zero acoplamento a detalhes internos.
- **Dependência de tracker / GitHub:** **Independente.** Trabalha apenas no código e testes locais (consultando `GLOSSARY.md` e ADRs em `docs/decisions/`, se existirem).
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Use TDD (red-green-refactor em fatias verticais) para implementar uma validação de negócio em LoteService ou ReservaService: impedir POST /api/batches/{batchId}/reservations fora da janela [saleStart, saleEnd] do Lote, respondendo 409 via ApiExceptionHandler. Antes de escrever qualquer teste em ReservaApiIntegrationTest, me confirme a seam sob teste e os cenários de erro.
```

- **O que o agente produz:** proposta explícita das seams com nota do que cada uma captura/perde, confirmação prévia com você e execução disciplinada de ciclos 1-teste-falhando → código-mínimo-passando (consultando `tests.md` e `mocking.md` para evitar mocks de internos e testes tautológicos).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/tdd/SKILL.md`](../mattpocock-skills-ptbr/tdd/SKILL.md)

---

#### pr

- **Invocação:** `pr` (`model-invoked` — carregada automaticamente quando o agente redige o corpo de um Pull Request ou Merge Request)
- **Fluxo / Categoria:** `Reference Skills` (`repoCategory`: `engineering` | arquivos auxiliares: `CREDITS.md`, `agents/openai.yaml`)
- **Quando usar:** ao abrir ou atualizar um PR/MR para que o revisor entenda a mudança em segundos pelo menor visual necessário, veja evidência real de antes/depois e saiba o risco de rollback (*one-way* vs. *two-way door* e *blast radius*).
- **Dependência de tracker / GitHub:** **Voltada a Git host (`gh pr` / `glab mr`)**, mas o template Markdown gerado não exige CLI se você só quiser o texto para colar no navegador ou documentar uma entrega local.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Escreva o corpo de um PR para a entrega de reserva temporária implementada em ReservaController, ReservaService, LoteRepository, V2__create_reservations.sql e ReservaConcorrenciaTest (conforme docs/specs/01-reserva-ingressos.md). Inclua diagrama ou tree mínimo no Summary, evidência de execução do .\gradlew.bat test em Evidence e classifique o Merge Danger considerando a migração Flyway V2.
```

- **O que o agente produz:** um corpo de PR padronizado com `## Summary` (menor representação visual útil), `## Evidence` (antes/depois concreto de testes/saídas) e `## Merge Danger` (`Door: one-way` devido à migration `V2__create_reservations.sql` no schema validado pelo Hibernate, além do `Blast Radius`).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/pr/SKILL.md`](../mattpocock-skills-ptbr/pr/SKILL.md)

---

### In-Progress

> [!IMPORTANT]
> As 9 skills abaixo pertencem ao bucket experimental `in-progress` do repositório oficial do Matt Pocock. Elas não aparecem nos 6 grupos principais do `aihero.dev`, mas estão 100% traduzidas e disponíveis em `mattpocock-skills-ptbr/`.

#### chief-of-staff

- **Invocação:** `/chief-of-staff` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você quer um agente coordenador que mantém o contexto principal livre para conversar com você, delega toda execução pesada a subagentes em background (incluindo `/retro` periódico e pipelines `to-spec` → `to-tickets` → `implement-spec`) e mantém um **wiki Markdown datado** (`index.md` + páginas interligadas) com memória histórica entre sessões.
- **Dependência de tracker / GitHub:** **Indireta (quando delega fluxos de engenharia).** O wiki em si é 100% Markdown local; ao delegar `to-spec`, `to-tickets` ou `implement-spec`, os subagentes seguem o tracker configurado em `docs/agents/issue-tracker.md`.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/chief-of-staff Assuma a coordenação técnica da Plataforma de Eventos e Ingressos. Crie ou atualize um wiki em docs/wiki/ (com index.md) ingerindo as decisões já tomadas em docs/specs/01-reserva-ingressos.md e docs/decisions/01-reserva-ingressos.md (com datas e referência ao estado atual do repo), e delegue a um subagente em background uma varredura de cobertura entre os critérios CA-01..CA-20 e os testes em app/src/test/.
```

- **O que o agente produz:** delegação limpa com ponteiros de contexto para subagentes em background, resumo executivo focado em decisões para você e atualização histórica/datada das páginas e do `index.md` do wiki (operações *Ingerir*, *Consultar* e *Lint*).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/chief-of-staff/SKILL.md`](../mattpocock-skills-ptbr/chief-of-staff/SKILL.md)

---

#### claude-handoff

- **Invocação:** `/claude-handoff` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você usa a CLI do Claude Code (`claude`) e quer transferir a conversa atual diretamente para um novo agente em background (`claude --bg --name "..."`), sem copiar manualmente um resumo de `/handoff`.
- **Dependência de tracker / GitHub:** **Independente de tracker; específica da CLI `claude` (`claude --bg` / `claude agents`).** Salva o resumo no diretório temporário do SO e dispara o processo em background no diretório atual.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/claude-handoff Foco da próxima sessão: investigar se LoteService e EventoService precisam de paginação em GET /api/events e GET /api/events/{eventId}/batches sem quebrar EventoApiIntegrationTest nem LoteApiIntegrationTest. Gere o resumo com suggested skills (/grill-with-docs e /tdd) e dispare o agente em background nomeado "Paginar eventos e lotes".
```

- **O que o agente produz:** um arquivo de resumo no diretório temporário do SO (sem segredos e sem duplicar `docs/`) com `suggested skills` e a execução de `claude --bg --name "<nome descritivo>"` para assumir imediatamente a continuação da tarefa.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/claude-handoff/SKILL.md`](../mattpocock-skills-ptbr/claude-handoff/SKILL.md)

---

#### loop-me

- **Invocação:** `/loop-me` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você identifica rotinas recorrentes ("loops") no seu dia ou no ciclo de desenvolvimento e quer transformá-las, via grilling, em especificações executáveis e sem ambiguidade em `workflows/*.md` (definindo *Trigger*, *Checkpoint*, *Push right* e *Brief*).
- **Dependência de tracker / GitHub:** **Independente.** Opera localmente criando e mantendo `NOTES.md` e `workflows/*.md` no workspace.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/loop-me Quero especificar um workflow recorrente para sempre que um novo ticket em docs/tickets/ mudar para Status: Done: verificar se os critérios de aceite da spec em docs/specs/ foram marcados, rodar .\gradlew.bat test em app/ e gerar um brief curto para eu aprovar antes de atualizar o changelog/resumo do projeto. Entreviste-me até fechar o spec em workflows/pos-ticket-eventos.md.
```

- **O que o agente produz:** entrevista em rodadas pelo método de `/grilling` mirando o vocabulário de loops (`Trigger`, `Checkpoint`, `Push right`, `Brief`), atualização de `NOTES.md` com ferramentas/termos do seu ambiente e um spec pronto para implementação em `workflows/*.md`.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/loop-me/SKILL.md`](../mattpocock-skills-ptbr/loop-me/SKILL.md)

---

#### perfect-docs

- **Invocação:** `perfect-docs` (`model-invoked` — carregada automaticamente ao escrever, auditar ou reestruturar um site de documentação de biblioteca)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `examples.md`, `guides.md`, `learn.md`, `links.md`, `reference.md`, `style.md`, `agents/openai.yaml`)
- **Quando usar:** ao estruturar ou auditar documentação completa de biblioteca/SDK/API com *Quick starts*, *Learn* (ordem de grafo de aprendizagem sem *forward mentions*), *Guides*, *Reference* e checagens automatizadas de CI (exemplos compilados, cobertura, cross-links, links e redirects).
- **Dependência de tracker / GitHub:** **Independente.** Foca na estrutura e checagens dos arquivos de documentação e scripts de verificação em CI.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Audite a estrutura atual da pasta tutorial/ (00-visao-geral.md, 01-setup-e-arquitetura.md) e dos contratos HTTP da Plataforma de Eventos e Ingressos (EventoController, LoteController, ReservaController, ApiExceptionHandler) à luz de perfect-docs. Aponte onde há forward mentions (ex.: conceitos de concorrência ou RFC 9457 citados antes de sua casa), lacunas de Reference por endpoint e quais checagens automatizadas (links e exemplos) poderíamos adicionar.
```

- **O que o agente produz:** diagnóstico detalhado por seção (*Quick starts*, *Learn*, *Guides*, *Reference*), identificação de quebras no grafo de aprendizagem, violações de casa única (*Home*), problemas de estilo (`style.md`) e especificação das 5 checagens automatizadas aplicáveis ao projeto.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/perfect-docs/SKILL.md`](../mattpocock-skills-ptbr/perfect-docs/SKILL.md)

---

#### setup-ts-deep-modules

- **Invocação:** `/setup-ts-deep-modules` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `dependency-cruiser.config.cjs`, `agents/openai.yaml`)
- **Quando usar:** exclusivamente em repositórios **TypeScript** onde você quer impor arquiteturalmente que cada pacote em `src/packages/<name>/` seja um *deep module* (acessível apenas pelos entry points da raiz, escondendo `lib/` e `tests/` e proibindo ciclos via `dependency-cruiser`).
- **Dependência de tracker / GitHub:** **Independente de tracker; específica de TypeScript/Node.** Conecta `lint:boundaries` ao fluxo de checks/CI (e opcionalmente GitHub Actions se existir) e referencia a skill `codebase-design`. *(Observação: `app/` neste monorepo é Java/Spring Boot, não TS — use esta skill caso crie um cliente/SDK ou frontend TypeScript para a API de eventos.)*
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/setup-ts-deep-modules Suponha que vamos iniciar um pacote cliente/SDK em TypeScript na pasta sdk-eventos-ts/ para consumir POST /api/events, /api/events/{eventId}/batches e /api/batches/{batchId}/reservations (incluindo tipagem de ProblemDetail do ApiExceptionHandler). Mostre o plano de instalação do dependency-cruiser, a adaptação de dependency-cruiser.config.cjs, os scripts lint:boundaries e o teste que prova que um deep import em lib/ falha.
```

- **O que o agente produz:** configuração completa do `dependency-cruiser` (4 regras: fronteira de entry-point, liberdade intra-pacote, testes pelos entry points, sem ciclos), script `lint:boundaries`, pacote exemplo, prova de falha/sucesso em deep import, `README.md` na pasta de pacotes e ponteiro em `AGENTS.md`/`CLAUDE.md`.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/setup-ts-deep-modules/SKILL.md`](../mattpocock-skills-ptbr/setup-ts-deep-modules/SKILL.md)

---

#### software-factory

- **Invocação:** `/software-factory` (`user-invoked` — `disable-model-invocation: true`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `EXAMPLE-TASKS.md`, `GIT-HOSTS.md`, `OBSERVABILITY-PLATFORMS.md`, `RUNNERS.md`, `TICKET-TRACKERS.md`)
- **Quando usar:** quando você quer sair do uso interativo local e projetar uma *software factory* autônoma — definindo *Tasks*, *Triggers*, *Runs*, *Runners*, *Ticket tracker*, *Ticket source*, *Git host*, *Orchestrator* e *Observability platform* com vocabulário rigoroso.
- **Dependência de tracker / GitHub:** **Conceitualmente centrada em serviços externos.** Ajuda a escolher e conectar Ticket Trackers (GitHub Issues, Linear, Jira), Git Hosts (GitHub, GitLab) e Runners (GitHub Actions etc.); neste monorepo local-first, serve para desenhar a evolução da arquitetura de automação sem confundir `docs/` com uma factory remota.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/software-factory Quero projetar uma software factory mínima para manter evoluindo a Plataforma de Eventos e Ingressos (app/ com Gradle + JDK 25 e specs/tickets inspirados em docs/specs/01-reserva-ingressos.md). Ajude a preencher os slots (Ticket tracker, Git host, Runner, Orchestrator, Observability platform) e responda às 5 perguntas de design para cada Task (triage, implement, review, ratchet de testes com .\gradlew.bat / ./gradlew test).
```

- **O que o agente produz:** desenho arquitetural da factory usando estritamente o vocabulário canônico (`Task`, `Trigger`, `Run`, `Runner`, `Ticket tracker`, `Ticket source`, `Git host`, `Orchestrator`, `Observability platform`), escolha justificada de produtos por slot e validação das 5 perguntas de disparo, concorrência/idempotência e retorno humano por task.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/software-factory/SKILL.md`](../mattpocock-skills-ptbr/software-factory/SKILL.md)

---

#### writing-beats

- **Invocação:** `/writing-beats` (`user-invoked` — `disable-model-invocation: true` no `SKILL.md`; consta como `model-invoked` no `.tmp-inventory.json`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** na fase *exploit* de escrita, quando você já tem um arquivo Markdown de material bruto (anotações, transcrição ou saída de `/writing-fragments`) e quer montar um texto em *beats* passo a passo (estilo escolha sua aventura), garantindo que nenhum conceito apareça antes de ser fundamentado.
- **Dependência de tracker / GitHub:** **Independente.** Lê o arquivo de pilha bruta (somente leitura) e grava o artigo incrementalmente em um arquivo Markdown local escolhido por você.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/writing-beats Quero transformar nossas notas sobre como eliminamos overselling na Plataforma de Eventos e Ingressos (usando docs/decisions/01-reserva-ingressos.md, LoteRepository.decrementarDisponibilidade e ReservaConcorrenciaTest como material bruto) em um artigo técnico passo a passo salvo em docs/articles/evitando-overselling-em-java.md. Combine comigo os pré-requisitos do leitor e proponha os 3 beats iniciais candidatos.
```

- **O que o agente produz:** definição inicial dos conceitos já fundamentados, apresentação de 2–3 beats candidatos por etapa mostrando o que cada um requer e fundamenta, e escrita incremental no arquivo de destino (um beat por vez, relendo o disco antes de cada escrita para preservar suas edições).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/writing-beats/SKILL.md`](../mattpocock-skills-ptbr/writing-beats/SKILL.md)

---

#### writing-fragments

- **Invocação:** `/writing-fragments` (`user-invoked` — `disable-model-invocation: true` no `SKILL.md`; consta como `model-invoked` no `.tmp-inventory.json`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** na fase *explore* de escrita, antes de existir qualquer outline ou estrutura de artigo, quando você quer pensar em voz alta respondendo a um grilling e ir acumulando frases afiadas, metáforas, vinhetas e observações em uma pilha bruta.
- **Dependência de tracker / GitHub:** **Independente.** Grava apenas em um arquivo Markdown local separado por réguas horizontais (`---`), sem metadados nem estrutura rígida.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/writing-fragments Quero explorar ideias brutas para um texto técnico sobre o trade-off que fizemos em ReservaService.consultar (expiração preguiçosa no GET violando HTTP-safety de propósito, documentada em docs/decisions/01-reserva-ingressos.md). Salve os fragmentos em .scratch/fragmentos-expiracao-preguicosa.md e me entreviste para minerar boas vinhetas e frases-guia sem propor estrutura ainda.
```

- **O que o agente produz:** entrevista investigativa sobre suas ideias, captura imediata e silenciosa de fragmentos separados por `---` no arquivo Markdown informado (preservando sempre quaisquer edições suas no disco) até você ter material rico suficiente para `/writing-shape` ou `/writing-beats`.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/writing-fragments/SKILL.md`](../mattpocock-skills-ptbr/writing-fragments/SKILL.md)

---

#### writing-shape

- **Invocação:** `/writing-shape` (`user-invoked` — `disable-model-invocation: true` no `SKILL.md`; consta como `model-invoked` no `.tmp-inventory.json`)
- **Fluxo / Categoria:** `In-Progress` (`repoCategory`: `in-progress` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** na fase *exploit* de escrita, quando você já tem material bruto (de `/writing-fragments` ou anotações soltas) e quer construir o artigo final parágrafo por parágrafo, escolhendo primeiro entre 2–3 aberturas candidatas e discutindo em voz alta a forma de cada bloco (prosa vs. lista, tabela vs. texto, callout, código).
- **Dependência de tracker / GitHub:** **Independente.** Lê o material bruto sem editá-lo e escreve cada bloco acordado no arquivo Markdown de saída local.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
/writing-shape Leia o material bruto em docs/specs/01-reserva-ingressos.md e docs/decisions/01-reserva-ingressos.md como nossa pilha somente-leitura e me ajude a construir um guia explicativo para novos devs do time em docs/articles/arquitetura-reservas.md. Estabeleça os pré-requisitos e apresente 3 aberturas candidatas antes de escrever o primeiro parágrafo.
```

- **O que o agente produz:** alinhamento dos pré-requisitos, proposta de 2–3 aberturas com teses distintas, construção progressiva bloco a bloco discutindo o trade-off de formato de cada trecho e gravação imediata no arquivo de artigo (preservando edições feitas no disco entre turnos).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/writing-shape/SKILL.md`](../mattpocock-skills-ptbr/writing-shape/SKILL.md)

---

### Misc

> [!NOTE]
> As 4 skills abaixo pertencem ao bucket utilitário `misc` do repositório oficial. Todas são `model-invoked` e trazem automações específicas (hooks de Git, ferramentas Node/TypeScript ou estrutura de cursos).

#### git-guardrails-claude-code

- **Invocação:** `git-guardrails-claude-code` (`model-invoked` — carregada automaticamente quando você pede para bloquear comandos git destrutivos ou adicionar hooks de segurança no Claude Code)
- **Fluxo / Categoria:** `Misc` (`repoCategory`: `misc` | arquivos auxiliares: `agents/openai.yaml`, `scripts/block-dangerous-git.sh`)
- **Quando usar:** quando você usa o Claude Code e quer impedir por hook (`PreToolUse`) que o agente execute comandos git destrutivos ou irreversíveis como `git push`, `git reset --hard`, `git clean -f`, `git branch -D`, `git checkout .` ou `git restore .`.
- **Dependência de tracker / GitHub:** **Independente de tracker; específica do Claude Code** (configura `.claude/hooks/block-dangerous-git.sh` e `.claude/settings.json` local do projeto ou `~/.claude/settings.json` global). Embora bloqueie `git push`, não depende da CLI `gh` nem de repositório remoto.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Adicione git guardrails neste repositório matt-skills-ptbr apenas no escopo do projeto (.claude/settings.json e .claude/hooks/block-dangerous-git.sh) para impedir que o Claude Code rode git reset --hard, git clean -fd ou git push por acidente enquanto experimentamos evoluções na app/ e em docs/. Pergunte se quero customizar algum comando adicional e verifique o hook ao final.
```

- **O que o agente produz:** confirmação do escopo (projeto vs. global), cópia e permissão de execução (`chmod +x`) de `block-dangerous-git.sh`, registro do hook `PreToolUse` no `settings.json` correspondente e verificação de que comandos perigosos são bloqueados.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/git-guardrails-claude-code/SKILL.md`](../mattpocock-skills-ptbr/git-guardrails-claude-code/SKILL.md)

---

#### migrate-to-shoehorn

- **Invocação:** `migrate-to-shoehorn` (`model-invoked` — carregada automaticamente ao mencionar `shoehorn`, substituição de asserções `as` em testes TypeScript ou dados parciais de teste)
- **Fluxo / Categoria:** `Misc` (`repoCategory`: `misc` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** exclusivamente em suítes de testes **TypeScript**, quando os testes estão cheios de `as Tipo` ou `as unknown as Tipo` para passar objetos parciais e você quer migrá-los para `fromPartial()` e `fromAny()` de `@total-typescript/shoehorn`.
- **Dependência de tracker / GitHub:** **Independente de tracker; específica de TypeScript.** *(Observação: os testes atuais da Plataforma de Eventos e Ingressos em `app/src/test/` são Java/JUnit 5; esta skill se aplica caso exista um frontend ou suite de testes TypeScript consumindo a API.)*
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Suponha que criamos uma suíte de testes de contrato em TypeScript (tests-ts/reserva-api.test.ts) para testar os payloads de EventoResponse, LoteResponse, ReservaResponse e ProblemDetail da Plataforma de Eventos e Ingressos, e ela ficou cheia de casts `as ReservaResponse` e `as unknown as LoteResponse`. Migre esses mocks parciais de teste usando @total-typescript/shoehorn (fromPartial e fromAny), mantendo o tipo estrito no código de produção.
```

- **O que o agente produz:** instalação de `@total-typescript/shoehorn` (se ainda não presente no projeto TS), substituição sistemática de `as Type` por `fromPartial(...)` e `as unknown as Type` por `fromAny(...)` apenas em arquivos de teste, validando com typecheck e execução dos testes.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/migrate-to-shoehorn/SKILL.md`](../mattpocock-skills-ptbr/migrate-to-shoehorn/SKILL.md)

---

#### scaffold-exercises

- **Invocação:** `scaffold-exercises` (`model-invoked` — carregada automaticamente ao pedir scaffold/stubs de exercícios ou nova seção de curso compatível com o linter do AI Hero)
- **Fluxo / Categoria:** `Misc` (`repoCategory`: `misc` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** quando você está montando módulos de treinamento ou workshops práticos no padrão `exercises/XX-secao/XX.YY-exercicio/` com subpastas `problem/`, `solution/` e `explainer/` e validação por `pnpm ai-hero-cli internal lint`.
- **Dependência de tracker / GitHub:** **Independente de tracker; específica da convenção de exercícios do AI Hero.** Cria diretórios e `readme.md` locais e faz commit das mudanças.
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Crie um scaffold de exercícios na pasta exercises/01-reservas-concorrentes/ ensinando o fluxo de reserva da Plataforma de Eventos e Ingressos com 3 exercícios: 01.01-decremento-atomico-lote (explainer sobre LoteRepository.decrementarDisponibilidade), 01.02-expiracao-preguicosa (problem/solution baseado em ReservaService.consultar) e 01.03-corrida-virtual-threads (problem/solution inspirado em ReservaConcorrenciaTest), garantindo readmes não vazios e sem links quebrados.
```

- **O que o agente produz:** árvore de diretórios `XX-section-name/XX.YY-exercise-name/{problem,solution,explainer}/readme.md` seguindo estritamente a numeração zero-padded em dash-case e regras de lint (e execução de `pnpm ai-hero-cli internal lint` + `git commit` quando o ambiente possuir a CLI).
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/scaffold-exercises/SKILL.md`](../mattpocock-skills-ptbr/scaffold-exercises/SKILL.md)

---

#### setup-pre-commit

- **Invocação:** `setup-pre-commit` (`model-invoked` — carregada automaticamente ao pedir hooks pre-commit com Husky, `lint-staged`, Prettier, typecheck e testes em time de commit)
- **Fluxo / Categoria:** `Misc` (`repoCategory`: `misc` | arquivos auxiliares: `agents/openai.yaml`)
- **Quando usar:** em repositórios com ecossistema **Node/JS/TS** (`package.json` com npm, pnpm, yarn ou bun) onde você quer bloquear commits fora do padrão rodando Prettier nos arquivos staged, typecheck e testes via Husky.
- **Dependência de tracker / GitHub:** **Independente de tracker; voltada a projetos Node/JS/TS.** *(Observação: no monorepo atual `app/` usa Gradle e Java 25, sem `package.json` na raiz; caso você adicione um frontend/CLI Node no projeto — ou queira adaptar o conceito para rodar `.\gradlew.bat test` no hook — deixe isso explícito no pedido.)*
- **Prompt real contextualizado (Plataforma de Eventos e Ingressos):**

```text
Vamos adicionar um painel web em frontend/ (Next.js/TypeScript) consumindo os endpoints de EventoController, LoteController e ReservaController da Plataforma de Eventos e Ingressos. Assim que o package.json estiver em frontend/, configure Husky, lint-staged com Prettier, typecheck e execução dos testes no hook pre-commit, verificando em um arquivo de teste que a formatação e os checks disparam no commit.
```

- **O que o agente produz:** detecção do package manager pelo lockfile, instalação de `husky`, `lint-staged` e `prettier`, inicialização de `.husky/pre-commit`, criação de `.lintstagedrc` e `.prettierrc` (se ausente), inclusão dos scripts de `typecheck` e `test` no hook e validação prática antes do commit.
- **Arquivo da skill:** [`../mattpocock-skills-ptbr/setup-pre-commit/SKILL.md`](../mattpocock-skills-ptbr/setup-pre-commit/SKILL.md)
