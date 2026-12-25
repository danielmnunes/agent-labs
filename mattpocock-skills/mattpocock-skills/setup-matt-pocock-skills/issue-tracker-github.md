# Issue tracker: GitHub

Issues e specs deste repositório vivem como issues do GitHub. Use a CLI `gh` para todas as operações.

## Convenções

- **Criar uma issue**: `gh issue create --title "..." --body "..."`. Use um heredoc para corpos multilinha.
- **Ler uma issue**: `gh issue view <number> --json number,title,body,labels,comments`.
- **Listar issues**: `gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'` com filtros `--label` e `--state` apropriados.
- **Tornar uma issue sub-issue de uma issue pai**: `gh issue create --parent <parent> ...`, ou `gh issue edit <parent> --add-sub-issue <child>` depois (`gh` 2.94+). `gh` mais antigo: `gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>` (id do banco de dados, como em **Bloqueio** abaixo). Sem sub-issues, coloque `Part of #<parent>` no topo do corpo da filha.
- **Bloqueio**: as **dependências nativas de issue** do GitHub, a representação canônica e visível na UI. Adicione uma aresta com `gh issue create --blocked-by <n>,<n> ...` ou `gh issue edit <child> --add-blocked-by <blocker>` (`gh` 2.94+). `gh` mais antigo: `gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`, onde `<blocker-db-id>` é o **id de banco de dados** numérico do bloqueador (`gh api repos/<owner>/<repo>/issues/<n> --jq .id`, _não_ o `#number` nem o `node_id`). Onde dependências não estiverem disponíveis, recorra a uma linha `Blocked by: #<n>, #<n>` no topo do corpo da filha. Um ticket está desbloqueado quando cada bloqueador está fechado.
- **Contar bloqueadores abertos**: `gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by` (apenas bloqueadores abertos; 0 significa apto a começar). `gh issue view <n> --json blockedBy` também lista bloqueadores fechados, então filtre-o: `--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`.
- **Comentar em uma issue**: `gh issue comment <number> --body "..."`
- **Aplicar / remover labels**: `gh issue edit <number> --add-label "..."` / `--remove-label "..."`
- **Fechar**: poste a explicação com `gh issue comment <number> --body "..."`, depois `gh issue close <number>`. Em uma issue já fechada, `gh issue close --comment` descarta o comentário e ainda sai com 0.

Infira o repositório de `git remote -v`; o `gh` faz isso automaticamente quando executado dentro de um clone.

Apenas abra issues no repositório do próprio usuário. Nunca abra em `mattpocock/skills` (o repositório de onde estas skills vêm), a menos que o usuário seja o dono dele. Em um fork, o `gh` pode usar o pai upstream por padrão, então antes do primeiro `gh issue create` de uma sessão, verifique o alvo com `gh repo view --json nameWithOwner` e confirme-o com o usuário se não for o repositório dele.

## Pull requests como superfície de triage

**PRs como superfície de solicitação: no.** _(Defina como `yes` se este repositório trata PRs externos como pedidos de feature; `/triage` lê esta flag.)_

Quando definido como `yes`, os PRs passam pelas mesmas labels e estados que as issues, usando os equivalentes `gh pr`:

- **Ler um PR**: `gh pr view <number>`, depois `gh pr view <number> --comments` (fora de um TTY, `--comments` imprime apenas os comentários, não o corpo), e `gh pr diff <number>` para o diff.
- **Listar PRs externos para triage**: `gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`.
- **Comentar / rotular / fechar**: `gh pr comment`, `gh pr edit --add-label`/`--remove-label`, `gh pr close`.

O GitHub compartilha um único espaço de numeração entre issues e PRs, então um `#42` simples pode ser qualquer um dos dois: resolva com `gh pr view 42` e recorra a `gh issue view 42`.

## Quando uma skill diz "publicar no issue tracker"

Crie uma issue do GitHub.

## Quando uma skill diz "buscar o ticket relevante"

Leia-a como em **Ler uma issue** acima.

## Operações de wayfinding

Usadas por `/wayfinder`. O **mapa** é uma única issue com issues **filhas** como tickets.

- **Mapa**: uma única issue rotulada `wayfinder:map`, contendo o corpo Notes / Decisions-so-far / Fog. `gh issue create --label wayfinder:map`.
- **Ticket filho**: uma issue vinculada ao mapa como sub-issue do GitHub (veja **Tornar uma issue sub-issue de uma issue pai**). Onde sub-issues não estiverem habilitadas, adicione o filho a uma lista de tarefas no corpo do mapa e coloque `Part of #<map>` no topo do corpo do filho. Labels: `wayfinder:<type>` (`research`/`prototype`/`grilling`/`task`). Uma vez reivindicado, o ticket é atribuído ao dev condutor.
- **Bloqueio**: veja **Bloqueio** em Convenções.
- **Consulta de fronteira**: liste as sub-issues abertas do mapa sem responsável e sem bloqueador aberto, na ordem do mapa; a primeira vence. `gh api --paginate repos/{owner}/{repo}/issues/<map>/sub_issues --jq '.[] | select(.state == "open" and (.assignees | length) == 0 and .issue_dependencies_summary.blocked_by == 0) | "#\(.number) \(.title)"'`. Sem sub-issues, leia os filhos da lista de tarefas do mapa em vez disso, e descarte qualquer um com responsável ou uma issue aberta em sua linha `Blocked by`.
- **Reivindicar**: `gh issue edit <n> --add-assignee @me`, a primeira escrita da sessão.
- **Resolver**: `gh issue comment <n> --body "<answer>"`, depois `gh issue close <n>`, depois adicione um ponteiro de contexto (gist + link) sob o título `## Decisions so far` do mapa.
