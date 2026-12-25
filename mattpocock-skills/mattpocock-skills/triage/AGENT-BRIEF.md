# Escrevendo Agent Briefs

Um agent brief é um comentário estruturado publicado em uma issue ou PR do GitHub quando ela avança para `ready-for-agent`. É a especificação autoritativa a partir da qual um agente AFK vai trabalhar. O corpo original e a discussão são contexto: o agent brief é o contrato.

O brief declara **o que o agente deve fazer**, o que se estende às duas superfícies: para uma issue, é construir a mudança do zero; para um PR, é o que falta fazer *no diff existente*: terminar, fechar lacunas, endereçar pontos de review. Os mesmos princípios nos dois casos; o exemplo de PR abaixo mostra a diferença.

## Princípios

### Durabilidade acima de precisão

A issue pode ficar em `ready-for-agent` por dias ou semanas. A codebase vai mudar nesse meio tempo. Escreva o brief para que ele continue útil mesmo quando arquivos forem renomeados, movidos ou refatorados.

- **Faça** descrever interfaces, tipos e contratos de comportamento
- **Faça** nomear tipos específicos, assinaturas de função ou formatos de configuração que o agente deve procurar ou modificar
- **Não** referencie caminhos de arquivo: eles ficam obsoletos
- **Não** referencie números de linha
- **Não** assuma que a estrutura atual da implementação vai permanecer a mesma

### Comportamental, não procedural

Descreva **o que** o sistema deve fazer, não **como** implementá-lo. O agente vai explorar a codebase do zero e tomar suas próprias decisões de implementação.

- **Bom:** "O tipo `SkillConfig` deve aceitar um campo opcional `schedule` do tipo `CronExpression`"
- **Ruim:** "Abra src/types/skill.ts e adicione um campo schedule na linha 42"
- **Bom:** "Quando um usuário roda `/triage` sem argumentos, ele deve ver um resumo das issues que precisam de atenção"
- **Ruim:** "Adicione um switch statement na função principal de handler"

### Critérios de aceite completos

O agente precisa saber quando terminou. Todo agent brief deve ter critérios de aceite concretos e testáveis. Cada critério deve ser verificável de forma independente.

- **Bom:** "Rodar `gh issue list --label needs-triage` retorna issues que passaram pela classificação inicial"
- **Ruim:** "A triagem deve funcionar corretamente"

### Limites de escopo explícitos

Declare o que está fora do escopo. Isso evita que o agente faça gold-plating ou assuma coisas sobre funcionalidades adjacentes.

## Template

```markdown
## Agent Brief

**Category:** bug / enhancement
**Summary:** one-line description of what needs to happen

**Current behavior:**
Describe what happens now. For bugs, this is the broken behavior.
For enhancements, this is the status quo the feature builds on.

**Desired behavior:**
Describe what should happen after the agent's work is complete.
Be specific about edge cases and error conditions.

**Key interfaces:**
- `TypeName`: what needs to change and why
- `functionName()` return type: what it currently returns vs what it should return
- Config shape: any new configuration options needed

**Acceptance criteria:**
- [ ] Specific, testable criterion 1
- [ ] Specific, testable criterion 2
- [ ] Specific, testable criterion 3

**Out of scope:**
- Thing that should NOT be changed or addressed in this issue
- Adjacent feature that might seem related but is separate
```

## Exemplos

### Bom agent brief (bug)

```markdown
## Agent Brief

**Category:** bug
**Summary:** Skill description truncation drops mid-word, producing broken output

**Current behavior:**
When a skill description exceeds 1024 characters, it is truncated at exactly
1024 characters regardless of word boundaries. This produces descriptions
that end mid-word (e.g. "Use when the user wants to confi").

**Desired behavior:**
Truncation should break at the last word boundary before 1024 characters
and append "..." to indicate truncation.

**Key interfaces:**
- The `SkillMetadata` type's `description` field: no type change needed,
  but the validation/processing logic that populates it needs to respect
  word boundaries
- Any function that reads SKILL.md frontmatter and extracts the description

**Acceptance criteria:**
- [ ] Descriptions under 1024 chars are unchanged
- [ ] Descriptions over 1024 chars are truncated at the last word boundary
      before 1024 chars
- [ ] Truncated descriptions end with "..."
- [ ] The total length including "..." does not exceed 1024 chars

**Out of scope:**
- Changing the 1024 char limit itself
- Multi-line description support
```

