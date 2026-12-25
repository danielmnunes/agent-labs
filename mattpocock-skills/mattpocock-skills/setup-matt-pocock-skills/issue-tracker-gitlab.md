# Issue tracker: GitLab

Issues e specs deste repositório vivem como issues do GitLab. Use a CLI [`glab`](https://gitlab.com/gitlab-org/cli) para todas as operações.

## Convenções

- **Criar uma issue**: `glab issue create --title "..." --description "..."`. Use um heredoc para descrições multilinha. Passe `--description -` para abrir um editor.
- **Ler uma issue**: `glab issue view <number> --comments`. Use `-F json` para saída legível por máquina.
- **Listar issues**: `glab issue list -O json` com filtros `--label` apropriados.
- **Comentar em uma issue**: `glab issue note <number> --message "..."`. O GitLab chama comentários de "notes".
- **Aplicar / remover labels**: `glab issue update <number> --label "..."` / `--unlabel "..."`. Várias labels podem ser separadas por vírgula ou repetindo a flag.
- **Fechar**: `glab issue close <number>`. `glab issue close` não aceita um comentário de encerramento, então poste a explicação primeiro com `glab issue note <number> --message "..."`, depois feche.
- **Merge requests**: O GitLab chama PRs de "merge requests". Use `glab mr create`, `glab mr view`, `glab mr note create`, etc.: `gh pr ...` com `mr` no lugar de `pr`, e `note create --message` no lugar de `comment --body`.

Infira o repositório de `git remote -v`; o `glab` faz isso automaticamente quando executado dentro de um clone.

## Merge requests como superfície de triage

**MRs como superfície de solicitação: no.** _(Defina como `yes` se este repositório trata merge requests externos como pedidos de feature; `/triage` lê esta flag.)_

Quando definido como `yes`, os MRs passam pelas mesmas labels e estados que as issues, usando os equivalentes `glab mr`:

- **Ler um MR**: `glab mr view <number> --comments` e `glab mr diff <number>` para o diff.
- **Listar MRs externos para triage**: `glab mr list -O json`, depois mantenha apenas os MRs cujo autor não é membro/proprietário do projeto (o MR de um contribuidor, não trabalho em andamento de um mantenedor).
- **Comentar / rotular / fechar**: `glab mr note create`, `glab mr update --label`/`--unlabel`, `glab mr close`.

Ao contrário do GitHub, o GitLab numera issues e MRs separadamente, então `#42` é inequívoco uma vez que você saiba qual superfície o mantenedor quer dizer.

## Quando uma skill diz "publicar no issue tracker"

Crie uma issue do GitLab.

## Quando uma skill diz "buscar o ticket relevante"

Execute `glab issue view <number> --comments`.

## Operações de wayfinding

Usadas por `/wayfinder`. O **mapa** é uma única issue com issues **filhas** como tickets.

- **Mapa**: uma única issue rotulada `wayfinder:map`, contendo o corpo Notes / Decisions-so-far / Fog. `glab issue create --label wayfinder:map`. (Em tiers do GitLab com epics nativos, um epic pode conter o mapa em vez disso; uma issue rotulada funciona em todo lugar.)
- **Ticket filho**: uma issue carregando `Part of #<map>` no topo de sua descrição, vinculada ao mapa (`glab issue create --linked-issues <map> --link-type relates_to`), e labels `wayfinder:<type>` (`research`/`prototype`/`grilling`/`task`). Uma vez reivindicado, o ticket é atribuído ao dev condutor.
- **Bloqueio**: o **link de bloqueio nativo** do GitLab, a representação canônica e visível na UI. Adicione-o com a quick action `/blocked_by #<n>`, postada como uma note (`glab issue note <child> --message "/blocked_by #<blocker>"`). Links de bloqueio nativos são uma feature Premium/Ultimate; no tier gratuito (ou onde indisponível), recorra a uma linha `Blocked by: #<n>, #<n>` no topo da descrição. Um ticket está desbloqueado quando cada bloqueador está fechado.
- **Consulta de fronteira**: liste os filhos do mapa com `glab api projects/:id/issues/<map>/links`, mantendo issues abertas que carreguem uma label `wayfinder:<type>`; descarte qualquer uma com um bloqueador aberto: um link nativo `blocked_by` para uma issue aberta (`glab api projects/:id/issues/<child-iid>/links`), ou uma issue aberta na linha `Blocked by`, ou um responsável; o primeiro na ordem do mapa vence.
- **Reivindicar**: `glab issue update <n> --assignee @me`, a primeira escrita da sessão.
- **Resolver**: `glab issue note <n> --message "<answer>"`, depois `glab issue close <n>`, depois adicione um ponteiro de contexto (gist + link) sob o título `## Decisions so far` do mapa.
