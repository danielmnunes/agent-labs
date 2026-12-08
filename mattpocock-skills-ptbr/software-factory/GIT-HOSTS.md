# Git hosts

> Levantado em 2026-10, sem garantia de estar atualizado. Use para se orientar e pesquise as opções atuais por conta própria: produtos, preços, limites e betas mudam rápido.

## Os tipos

### Plataformas all-in-one

O git host reunido a um ticket tracker, um sistema de CI que serve de orchestrator e runners hospedados, todos compartilhando um fluxo de eventos e um modelo de permissões. Um produto preenche git host, ticket tracker, orchestrator e runner, e as páginas de run do CI costumam cobrir também a observability platform. Todo evento de PR, review, rótulo e checagem é ao mesmo tempo um webhook e um trigger nativo, então este tipo tem o catálogo de triggers mais rico.

**Escolha quando** a factory começa pequena, o código já mora lá ou o usuário quer uma única fatura e um único login. Este é o projeto "Tudo no GitHub" em [SKILL.md](SKILL.md). Os fornecedores também oferecem seus próprios agentes, que ou competem com as runs do usuário ou se encaixam como uma delas.

- [GitHub](https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api): o padrão; Issues, Actions, Apps e o maior ecossistema de integrações.
- [GitLab](https://about.gitlab.com/pricing/): issues, merge requests, CI/CD e runners em um produto, SaaS ou autogerenciado.

### Git hosts de suíte

Um git host vendido como um módulo de uma suíte maior, em que o ticket tracker é um produto irmão (Jira, Azure Boards) ligado por links e webhooks. Os eventos do tracker chegam num segundo fluxo, então o orchestrator junta duas fontes de eventos.

**Escolha quando** a organização já usa a suíte e seus humanos vivem no Jira ou no Azure Boards. A factory herda esse tracker como interface humana.

- [Bitbucket Cloud](https://support.atlassian.com/bitbucket-cloud/docs/api-request-limits/): o git host da Atlassian, pareado com Jira e Bitbucket Pipelines.
- [Azure DevOps (Azure Repos)](https://learn.microsoft.com/en-us/azure/devops/integrate/concepts/rate-limits): Repos, Boards, Pipelines e identidades Entra numa mesma organização, então preenche os quatro slots.
- [AWS CodeCommit](https://aws.amazon.com/blogs/devops/aws-codecommit-returns-to-general-availability/): um git host simples com identidades IAM; combine com um tracker e CI externos.

### Git hosts autogerenciados

Um git host que o usuário roda na própria infraestrutura, geralmente ao lado do orchestrator e dos runners na mesma rede. O operador define os limites de taxa, então o teto é o hardware. O usuário é responsável por upgrades, backups e uptime de cada slot que ele preenche.

**Escolha quando** o código precisa ficar on-premises ou air-gapped, o usuário quer custo zero por assento, ou um orçamento de API SaaS sufoca uma factory movimentada. Forgejo e Gitea servem equipes pequenas e incluem issues e CI compatível com GitHub Actions; GitLab self-managed e GitHub Enterprise Server servem organizações e mantêm seus Apps e service accounts.

- [Forgejo](https://forgejo.org/2026-10-release-v17-0/): governado pela comunidade, leve, com Forgejo Actions.
- [Gitea](https://about.gitea.com/): leve com Gitea Actions; também vendido gerenciado.
- [GitLab self-managed](https://about.gitlab.com/install/) e [GitHub Enterprise Server](https://docs.github.com/en/enterprise-server@latest): as plataformas completas na infraestrutura do próprio usuário.

### Git hosts com foco em review e descentralizados

Git hosts cujo modelo de review sai do formato branch-e-PR: patchsets por commit com rótulos votados, ou repositórios federados entre nós administrados por usuários. A maioria das ferramentas de factory pressupõe PRs, então espere construir mais cola. No Gerrit, uma checagem automatizada vota `Verified` a partir de uma conta de bot e um humano vota `Code-Review`.

**Escolha quando** a equipe do usuário já faz review assim, ou valoriza federação acima de ecossistema.

- [Gerrit](https://www.gerritcodereview.com/): review de patchset com votos em rótulos; o modelo do Android e do Chromium.
- [Tangled](https://blog.tangled.org/ci/): hospedagem de git no AT Protocol com PRs empilhados e seu próprio runner de CI.

### Git hosts nativos de agentes

Novos git hosts construídos em torno de agentes como autores principais: alto volume de commits, leituras no servidor em vez de clones e atribuição por agente. Todo o tipo é nascente (em 2026-10), então portões e limites de taxa podem não estar publicados: pergunte ao fornecedor.

**Escolha quando** a factory roda muitas runs concorrentes contra um repositório grande e tempo de clone ou limites de API dominam. Faça um piloto num espelho de um único repositório, mantendo o GitHub como plano B.

- [Cursor Origin](https://cursor.com/origin): do time do Graphite, com sincronização com GitHub e webhooks assinados de PR, review e push.
- [GitLab next-gen SCM](https://about.gitlab.com/blog/gitlab-next-gen-scm/): backend do GitLab reconstruído com APIs de agente sem clone.

### Armazenamento de git para runs

Repositórios git headless, API-first, criados às milhares: branches, commits e diffs, sem PRs, reviews ou portões. Preenchem metade do slot, com tokens de curta duração por repositório emitidos a cada run.

**Escolha quando** as runs precisam de repositórios descartáveis baratos por run ou forks (um fork por ticket, estado de trabalho de um agente) e o PR ainda chega a um git host completo dos tipos acima.

- [Cloudflare Artifacts](https://www.cloudflare.com/product/artifacts/): armazenamento compatível com git no Workers; faça fork de uma baseline por tarefa.
- [Pierre code.storage](https://code.storage/docs): API de git white-label com branches efêmeros.

## Pesquisando mais

Verifique cada candidato contra estas perguntas:

1. **Triggers**: quais eventos (PR aberto, push, review enviado, rótulo adicionado, checagem concluída) chegam ao orchestrator como webhooks, e as entregas são assinadas?
2. **Identidade**: uma run pode agir como identidade dedicada de bot ou app? Isso mantém as runs atribuíveis, permite que uma run de review automatizado aprove um PR escrito por outra identidade e decide se os próprios pushes de uma run disparam a próxima run.
3. **Portões**: checks obrigatórios, aprovações obrigatórias e proteção de branch estão disponíveis no plano e na visibilidade de repositório do usuário, e um bot pode ficar numa lista de exceção?
4. **Limites de taxa**: qual orçamento de API cada run em cada runner compartilha, por qual unidade (instalação, token, usuário, workspace) e como ele escala?
5. **Slots preenchidos**: quais de ticket tracker, orchestrator, runner e observability platform o mesmo produto cobre?

Encontre as respostas em fontes primárias: a referência da REST API e dos webhooks, a página de limites de taxa, a página de preços e comparação de planos, a documentação de tokens de acesso ou apps, e o changelog ou as notas de release.

O que fica desatualizado mais rápido: status de beta e preview (todo o tipo nativo de agente e o de armazenamento de git), números de limite de taxa, qual plano libera portões e disponibilidade após aquisições, fechamentos e reaberturas. Em 2026-10, por exemplo, o AWS CodeCommit havia reaberto para novos clientes e o Bitbucket Data Center era vendido apenas como licença híbrida com o Cloud.

## Armadilhas duradouras

Verifique se cada uma ainda vale antes de o projeto depender dela.

- **O `GITHUB_TOKEN` encerra cadeias.** Eventos causados pelo token embutido do Actions não iniciam novas execuções de workflow (exceto `workflow_dispatch` e `repository_dispatch`), então uma run que faz push com ele interrompe silenciosamente a próxima run. Dê às runs uma identidade de GitHub App desde o primeiro dia.
- **Portões costumam ficar atrás de plano pago.** Em 2026-10, rulesets do GitHub em repositórios privados exigiam Pro, Team ou Enterprise; regras de aprovação do GitLab exigiam Premium; e merge checks obrigatórios do Bitbucket exigiam Premium.
- **Limites de taxa são por identidade, e o tipo do bot os muda.** Em 2026-10, uma instalação de GitHub App recebia 5.000 requisições/hora contra 1.000 do `GITHUB_TOKEN`; tokens de usuário do Bitbucket ficavam na taxa base enquanto tokens de acesso escalavam; o Azure DevOps aumenta o orçamento de um bot conforme seu nível de acesso.
- **Trackers de suíte significam dois fluxos de eventos.** O orchestrator junta os eventos do git host e do ticket tracker por conta própria.
