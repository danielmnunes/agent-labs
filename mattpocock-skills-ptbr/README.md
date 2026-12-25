# Matt Pocock Skills em Português (PT-BR) + Laboratório Java/Spring Boot

Este monorepo reúne a tradução completa para português do Brasil das **40 skills** do repositório de [Matt Pocock](https://github.com/mattpocock/skills), um **projeto laboratório em Java 25 e Spring Boot 4.2.0** (Plataforma de Eventos e Ingressos) e um **tutorial modular em 5 capítulos** para aprender e praticar o fluxo de engenharia orientado por agentes.

## Visão geral

O repositório combina três pilares no mesmo workspace para que você possa estudar o método e aplicá-lo imediatamente em código real:

1. **Skills traduzidas (`mattpocock-skills-ptbr/`)**: 40 skills organizadas em pastas planas (`kebab-case`), com `SKILL.md` e arquivos auxiliares traduzidos para PT-BR, mantendo identificadores, frontmatter e comandos técnicos intactos.
2. **Aplicação laboratório (`app/`)**: API REST da **Plataforma de Eventos e Ingressos**, construída com **Java 25**, **Spring Boot 4.2.0**, **Gradle Wrapper 9.9.3** (Kotlin DSL), **H2 em memória**, **Flyway**, **JPA/Hibernate** (`ddl-auto=validate`), **Virtual Threads** (`spring.threads.virtual.enabled=true`) e tratamento de erros em **ProblemDetail (RFC 9457)**.
3. **Tutorial e artefatos de processo (`tutorial/` e `docs/`)**: roteiro passo a passo em português conectado ao issue tracker local em Markdown (`docs/specs/`, `docs/tickets/`, `docs/decisions/`).

---

## Arquitetura do monorepo

| Caminho | Papel no monorepo | Detalhes verificados |
| --- | --- | --- |
| `.opencode/skills/` | Ponto de descoberta de skills do OpenCode / T3 Code | Neste workspace, é uma **Junction** do Windows apontando para `mattpocock-skills-ptbr/` (40 diretórios visíveis; ignorada no `.gitignore` e recriada após o clone) |
| `mattpocock-skills-ptbr/` | Fonte canônica das skills traduzidas em PT-BR | 40 pastas de skills em nível único (ex.: `tdd/`, `to-spec/`, `to-tickets/`, `code-review/`, `implement/`) |
| `app/` | Aplicação laboratório Java 25 / Spring Boot 4.2.0 | Projeto Gradle `eventos` com `gradlew` / `gradlew.bat`, Flyway (`V1`, `V2`), H2 em memória e suíte de testes |
| `docs/` | Artefatos locais de engenharia e issue tracker | Contém `agents/issue-tracker.md`, `decisions/`, `specs/` e `tickets/` |
| `tutorial/` | Guia modular com exemplo vivo | 5 capítulos progressivos (`00-visao-geral.md` até `04-catalogo-completo-todas-as-skills.md`) |

> [!NOTE]
> Arquivos e pastas iniciados com `.tmp-` (`.tmp-mattpocock-skills/` e `.tmp-inventory.json`) são artefatos temporários de referência da tradução e estão listados no `.gitignore`.

---

## Pré-requisitos

- **JDK 25**: exigido pelo toolchain configurado em [`app/build.gradle.kts`](app/build.gradle.kts) (`JavaLanguageVersion.of(25)`). Certifique-se de que `JAVA_HOME` e o `PATH` apontem para uma distribuição Java 25.
- **Git**: para clonar, versionar e acompanhar mudanças no repositório.
- **OpenCode / T3 Code**: ambiente de agente compatível com descoberta de skills em `.opencode/skills/`.
- **Gradle**: **não precisa ser instalado manualmente** — o Gradle Wrapper (`app/gradlew.bat` no Windows e `app/gradlew` no Linux/macOS) baixa automaticamente a distribuição `gradle-9.9.3-bin.zip` configurada em [`app/gradle/wrapper/gradle-wrapper.properties`](app/gradle/wrapper/gradle-wrapper.properties).

---

## Início rápido

### 1. Clonar, configurar `.opencode/skills/` e abrir no T3 Code com OpenCode

1. Clone o repositório e abra a raiz como workspace no **T3 Code** usando o provedor **OpenCode**:

```bash
git clone https://github.com/danielmnunes/mattpocock-skills-ptbr.git
cd mattpocock-skills-ptbr
```

2. Como `.opencode/skills/` fica fora do Git para evitar duplicação entre sistemas operacionais, crie a Junction (Windows) ou symlink (Linux/macOS) apontando para `mattpocock-skills-ptbr/` antes de iniciar o agente (veja todas as variações em [Nota técnica sobre `.opencode/skills/`](#nota-técnica-sobre-opencodeskills)):

```powershell
# PowerShell (Windows — sem precisar de elevação)
New-Item -ItemType Directory -Path .opencode -Force | Out-Null
New-Item -ItemType Junction -Path .opencode\skills -Target (Resolve-Path mattpocock-skills-ptbr)
```

```bash
# Linux / macOS
mkdir -p .opencode && ln -s ../mattpocock-skills-ptbr .opencode/skills
```

3. Confirme no terminal (a partir da raiz) que `.opencode/skills/` expõe todas as **40** pastas de skills:

```powershell
# PowerShell (Windows)
Get-Item .opencode\skills | Format-List LinkType, Target, Attributes
(Get-ChildItem .opencode\skills -Directory).Count
```

```bash
# Linux / macOS
ls -ld .opencode/skills
ls -1d .opencode/skills/*/ | wc -l
```

4. No chat do agente, pergunte quais skills estão disponíveis para confirmar o carregamento.
   - As **16 skills `model-invoked`** entram na lista automática consultada pelo agente (ex.: `tdd`, `code-review`, `domain-modeling`, `perfect-docs`).
   - As **24 skills `user-invoked`** possuem `disable-model-invocation: true` no frontmatter e são acionadas explicitamente por você pelo ID (ex.: `@to-spec`, `@to-tickets`, `@implement`, `@grill-me`, `@handoff`).

### 2. Rodar os testes e subir a API (`app/`)

**Windows (PowerShell):**

```powershell
# Executar a suíte de testes
cd app; .\gradlew.bat test

# Subir a API localmente
cd app; .\gradlew.bat bootRun
```

**Linux / macOS:**

```bash
# Executar a suíte de testes
cd app && ./gradlew test

# Subir a API localmente
cd app && ./gradlew bootRun
```

A aplicação utiliza **H2 em memória** (`jdbc:h2:mem:eventos;DB_CLOSE_DELAY=-1`), aplica automaticamente as migrações Flyway na inicialização, roda com **Virtual Threads** habilitadas (`spring.threads.virtual.enabled=true`) e define a expiração padrão de reservas temporárias em `10m` (`app.reservas.expiracao=10m` em [`app/src/main/resources/application.properties`](app/src/main/resources/application.properties)).

### 3. Endpoints reais da Plataforma de Eventos e Ingressos

Rotas expostas pelos controllers em [`app/src/main/java/br/dev/eventos/web/`](app/src/main/java/br/dev/eventos/web/):

| Método | Rota | Controller | Finalidade |
| --- | --- | --- | --- |
| `POST` | `/api/events` | [`EventoController`](app/src/main/java/br/dev/eventos/web/EventoController.java) | Criar um evento (`201 Created`) |
| `GET` | `/api/events` | [`EventoController`](app/src/main/java/br/dev/eventos/web/EventoController.java) | Listar todos os eventos (`200 OK`) |
| `GET` | `/api/events/{id}` | [`EventoController`](app/src/main/java/br/dev/eventos/web/EventoController.java) | Buscar evento por ID (`200 OK` / `404 Not Found`) |
| `POST` | `/api/events/{eventId}/batches` | [`LoteController`](app/src/main/java/br/dev/eventos/web/LoteController.java) | Criar lote de ingressos para um evento (`201 Created`) |
| `GET` | `/api/events/{eventId}/batches` | [`LoteController`](app/src/main/java/br/dev/eventos/web/LoteController.java) | Listar lotes de um evento (`200 OK`) |
| `GET` | `/api/events/{eventId}/batches/{batchId}` | [`LoteController`](app/src/main/java/br/dev/eventos/web/LoteController.java) | Buscar lote específico de um evento (`200 OK` / `404 Not Found`) |
| `POST` | `/api/batches/{batchId}/reservations` | [`ReservaController`](app/src/main/java/br/dev/eventos/web/ReservaController.java) | Criar reserva temporária com decremento atômico (`201 Created` / `409 Conflict` sem estoque) |
| `GET` | `/api/reservations/{id}` | [`ReservaController`](app/src/main/java/br/dev/eventos/web/ReservaController.java) | Consultar reserva (`200 OK` / `404 Not Found` / `410 Gone` se expirada) |
| `DELETE` | `/api/reservations/{id}` | [`ReservaController`](app/src/main/java/br/dev/eventos/web/ReservaController.java) | Cancelar reserva e devolver disponibilidade de forma idempotente (`204 No Content`) |

Erros de validação, domínio, conflito de estoque (`409`), reserva expirada (`410`), recurso inexistente (`404`) e erros do próprio Spring MVC são padronizados como `ProblemDetail` (RFC 9457) por [`ApiExceptionHandler`](app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java).

---

## Índice navegável

### Tutorial (`tutorial/`)

| Capítulo | Arquivo | Conteúdo |
| --- | --- | --- |
| 00 | [`00-visao-geral.md`](tutorial/00-visao-geral.md) | Mapa do monorepo, como funcionam as skills, caminhos de uso e convenções |
| 01 | [`01-setup-e-arquitetura.md`](tutorial/01-setup-e-arquitetura.md) | Setup do JDK 25 e Gradle Wrapper, execução dos testes, camadas e schema Flyway |
| 02 | [`02-fluxo-principal-ponta-a-ponta.md`](tutorial/02-fluxo-principal-ponta-a-ponta.md) | Fluxo completo ponta a ponta com as skills, da ideia e spec até implementação e revisão |
| 03 | [`03-evoluindo-a-app-exercicios.md`](tutorial/03-evoluindo-a-app-exercicios.md) | Missões práticas guiadas sobre a Plataforma de Eventos e Ingressos |
| 04 | [`04-catalogo-completo-todas-as-skills.md`](tutorial/04-catalogo-completo-todas-as-skills.md) | Catálogo completo das 40 skills traduzidas com descrição e exemplos de uso |

### Documentação de processo e engenharia (`docs/`)

| Tipo | Arquivo | Descrição |
| --- | --- | --- |
| Guia do tracker | [`docs/agents/issue-tracker.md`](docs/agents/issue-tracker.md) | Convenções do issue tracker local em Markdown (`specs/`, `tickets/`, `decisions/`) |
| ADR | [`docs/decisions/01-reserva-ingressos.md`](docs/decisions/01-reserva-ingressos.md) | Decisão arquitetural da reserva temporária com `UPDATE` condicional atômico |
| Especificação | [`docs/specs/01-reserva-ingressos.md`](docs/specs/01-reserva-ingressos.md) | Especificação funcional e regras de negócio da reserva temporária de ingressos |
| Ticket 001 | [`docs/tickets/001-disponibilidade-e-reserva.md`](docs/tickets/001-disponibilidade-e-reserva.md) | Criação da tabela `reservations` e decremento atômico na reserva (`Done`) |
| Ticket 002 | [`docs/tickets/002-consulta-e-cancelamento.md`](docs/tickets/002-consulta-e-cancelamento.md) | Consulta (`GET`) e cancelamento idempotente (`DELETE`) de reservas (`Done`) |
| Ticket 003 | [`docs/tickets/003-expiracao-de-reservas.md`](docs/tickets/003-expiracao-de-reservas.md) | Varredura e expiração idempotente de reservas vencidas (`Done`) |
| Ticket 004 | [`docs/tickets/004-teste-de-concorrencia.md`](docs/tickets/004-teste-de-concorrencia.md) | Teste de integração concorrente com Virtual Threads contra overselling (`Done`) |

---

## Nota técnica sobre `.opencode/skills/`

Neste workspace Windows, `.opencode\skills` foi configurado como uma **Junction** (`LinkType: Junction`, `Attributes: Directory, ReparsePoint`) apontando diretamente para `mattpocock-skills-ptbr\`:

- **Fonte canônica**: edite sempre os arquivos em `mattpocock-skills-ptbr/`. Como `.opencode/skills/` aponta para o mesmo diretório no sistema de arquivos, qualquer alteração é refletida imediatamente para o agente, sem duplicação e sem etapa de sincronização.
- **Como verificar no Windows (PowerShell)**:

```powershell
Get-Item .opencode\skills | Format-List LinkType, Target, Attributes
```

A saída esperada deve indicar `LinkType : Junction` e `Target` apontando para o caminho de `mattpocock-skills-ptbr`.

- **Se você clonar o repositório em um ambiente onde o link não foi preservado**:

  - **Windows (PowerShell — recriar a Junction sem precisar de elevação):**

    ```powershell
    if (Test-Path .opencode\skills) { Remove-Item .opencode\skills -Recurse -Force }
    New-Item -ItemType Directory -Path .opencode -Force | Out-Null
    New-Item -ItemType Junction -Path .opencode\skills -Target (Resolve-Path mattpocock-skills-ptbr)
    ```

  - **Linux / macOS (criar symlink relativo):**

    ```bash
    mkdir -p .opencode
    rm -rf .opencode/skills
    ln -s ../mattpocock-skills-ptbr .opencode/skills
    ```

  - **Fallback por cópia (caso o sistema de arquivos ou ferramenta não suporte junction/symlink):**

    ```powershell
    # PowerShell (Windows) — espelha mattpocock-skills-ptbr para .opencode\skills
    robocopy mattpocock-skills-ptbr .opencode\skills /MIR
    ```

    ```bash
    # Linux / macOS
    mkdir -p .opencode/skills
    cp -r mattpocock-skills-ptbr/* .opencode/skills/
    ```

    > [!WARNING]
    > Ao usar o fallback por cópia, `.opencode/skills/` passa a ser independente de `mattpocock-skills-ptbr/`. Sempre que atualizar uma tradução em `mattpocock-skills-ptbr/`, execute novamente o comando de cópia/espelhamento.

---

## Créditos

Todas as 40 skills traduzidas neste repositório são adaptações para português do Brasil do trabalho original de **Matt Pocock**:

- Repositório upstream: [github.com/mattpocock/skills](https://github.com/mattpocock/skills) (referência sincronizada no commit `b2fb44151ea2afdfc7a15b5928eff495285e2dc4`)
- Guia e taxonomia original: [aihero.dev/skills](https://www.aihero.dev/skills)

## Licença

Distribuído sob a licença **MIT** — veja [`LICENSE`](LICENSE).
