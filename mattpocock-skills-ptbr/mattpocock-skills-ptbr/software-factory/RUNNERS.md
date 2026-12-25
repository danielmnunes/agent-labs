# Runners

> Levantado em 2026-10, sem garantia de estar atualizado. Use para se orientar e pesquise as opções atuais por conta própria: produtos, preços, limites e betas mudam rápido.

Um runner é **descartável**: toda run começa numa máquina limpa e não deixa nada para trás. Cinco tipos preenchem o slot. Eles diferem sobretudo em quem possui o loop do agente e quem possui a máquina:

| Tipo | Loop do agente | Máquina | Também preenche |
| --- | --- | --- | --- |
| Runner de CI | seu, dentro do job de CI | do fornecedor de CI, ou seu | orchestrator, observability platform |
| API de microVM | seu, no orchestrator ou no runner | do provedor | nada |
| Plataforma de agente incluída | do fornecedor | do fornecedor | parte do orchestrator, observability platform |
| Worker trazido por você | do fornecedor | seu | parte do orchestrator, observability platform |
| Sua VPS ou containers | seu | seu | nada |

A escolha de runner é por run: um runner de CI barato para runs de review e uma microVM para runs de implementação é um projeto normal.

## Runners de CI

Uma VM ou pod nova por job de CI, iniciada pelo próprio motor de workflows do git host; a CLI do agente é um passo do job. O orchestrator inicia uma run com um trigger de workflow (issue, PR, agendamento, disparo manual), e um grupo de concorrência impede que duas runs atuem no mesmo ticket. Runners hospedados são descartáveis por construção; runners autogerenciados chegam lá por um modo efêmero, um pod por job, excluído depois. O custo é por minuto.

**Escolha quando** o git host é GitHub ou GitLab e todo trigger é evento do git host ou um relógio: o arquivo de workflow é o orchestrator e a página de run é a observability platform, então um produto preenche três slots.

