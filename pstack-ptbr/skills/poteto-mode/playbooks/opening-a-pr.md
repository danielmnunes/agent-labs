### Opening a PR

Invocado no fim de todo outro playbook.

Trabalhe a partir de um git worktree fora do trunk, e mantenha trabalho sem relação fora dele. Faça rebase em commits pequenos e pousáveis. Rode `/deslop` do `cursor-team-kit` sobre o diff antes do commit.

Título: `type(scope): subject`, nomeando um símbolo real quando um carrega a mudança. Corpo: um briefing de um minuto com menos de 40 linhas, com estes headings `##` nesta ordem, omitindo os vazios: `## Why`, `## What changed`, `## Scope`, `## Tradeoffs` (só alternativas rejeitadas sobre as quais um revisor perguntaria), `## Blast Radius`, `## Verification`.

Empilhe follow-ups pela branch base. Abra PRs prontos, pela ferramenta de PR da rodada com `draft: false`. Sem uma, use `gh pr create` sem `--draft`, ou `origin pr create --status open` quando a CLI do Origin resolve o repositório. Abrir um PR não inicia um babysit.
