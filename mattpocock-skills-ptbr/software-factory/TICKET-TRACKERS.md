# Ticket trackers

> Levantado em 2026-10, sem garantia de estar atualizado. Use para se orientar e pesquise as opções atuais por conta própria: produtos, preços, limites e betas mudam rápido.

O ticket tracker é a interface humana da factory. Cada tipo abaixo é um ponto de partida: leia o que ele é e quando uma factory o escolhe, depois confira os exemplos contra as perguntas em [Pesquisando mais](#pesquisando-mais).

## Os tipos

### 1. Tracker do git host

O tracker embutido no git host, então tickets, branches e PRs compartilham um produto, um modelo de permissões e uma identidade. Uma factory o escolhe quando é pequena, a equipe já vive no git host ou o repositório é público. Este é o projeto "Tudo no GitHub": o CI do git host preenche o slot de orchestrator sem cola. Rótulos são o roteador confiável, porque os status moram num quadro separado. Desenvolvedores externos registram tickets onde o código mora; não desenvolvedores precisam de conta, então um botão de feedback registra pela API. Git hosts autogerenciados levam seu tracker junto.

- [GitHub Issues](https://docs.github.com/en/copilot/concepts/agents/about-third-party-agents): o padrão; atribuir a agente para Copilot, Claude e Codex.
- [GitLab Issues](https://about.gitlab.com/blog/how-to-use-a-work-item-created-trigger/): fluxos do Duo Agent Platform disparados por work items.
- [Forgejo](https://forgejo.org/2026-10-release-v17-0/): autogerenciado, compatível com Actions.

Verificar: quais recursos de atribuir-a-agente ainda estão em preview e quais planos os incluem; se um agente nativo lê comentários posteriores ou só o ticket no momento da atribuição (em 2026-10, o Copilot lia apenas na atribuição).

### 2. Tracker de desenvolvimento nativo de agentes

Um SaaS independente para equipes de software que trata agentes como destinatários de primeira classe, com API de agente e seu próprio agente de programação. Uma factory o escolhe quando pessoal de produto, suporte ou design agenda trabalho, a equipe já mora lá ou se quer triagem e planejamento bem acabados. É o projeto "Tickets no Linear". Status e workflows são de primeira classe, então "movido para Ready" é um trigger limpo. Agentes aparecem como usuários de app aos quais um humano delega, e as runs podem transmitir progresso para o ticket. Os agentes nativos aqui são os mais profundos de todos os tipos, então um deles pode preencher parcialmente os slots de orchestrator e runner também.

- [Linear](https://linear.app/developers/agents): o tracker mais moldado para agentes.
- [Jira](https://support.atlassian.com/jira-software-cloud/docs/collaborate-on-work-items-with-ai-agents/): agentes disparados por status; serve uma organização já na Atlassian.
- [Shortcut](https://www.shortcut.com/help/integrations/using-ai-agents): atribua uma story ou mencione um agente num comentário.
- [YouTrack](https://www.jetbrains.com/youtrack/): workflows-as-code; autogerencia.

Verificar: status da API de agente (a do Linear era developer preview em 2026-10); como as runs de agentes nativos são medidas e cobradas; custo de assento de agente; prazos de confirmação nos webhooks de agente; qual plano libera formulários voltados ao cliente; datas de fim de vida das edições autogerenciadas.

### 3. Tracker de desenvolvimento open-source

Um tracker estilo Linear que você pode rodar na própria infraestrutura, com uma edição cloud ao lado. Uma factory o escolhe quando os dados ficam internamente (air-gapped, regulado) ou o usuário quer ler e patchear o código-fonte do tracker e ainda comprá-lo. Roteamento por estados, rótulos e propriedades customizadas funciona bem como no tipo 2; os agentes nativos são mais jovens.

- [Plane](https://developers.plane.so/dev-tools/agents/overview): parecido com Linear; usuários bot por app; agentes respondem em comentários.
- [Huly](https://github.com/hcengineering/huly-selfhost): workspace all-in-one com sincronização bidirecional com GitHub; stack pesada de operar.
- [OpenProject](https://www.openproject.org/): maduro, gerenciamento de projetos clássico.

Verificar: status dos recursos de agente (os do Plane eram beta em 2026-10); qual edição traz papéis de convidado e formulários de entrada; licença; custo operacional da stack autogerenciada.

### 4. Ferramenta geral de trabalho

Uma ferramenta de gestão de trabalho ou documentação cujo banco de dados ou lista de tarefas serve também como tracker. Uma factory a escolhe quando ela atende uma equipe não de engenharia que já mora lá, ou os tickets são sobretudo de conteúdo, operações ou pesquisa em vez de código. Formulários são o ponto forte: qualquer pessoa com o link registra um ticket. O roteamento usa propriedades flexíveis de banco de dados, então cada factory inventa seu próprio esquema. Contexto de desenvolvedor (diffs, PRs) fica a um clique no git host. Apenas SaaS.

- [Notion](https://www.notion.com/help/custom-agents): banco de dados como tracker; agentes disparam em mudanças do banco.
- [Asana](https://asana.com/product/ai/ai-teammates): AI Teammates assumem tarefas atribuídas.
- [ClickUp](https://clickup.com/brain/cloud-agents): Cloud Agents devolvem um PR na thread da tarefa.
- [Trello](https://developer.atlassian.com/cloud/trello/guides/rest-api/webhooks/): quadros e listas; webhooks mais automação Butler.

Verificar: latência e granularidade dos webhooks (em 2026-10, o Notion agrupava atualizações de conteúdo, chegando um ou dois minutos atrasadas); qual plano inclui agentes.

### 5. Tracker nativo do repo

Tickets armazenados como arquivos no repo (JSONL, Markdown), editados por agentes via CLI ou servidor MCP e mesclados como código. Uma factory o escolhe quando um único desenvolvedor conduz agentes localmente e quer o plano no git, ou como memória de trabalho de uma run ao lado de um tracker real. Um push ao git host é o único trigger, então o orchestrator compara arquivos para descobrir o que mudou. A identidade é a do git host. Registro externo é um commit ou PR, o mais fraco de todos os tipos, então a factory evolve para um tracker do git host quando outras pessoas começam a registrar tickets.

- [Beads](https://github.com/steveyegge/beads): JSONL com rastreamento de dependências, para que uma run escolha o próximo ticket desbloqueado.
- [Backlog.md](https://github.com/MrLesk/Backlog.md): tarefas Markdown com visão Kanban e servidor MCP.

### 6. Construir o próprio

O app da própria factory guarda tickets em seu banco, geralmente ao lado do orchestrator. É o projeto "Tracker próprio". Uma factory o escolhe quando o tracker *é* o produto (uma plataforma interna, uma factory de suporte voltada ao cliente) ou nenhum modelo pronto serve. Triggers viram chamadas de função; cada traço nas perguntas abaixo vira código para escrever e manter, e é por isso que a skill prefere comprar. Uma base do [Airtable](https://airtable.com/developers/web/api/webhooks-overview) com webhooks é um meio-termo já meio pronto.

## Pesquisando mais

Verifique cada candidato contra estas perguntas. Elas decidem o slot:

- **Triggers**: quais mudanças de ticket (criado, rotulado, status movido, atribuído, comentado, mencionado) emitem um webhook ou evento que o orchestrator pode transformar em run? Com que rapidez e granularidade?
- **Roteamento**: quais rótulos, status ou campos uma run pode ler para saber seu tipo (explore, implement, rework)?
- **Thread**: um humano pode responder a um agente nos comentários, e essa resposta dispara a próxima run?
- **Identidade**: existe API mais identidade de bot, para que as runs ajam como elas mesmas e humanos distingam agente de colega? O bot custa um assento?
- **Agentes nativos**: um ticket pode ser atribuído diretamente a um agente? Quais agentes, em qual plano, medidos como? O que ele lê: o ticket na atribuição ou a thread inteira?
- **Registro externo**: como um ticket source ou cliente cria tickets: formulários, e-mail, chat, API? Qual plano libera isso?
- **Hospedagem**: apenas SaaS ou autogerenciado, e sob qual licença?

As respostas moram em fontes primárias: a referência da API e dos webhooks (listas de eventos, payloads, regras de entrega e retentativa), as docs de desenvolvedor de agente ou app, a página de preços e a tabela de comparação de planos, e o changelog ou as notas de release. Prefira estas a posts de blog e sites de comparação.

Mais desatualizados primeiro: recursos de agente e seu status de preview ou beta, medição de agentes e preços de créditos, bloqueio por plano de agentes e formulários, limites de taxa, e aquisições, fechamentos e datas de fim de vida de edições autogerenciadas. Listas de eventos de webhook e modelos de roteamento mudam devagar.

## Armadilhas duradouras

Verifique se cada uma ainda vale antes de depender dela:

- **A armadilha do `GITHUB_TOKEN` do GitHub**: mudanças feitas com o `GITHUB_TOKEN` padrão não disparam novas execuções de workflow. Uma run que rotula ou comenta num ticket para disparar a próxima run precisa agir com um token de GitHub App.
- **Contexto no momento da atribuição**: alguns agentes nativos leem o ticket só quando atribuídos, então contexto posterior vai para o PR.
- **Webhooks de agente esperam confirmação rápida**: o orchestrator confirma na hora e inicia a run depois.
- **Webhooks agrupados em ferramentas gerais** chegam atrasados; uma factory que precisa de runs rápidas dispara em mudanças de propriedade ou escolhe outro tipo.