### Bom agent brief (enhancement)

```markdown
## Agent Brief

**Category:** enhancement
**Summary:** Add `.out-of-scope/` directory support for tracking rejected feature requests

**Current behavior:**
When a feature request is rejected, the issue is closed with a `wontfix` label
and a comment. There is no persistent record of the decision or reasoning.
Future similar requests require the maintainer to recall or search for the
prior discussion.

**Desired behavior:**
Rejected feature requests should be documented in `.out-of-scope/<concept>.md`
files that capture the decision, reasoning, and links to all issues that
requested the feature. When triaging new issues, these files should be
checked for matches.

**Key interfaces:**
- Markdown file format in `.out-of-scope/`: each file should have a
  `# Concept Name` heading, a `**Decision:**` line, a `**Reason:**` line,
  and a `**Prior requests:**` list with issue links
- The triage workflow should read all `.out-of-scope/*.md` files early
  and match incoming issues against them by concept similarity

**Acceptance criteria:**
- [ ] Closing a feature as wontfix creates/updates a file in `.out-of-scope/`
- [ ] The file includes the decision, reasoning, and link to the closed issue
- [ ] If a matching `.out-of-scope/` file already exists, the new issue is
      appended to its "Prior requests" list rather than creating a duplicate
- [ ] During triage, existing `.out-of-scope/` files are checked and surfaced
      when a new issue matches a prior rejection

**Out of scope:**
- Automated matching (human confirms the match)
- Reopening previously rejected features
- Bug reports (only enhancement rejections go to `.out-of-scope/`)
```

### Bom agent brief (PR)

Para um PR, "Current behavior" descreve o estado do diff, e o brief pede ao agente que o termine ou corrija em vez de construir do zero.

```markdown
## Agent Brief

**Category:** enhancement
**Summary:** Finish the contributor's `--json` output flag for `triage list`

**Current behavior:**
The PR adds a `--json` flag that serializes the issue list to JSON. The happy
path works and the diff matches the project's command structure. Two gaps
remain: errors are still printed as human text (not JSON), and the new flag has
no test coverage.

**Desired behavior:**
With `--json`, all output (including errors) is well-formed JSON on stdout,
and the command's exit codes are unchanged. The existing human-readable output
is untouched when the flag is absent.

**Key interfaces:**
- The command's error path should emit `{ "error": string }` under `--json`
  instead of the plain-text error
- Reuse the existing serializer the PR already added; don't introduce a second

**Acceptance criteria:**
- [ ] `triage list --json` emits valid JSON for both success and error cases
- [ ] Exit codes match the non-JSON command
- [ ] A test covers the `--json` success output and one error case
- [ ] Default (non-JSON) output is byte-for-byte unchanged

**Out of scope:**
- Adding `--json` to any other command
- Changing the JSON shape of the success payload the PR already defined
```

### Agent brief ruim

```markdown
## Agent Brief

**Summary:** Fix the triage bug

**What to do:**
The triage thing is broken. Look at the main file and fix it.
The function around line 150 has the issue.

**Files to change:**
- src/triage/handler.ts (line 150)
- src/types.ts (line 42)
```

Isso é ruim porque:
- Sem categoria
- Descrição vaga ("the triage thing is broken")
- Referencia caminhos de arquivo e números de linha que vão ficar obsoletos
- Sem critérios de aceite
- Sem limites de escopo
- Sem descrição do comportamento atual versus o desejado
