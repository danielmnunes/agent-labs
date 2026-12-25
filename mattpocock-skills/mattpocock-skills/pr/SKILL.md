---
name: pr
description: "Use ao escrever o corpo de um PR."
metadata:
  credits:
    skill: show-me
    author: Dex Horthy
    organisation: Humanlayer
    url: "https://github.com/humanlayer/skills/blob/main/plugins/show-me/skills/show-me/SKILL.md"
---

Use este template para escrever o corpo do PR:

```markdown
## Summary

<diagram, diff-sketch, or tree>

## Evidence

- **Before:** <screenshot/output/failing test run>
  **After:** <screenshot/output/passing test run>

## Merge Danger

**Door:** <one-way or two-way>

<optional: description>

**Blast Radius:** <one-word description>

<optional: potential ramifications of merge>
```

## Seções

Pule todos os preâmbulos e mantenha o texto breve. Use a linguagem de domínio do usuário do `GLOSSARY.md`.

### Summary

Escolha a menor visualização que deixe o ponto principal claro.

- Mostre lógica ou um algoritmo como pseudocódigo:

```text
on(save)
  if content is unchanged
    return cached result
  write new content
  return fresh result
```

- Mostre o fluxo de controle em runtime como uma árvore de chamadas:

```text
submitForm
  createSession
    persistPrompt
    launchAgent
  navigateToSession
```

- Mostre a estrutura de UI como uma árvore de componentes, incluindo estado e fronteiras de módulo que importem:

```text
<SessionPage> (apps/example/src/routes/session.tsx)
  useSessionEvents()
  <SessionToolbar>
    <RunSkillButton> (packages/ui)
```

- Mostre responsabilidade de arquivos ou um refactor amplo como uma árvore de arquivos rasa:

```text
src/
├── commands/       # parses user actions
├── sessions/       # owns session state
└── transport/      # sends API requests
```

- Mostre interação de componentes, fluxo de controle ou fluxo de dados com Mermaid:

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Daemon
    User->>UI: choose command
    UI->>Daemon: send expanded prompt
    Daemon-->>UI: stream result
```

- Use `diff` quando o ponto é o que muda e a forma ao redor já existe. Adeque o formato do diff ao tema.

Para uma mudança de componente:

```diff
 <SessionPage>
   useSessionEvents()
   <SessionToolbar>
+    <RunSkillButton />
   <SessionTimeline>
+    <SkillResultCard />
```

Para uma mudança de layout de arquivos:

```diff
 src/
 ├── commands/
+│   └── show-me.ts       # expands the slash command
 ├── sessions/
-└── transport.ts
+└── transport/
+    ├── client.ts
+    └── stream.ts
```

Para uma mudança de árvore ou pilha de chamadas:

```diff
 submitForm
   createSession
     persistPrompt
+    expandSkillMention
     launchAgent
-  navigateToSession
+  navigateToSession
+    subscribeToEvents
```

Para uma mudança de estado ou fluxo de controle:

```diff
 on(save)
-  write content
+  if content is unchanged
+    return cached result
+  write new content
+  invalidate cache
```

- Mostre o bloco inteiro quando a maior parte dele é nova, quando contexto omitido esconderia propriedade ou ordem, ou quando o usuário precisa de um formato-alvo copiável:

```ts
function expandSkill(command: string): string {
  const skillName = command.slice(1);
  return `use the ${skillName} skill`;
}
```

#### Orientações

Coloque cada visual ao lado do texto curto que ele sustenta. Mantenha apenas as chamadas, arquivos, props, estados e fronteiras necessários para responder à pergunta atual do usuário ou às opções para resolver o ponto em discussão.

Você pode usar um deles, pode usar vários, dificilmente usará todos. Use seu julgamento e não sobrecarregue o usuário.

### Evidence

Evidência concreta de que a mudança funciona. Mostre um antes e um depois.

Screenshots são de nível S - quando o ambiente está preparado para isso e a mudança é visual.

Evidência baseada em execução é de nível A. Resultados de testes, saída do console. Mostre o teste exato que agora falha e passa, usando pseudocódigo.

### Merge Danger

Descreva se é uma porta de mão única ou de mão dupla. Dá para voltar por portas de mão dupla, mas não por portas de mão única. Um PR barato de fazer rollback é de menor risco. Mudanças que envolvem ações destrutivas ou decisões difíceis de reverter são portas de mão única.

O blast radius é o impacto ou escopo potencial das mudanças introduzidas por este PR. Considere todas as possibilidades. Exemplos: layout shift, quebras para consumidores, responsividade mobile etc.
