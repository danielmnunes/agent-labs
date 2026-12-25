# pstack no Claude Code

As skills do pstack usam nomes do Cursor. No Claude Code, leia este arquivo uma vez por sessão e depois traduza cada nome do Cursor presente em uma skill pelas tabelas abaixo. `<pstack>` é a pasta que contém `skills/` e `docs/`. Se um campo do Cursor não tiver linha, descarte-o e avise. Nunca passe um campo ou valor que o schema da ferramenta rejeite.

## Ferramentas

| Cursor | Claude Code |
| --- | --- |
| `Task` | `Agent` |
| `AskQuestion` | `AskUserQuestion`. No modo `-p` ela não existe, então pergunte em texto puro. |
| Abrir uma todolist, ou copiar passos para a ferramenta de todolist | Use `TodoWrite` se a sessão oferecer. Caso contrário, mantenha a lista na sua resposta e atualize-a a cada fase. |
| Rodar outra skill do pstack (`/name` ou "a skill **name**") | Faça `Read` de `<pstack>/skills/<name>/SKILL.md` e siga-o. A ferramenta `Skill` recusa a maioria das skills do pstack. Quando disser ao usuário para digitá-la, escreva `/pstack:<name>`. |
| `Grep`, `Glob` | `Bash` com `rg` quando a sessão não tiver `Grep` ou `Glob`. |

## Campos de subagente

| Cursor | Claude Code |
| --- | --- |
| `subagent_type: generalPurpose` | `subagent_type: "general-purpose"` |
| `poteto-agent`, `comment-sicko` | `pstack:poteto-agent`, `pstack:comment-sicko` |
| A linha `model:` no arquivo do `poteto-agent` | Ela traz um slug do Cursor. Passe `model` e `effort` em toda chamada de `Agent` que criar um `pstack:poteto-agent`, convertidos pela tabela de Modelos, para que esse slug nunca chegue à API. |
| `readonly: true` | `subagent_type: "Explore"`. Ele mantém o `Bash`, então o briefing também diz "não edite arquivos", e você confere o `git status` depois. |
| `readonly: false` | `general-purpose`. Ele mantém os servidores MCP da sessão. |
| `environment: "cloud"` | `isolation: "worktree"`. Diga qual branch ou commit o worker deve usar no checkout. |
| `environment: "local"` | Omita. |
| `cloud_base_branch: <b>` | Diga ao worker para fazer checkout de `<b>` primeiro. |
| `run_in_background: true` | Omita. Subagentes rodam em background por padrão e avisam quando terminam. |
| `resume` | Crie um agente novo e cole o resultado anterior no briefing dele. |
| `file_attachments` | Liste os caminhos no briefing. |

## Modelos

| Cursor | Claude Code |
| --- | --- |
| `claude-<family>-<version>-<effort>[-fast]`, como `claude-opus-5-5-xhigh` | `model: "opus"` e `effort: "xhigh"`. `model` aceita apenas `opus`, `sonnet`, `haiku`, `fable`. Descarte o `-fast`. |
| Um slug `gemini-*` ou outro que não seja Claude | Omita `model` para o agente rodar no modelo da sessão, e avise. |
| `auto` ou `inherit-parent` | Omita `model`. |
| A regra `pstack-models.mdc`, `~/.cursor/rules/pstack-models.mdc` | `~/.claude/rules/pstack-models.md`. O Claude Code a carrega em toda sessão nova, então as linhas de papel dela já estão no contexto. Se não estiverem, leia o arquivo. Se o arquivo ou a linha do papel não existir, use o slug padrão da skill. |
| Um valor de papel `<model> <effort>`, como `opus high` | `model: "opus"` e `effort: "high"`. |

## setup-pstack

O Claude Code carrega todo arquivo `.md` de `~/.claude/rules/` em cada sessão nova, então o `setup-pstack` grava a regra dele ali. Siga os passos da skill com estas mudanças:

- Detectar. Os modelos detectados são os valores de `model` que o schema da ferramenta `Agent` lista, cada um com um esforço tirado dos valores de `effort`. Escreva um modelo real como `<model> <effort>`, por exemplo `opus xhigh`. O esforço é o último token, então o passo de orçamento funciona como está escrito.
- Padrões. Converta cada slug padrão pelas linhas acima: `claude-opus-5-5-xhigh-fast` é `opus xhigh`, `claude-opus-5-5-high-fast` é `opus high`, `claude-fable-5-2-high` é `fable high`, e `gemini-4-neon-xhigh` é `inherit-parent`.
- Gravar. Grave `~/.claude/rules/pstack-models.md` sem frontmatter, depois as linhas de comentário, a linha `# budget` e uma linha por papel do passo 5. Sobrescreva o arquivo inteiro. Nunca coloque as linhas de papel em `CLAUDE.md` ou `AGENTS.md`.

## Caminhos

| Cursor | Claude Code |
| --- | --- |
| `.cursor/skills/`, `~/.cursor/skills/` | `.claude/skills/`, `~/.claude/skills/` |
| `~/.cursor/plugins/`, `.cursor-plugin/plugin.json` | `~/.claude/plugins/`, `.claude-plugin/plugin.json` |
| `.cursor/rules/*.mdc`, regras sempre aplicadas | `CLAUDE.md`, ou `AGENTS.md` quando não houver `CLAUDE.md`. O Claude Code nunca lê arquivos `.mdc`. A regra de modelos é a exceção. Veja Modelos. |
| `https://github.com/cursor/plugins/blob/main/pstack/<path>` | `<pstack>/<path>` quando esse arquivo existir. O plugin traz as skills, `docs/guide/` e `README.md`. Leia a cópia local e nunca a baixe. Dê a URL ao usuário quando ele precisar de um link. |
| Transcripts em `~/.cursor/projects/<slug>/agent-transcripts/` | `~/.claude/projects/<slug>/<session>.jsonl`. O slug é o caminho do workspace com cada `/` e `.` trocados por `-`, então `/Users/you/proj` é `-Users-you-proj`. O `.jsonl` mais recente diretamente nessa pasta é a sessão atual. A pasta `<session>/subagents/` dela guarda os transcripts dos subagentes. Leia somente a pasta deste workspace. |

## Recursos exclusivos do Cursor

O Claude Code não tem Cursor Automations, Bugbot, agentes de nuvem do Cursor nem ferramenta de PR embutida. Quando um passo precisar de um deles, coloque uma linha na sua resposta, `Pulado no Claude Code: <passo>. <motivo>.`, e siga para o próximo passo. Não pare, não pergunte e não tente de novo. Quando um passo posterior precisar do que o passo pulado produziria, como uma URL ou uma chave, deixe um marcador e cite-o na linha.

| Cursor | Claude Code |
| --- | --- |
| Cursor Automations: rotinas, chamadas de rotina `update_state`, webhooks `api2.cursor.sh/automations`, despertares de rotina e pedidos de segredo via `SendToUser` | Pule com a linha. |
| Bugbot | Comentários do Bugbot em um PR do GitHub são threads de review comuns, então faça a triagem com o comando do forge que o passo indica. Pule um passo que inicia, espera ou configura o Bugbot quando o PR não tiver check nem comentário do Bugbot. |
| Agentes de nuvem do Cursor | `environment: "cloud"` vira um worktree, como em Campos de subagente. Pule um passo que precise do próprio agente de nuvem, como o status no dashboard ou a máquina dele. |
| Uma ferramenta de PR embutida | Use o comando do forge que o passo indica, como `gh pr create`. Isso não conta como pulo, então não escreva linha nenhuma. |