Pontos de partida:
- [GitHub Actions](https://docs.github.com/en/actions/reference/limits): o padrão para uma factory toda no GitHub; [preços](https://docs.github.com/en/billing/reference/actions-runner-pricing).
- [Claude Code GitHub Action](https://code.claude.com/docs/en/github-actions): Claude Code como passo de workflow.
- [Runners hospedados do GitLab](https://docs.gitlab.com/ci/runners/hosted_runners/linux/): uma VM efêmera por job.
- [Actions Runner Controller](https://docs.github.com/en/actions/concepts/runners/actions-runner-controller): autogerenciado, um pod efêmero por job no Kubernetes do usuário.

## APIs de microVM

Uma chamada de SDK cria uma microVM isolada (os fornecedores dizem "sandbox") em cerca de um segundo; o orchestrator executa comandos nela ou inicia uma CLI de agente dentro dela. O custo é por segundo de vCPU e RAM. O orchestrator cria uma por run, a encerra no fim e define um timeout como rede de segurança. Os provedores também vendem persistência (pausar/retomar, snapshots, discos); uma factory a usa como cache e mantém a memória entre runs no ticket tracker, no git host e no orchestrator.

**Escolha quando** a factory tem seu próprio orchestrator (um servidor, uma fila) e quer muitas runs curtas e paralelas sem máquinas para gerenciar. Compare pelo tempo máximo de run, teto de concorrência e se o tempo esperando o modelo é cobrado: em 2026-10, a Vercel cobrava apenas CPU ativa, então esperar pelo modelo era quase gratuito lá.

Pontos de partida: [E2B](https://e2b.dev/pricing), [Daytona](https://www.daytona.io/pricing), [Modal Sandboxes](https://modal.com/docs/guide/sandboxes), [Vercel Sandbox](https://vercel.com/docs/vercel-sandbox/pricing).

## Plataformas de agente incluídas

Um agente de programação hospedado com runner incluído: o fornecedor provisiona uma VM ou container novo por run, roda seu próprio loop de agente lá e faz push de um branch ou PR. Só o branch sobrevive. As runs começam por uma menção @ ou atribuição no git host ou ticket tracker, mensagem de chat, agendamento ou chamada HTTP, então a plataforma preenche boa parte do orchestrator; sua visão de transcrição preenche a observability platform. O custo entra numa assinatura ou assento, ou é cobrado por run.

**Escolha quando** o usuário quer o mínimo de peças móveis e está satisfeito com o agente daquele fornecedor. Confirme que os triggers cobrem o ticket tracker do usuário.

Pontos de partida:
- [Claude Code na nuvem](https://code.claude.com/docs/en/claude-code-on-the-web), com [tarefas agendadas](https://code.claude.com/docs/en/routines) para cron, API e triggers de eventos do GitHub.
- [Claude Managed Agents](https://platform.claude.com/docs/en/managed-agents/overview): API-first; crie uma run contra um environment e faça stream dos eventos.
- [Codex na nuvem](https://developers.openai.com/codex/cloud): um container por tarefa.
- [Copilot coding agent](https://docs.github.com/en/copilot/concepts/agents/coding-agent/about-coding-agent): atribua uma issue ao Copilot; o runner dele é um runner do GitHub Actions.

## Worker trazido por você

A plataforma incluída mantém seu loop de agente e sua fila de runs, mas as chamadas de ferramenta executam num worker que o usuário hospeda. O worker faz polling outbound do fornecedor, reivindica uma run, a executa e sai: o mesmo formato de um runner de CI autogerenciado. A descartabilidade é responsabilidade do usuário: rode o worker no Kubernetes ou numa API de microVM para que cada run tenha disco limpo. O custo é o assento ou uso do fornecedor mais as máquinas do usuário.

**Escolha quando** o usuário quer um agente incluído, mas as runs precisam acessar rede privada, manter dados nas máquinas do usuário ou usar hardware customizado.

Pontos de partida: [environments autogerenciados do Claude Code](https://code.claude.com/docs/en/self-hosted-environments), [pool autogerenciado do Cursor](https://cursor.com/docs/cloud-agent/self-hosted-pool), [Copilot coding agent no ARC](https://docs.github.com/en/copilot/how-tos/use-copilot-agents/coding-agent/customize-the-agent-environment).

## Sua VPS ou containers

Uma máquina que o usuário aluga ou opera, com um container (ou máquina) novo por run: a máquina pode viver meses, o container vive uma run. O tempo máximo de run é o prazo que o orchestrator definir. A descartabilidade vem de `docker run --rm`, de um Job do Kubernetes com `ttlSecondsAfterFinished: 0` ou de uma máquina destruída no fim; todo cache fica num caminho que a próxima run trata como opcional. O custo é mensal fixo, ou por segundo enquanto roda.

**Escolha quando** as runs são longas, constantes ou pesadas, o custo por hora domina, ou um servidor já hospeda o orchestrator.

Pontos de partida: [Fly Machines](https://docs.fly.io/machines/overview) ([preços](https://docs.fly.io/about/pricing)), [Hetzner Cloud](https://www.hetzner.com/cloud/) com Docker, [Jobs do Kubernetes](https://kubernetes.io/docs/concepts/workloads/controllers/job/).

## Pesquisando mais

### As perguntas que decidem o slot

Verifique cada candidato contra estas, com as runs da factory em mãos:

1. **Como o orchestrator inicia uma?** Um trigger de workflow, uma chamada de SDK, uma menção @, uma chamada HTTP ou uma fila do fornecedor que um worker reivindica. Isso se encaixa no orchestrator que o projeto já nomeou?
2. **Qual o tempo máximo de run e o teto de concorrência?** Encontre o timeout padrão e o limite máximo, por nível de plano, e o que acontece no teto. Compare com a run mais longa e o pico mais movimentado do projeto.
3. **Como é o custo?** Por minuto, por segundo de vCPU e RAM, apenas CPU ativa, por run, por assento ou mensal fixo. O tempo esperando o modelo é cobrado? Os tokens de modelo estão dentro do preço ou adicionais?
4. **Como se consegue descartabilidade?** Limpa por padrão, flag efêmera ou teardown do próprio orchestrator. Quais recursos de persistência existem e o projeto consegue mantê-los apenas como cache?
5. **O que uma run consegue alcançar?** Acesso a rede privada, firewall ou allowlist de saída, como os segredos chegam ao runner e quem mais pode lê-los.
6. **Quais outros slots ele preenche?** Conte os triggers que ele lê como cobertura de orchestrator, e sua página de run ou transcrição como cobertura de observability platform.

### Onde as respostas moram

- A **página de limites ou cotas** e a **página de preços** do fornecedor, em vez da página de apresentação.
- A **referência do SDK ou da API** para a chamada de criação: timeout, ciclo de vida e parâmetros de rede.
- As **docs de segurança ou rede** para firewalls, allowlists e manuseio de segredos.
- O **changelog ou as notas de release** para status de beta, preview e GA, e para bloqueio por plano (Team, Enterprise).
- Para runners de CI, as **docs de cobrança** do git host.

### O que fica desatualizado mais rápido

- **Preços e franquias gratuitas.** Em 2026-10, o GitHub havia anunciado uma taxa por minuto para runners autogerenciados e depois a adiou.
- **Status de beta, preview e acesso antecipado**, e quais planos liberam um recurso. Em 2026-10, Claude Managed Agents e os environments autogerenciados do Claude Code estavam ambos em beta.
- **Timeouts padrão e tempo máximo de run** por nível.
- **Integrações de trigger** em plataformas incluídas: quais ticket trackers e ferramentas de chat iniciam uma run.
- **Tempos de inicialização**, que são afirmações do fornecedor; meça-os se importarem.

Os traços dos tipos acima (quem possui o loop, quem possui a máquina, quais slots preenche) mudam devagar; confie neles mais do que em qualquer número aqui.
