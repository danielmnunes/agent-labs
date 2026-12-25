# Issue tracker: Markdown local (local-first)

Este repositório usa um issue tracker local em Markdown. Specs, tickets e decisões
são arquivos versionados junto do código, lidos e escritos pelas skills de
engenharia (`to-spec`, `to-tickets`, `triage`, `wayfinder`, `tdd`, `implement`).

## Onde vive cada artefato

| Artefato | Diretório |
| --- | --- |
| Spec | `docs/specs/` |
| Ticket de implementação | `docs/tickets/` |
| Decisão arquitetural (ADR) | `docs/decisions/` *(prevalece neste repositório sobre o `docs/adr/` genérico do `ADR-FORMAT.md`)* |

Não existe board externo nem sincronização: o arquivo é a fonte da verdade.

## Convenção de nomes

- Nomes em kebab-case, em português do Brasil, com prefixo numérico zero-padded e
  extensão `.md`: `NNN-slug-em-portugues.md`.
- Tickets usam **três dígitos** (`001`, `002`, ...), numerados em ordem de
  dependência (bloqueadores primeiro).
- Specs e decisões usam o índice da feature (`01-reserva-ingressos.md`,
  `02-...`); quando uma feature ganhar mais de um documento, o índice continua
  sequencial dentro do diretório.
- A numeração é sequencial por diretório e nunca é reaproveitada.

## Template de ticket

```md
# NNN: Título do ticket

**Status:** Todo
**Blocked by:** NNN, NNN
**Parent:** docs/specs/NN-slug.md

## Contexto

Por que este ticket existe, em uma ou duas frases.

## Escopo

O comportamento ponta a ponta que este ticket entrega.

## Acceptance criteria

- [ ] Critério verificável 1
- [ ] Critério verificável 2
```

## Campos obrigatórios

Todo ticket carrega, no topo do arquivo, exatamente estes campos:

- `Status`: um dos estados abaixo.
- `Blocked by`: nome exato em inglês, sempre nesta linha. As skills procuram
  literalmente por essa linha para calcular a fronteira de trabalho. Lista os
  números/títulos dos tickets bloqueadores, ou `None (can start immediately)`.
- `Parent`: a spec (ou ticket pai) do qual o ticket é uma fatia.
- `Acceptance criteria`: a seção com checklist `- [ ]` do que precisa ser
  verdade para o ticket ser considerado pronto.

## Estados

| Estado | Significado |
| --- | --- |
| `Todo` | Pronto para ser pego, se não estiver bloqueado |
| `In Progress` | Alguém está trabalhando nele |
| `Blocked` | Depende de outro ticket ou de decisão externa |
| `Done` | Critérios de aceite verificados |

O estado é registrado na linha `Status:` perto do topo do arquivo. Um ticket
bloqueado continua `Todo` na fila até ser reivindicado; a linha `Blocked by:` é
que o mantém fora da fronteira.

## Como um agente descobre o próximo ticket

1. Liste `docs/tickets/` em ordem numérica.
2. Ignore tickets com `Status: Done`, `In Progress` ou `Blocked`.
3. Considere apenas `Todo` cujo `Blocked by` seja `None (can start immediately)`
   ou referencie somente tickets já `Done`.
4. Pegue o primeiro da fila, defina `Status: In Progress` no arquivo e trabalhe nele.

## Histórico

Comentários e decisões da conversa são acrescentados ao fim do arquivo do ticket
sob um título `## Comments`.
