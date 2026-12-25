---
name: setup-matt-pocock-skills
description: "Configure este repositório para as skills de engenharia: monte seu issue tracker, vocabulário de labels de triage e layout de docs de domínio. Execute uma vez antes do primeiro uso das outras skills de engenharia."
disable-model-invocation: true
---

# Setup das Skills do Matt Pocock

Gere a configuração por repositório que as skills de engenharia pressupõem:

- **Issue tracker**: onde as issues vivem (GitHub por padrão; markdown local também é suportado de saída)
- **Labels de triage**: as strings usadas para os cinco papéis canônicos de triage
- **Docs de domínio**: onde `GLOSSARY.md` e ADRs vivem, e as regras do consumidor para lê-los

Esta é uma skill orientada por prompt, não um script determinístico. Explore, apresente o que você encontrou, confirme com o usuário, depois escreva.

## Processo

### 1. Explore

Olhe o repositório atual para entender seu estado inicial. Leia o que existir; não presuma:

- `git remote -v` e `.git/config`: isto é um repositório GitHub? Qual?
- `AGENTS.md` e `CLAUDE.md` na raiz do repositório: algum existe? Já há uma seção `## Agent skills` em algum deles?
- `GLOSSARY.md` e `GLOSSARY-MAP.md` na raiz do repositório, e os legados `CONTEXT.md` / `CONTEXT-MAP.md`. Se um arquivo legado existir e for um glossário de termos de domínio (e não, por exemplo, o arquivo de contexto do agente para o qual o `CLAUDE.md` aponta), ofereça-se para fazer `git mv` dele para seu nome `GLOSSARY` e reescrever esses nomes em `docs/agents/domain.md`.
- `docs/adr/` e quaisquer diretórios `src/*/docs/adr/`
- `docs/agents/`: a saída anterior desta skill já existe?
- `.scratch/`: um sinal de que uma convenção de issue tracker em markdown local já está em uso
- A skill `triage` está instalada? (uma pasta da skill `triage` ao lado desta, ou `triage` nas suas skills disponíveis.) Isto decide se a Seção B se executa.
- [Bounded contexts](https://martinfowler.com/bliki/BoundedContext.html), no sentido de DDD. Quase todo repositório tem apenas um.

### 2. Apresente achados e pergunte

Resuma o que está presente e o que está faltando. Depois percorra as seções em ordem. Uma seção, uma resposta, depois a próxima.

Lidere cada seção com a resposta recomendada para que o usuário possa aceitá-la com uma palavra. Dê uma explicação de uma linha apenas quando a escolha genuinamente se ramificar; pule a seção inteiramente quando a exploração já a tiver resolvido (Seção B quando `triage` não estiver instalada, Seção C quando houver apenas um bounded context).

**Seção A: Issue tracker.**

> Explicação: O "issue tracker" é onde as issues vivem neste repositório. Skills como `to-tickets`, `triage` e `to-spec` leem dele e escrevem nele. Elas precisam saber se devem chamar `gh issue create`, escrever um arquivo markdown sob `.scratch/`, ou seguir algum outro fluxo que você descreva. Escolha o lugar onde você realmente acompanha o trabalho deste repositório.

Postura padrão: estas skills foram projetadas para o GitHub. Se um `git remote` apontar para o GitHub, proponha isso. Se um `git remote` apontar para o GitLab (`gitlab.com` ou um host self-hosted), proponha o GitLab. Caso contrário (ou se o usuário preferir), ofereça:

- **GitHub**: as issues vivem no GitHub Issues do repositório (usa a CLI `gh`)
- **GitLab**: as issues vivem no GitLab Issues do repositório (usa a CLI [`glab`](https://gitlab.com/gitlab-org/cli))
- **Markdown local**: as issues vivem como arquivos sob `.scratch/<feature>/` neste repositório (bom para projetos solo ou repositórios sem remote)
- **Outro** (Jira, Linear, etc.): peça ao usuário para descrever o fluxo em um parágrafo; a skill o registrará como prosa livre

Registre a escolha em `docs/agents/issue-tracker.md`. Os templates do GitHub e do GitLab trazem uma flag "PRs como superfície de solicitação", desligada **por padrão**. Deixe-a desligada: um usuário que queira PRs externos na fila de triage pode ligar a flag no arquivo depois.

Um tracker GitHub ou GitLab precisa de um repositório acessível. Quando o usuário escolher um e nenhum `git remote` apontar para esse host, obtenha a URL do repositório com ele e conecte-a (`git init` se necessário, `git remote add origin <url>`) antes de prosseguir. Concluído quando `gh repo view` / `glab repo view` imprimir o projeto a partir deste diretório; se não conseguir, pare e diga ao usuário o que está faltando.

**Seção B: Vocabulário de labels de triage.** Pule esta seção inteiramente se a skill `triage` não estiver instalada (a exploração lhe disse), já que uma skill não instalada não precisa de labels.

Se estiver instalada, faça exatamente uma pergunta:

> Você quer manter as labels de triage padrão? (recomendado: **yes**)

Os padrões são os cinco papéis canônicos, cada string de label igual ao seu nome: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. Com **sim (yes)**, escreva-as como estão. Apenas se o usuário disser não, normalmente porque seu tracker já usa outros nomes (ex.: `bug:triage` para `needs-triage`), colete os overrides para que `triage` aplique labels existentes em vez de criar duplicatas.

**Seção C: Docs de domínio.** Use **single-context** por padrão (um `GLOSSARY.md` + `docs/adr/` na raiz do repositório). Isto cabe em quase todo repositório; escreva-o sem perguntar.

Ofereça **multi-context** (um `GLOSSARY-MAP.md` na raiz apontando para arquivos `GLOSSARY.md` por contexto) apenas quando a exploração encontrar vários bounded contexts. Depois confirme qual layout eles querem.

### 3. Confirme e edite

Mostre ao usuário um rascunho de:

- O bloco `## Agent skills` a adicionar ao arquivo que estiver sendo editado entre `CLAUDE.md` / `AGENTS.md` (veja o passo 4 para as regras de seleção)
- O conteúdo de `docs/agents/issue-tracker.md`, `docs/agents/domain.md` e `docs/agents/triage-labels.md` (o último apenas quando `triage` estiver instalada)

Deixe-o editar antes de escrever.

### 4. Escreva

**Escolha o arquivo a editar:**

- Se `CLAUDE.md` existir, edite-o.
- Senão, se `AGENTS.md` existir, edite-o.
- Se nenhum existir, pergunte ao usuário qual criar; não escolha por ele.

Nunca crie `AGENTS.md` quando `CLAUDE.md` já existir (ou vice-versa); sempre edite o que já está lá.

Se um bloco `## Agent skills` já existir no arquivo escolhido, atualize seu conteúdo in-place em vez de acrescentar uma duplicata. Não sobrescreva edições do usuário nas seções ao redor.

O bloco:

```markdown
## Agent skills

### Issue tracker

[one-line summary of where issues are tracked]. See `docs/agents/issue-tracker.md`.

### Triage labels

[one-line summary of the label vocabulary]. See `docs/agents/triage-labels.md`.

### Domain docs

[one-line summary of layout: "single-context" or "multi-context"]. See `docs/agents/domain.md`.
```

No GitLab, termine o resumo da seção `### Issue tracker` com: "Write merge request (MR) descriptions with the `pr` skill."

Inclua o sub-bloco `### Triage labels`, e escreva `docs/agents/triage-labels.md`, apenas quando `triage` estiver instalada e a Seção B tiver executado. Quando não estiver, ambos são omitidos.

Quando a Seção B executou no GitHub ou no GitLab, crie cada label configurado que o tracker não tiver (`gh label create` / `glab label create`).

Depois escreva os arquivos de docs usando os templates semente nesta pasta da skill como ponto de partida:

- [issue-tracker-github.md](./issue-tracker-github.md): issue tracker do GitHub
- [issue-tracker-gitlab.md](./issue-tracker-gitlab.md): issue tracker do GitLab
- [issue-tracker-local.md](./issue-tracker-local.md): issue tracker em markdown local
- [triage-labels.md](./triage-labels.md): mapeamento de labels (apenas se `triage` estiver instalada)
- [domain.md](./domain.md): regras do consumidor de docs de domínio + layout

Para issue trackers "outros", escreva `docs/agents/issue-tracker.md` do zero usando a descrição do usuário.

### 5. Concluído

Diga ao usuário que o setup está completo. Mencione que ele pode editar `docs/agents/*.md` diretamente depois; reexecutar esta skill só é necessário se ele quiser trocar de issue tracker ou recomeçar do zero.
