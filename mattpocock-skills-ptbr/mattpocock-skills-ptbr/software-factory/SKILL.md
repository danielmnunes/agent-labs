---
name: software-factory
description: "Linguagem compartilhada para projetar uma software factory: as tarefas que ela executa e os serviços aos quais se conecta."
disable-model-invocation: true
---

Uma **software factory** é um sistema de agentes que transforma tickets, PRs e agendamentos em código mesclado, implantado em infraestrutura remota escolhida pelo usuário. Esta skill é a linguagem para projetar uma. Use estes termos, e somente estes, ao discutir ou esboçar uma factory; quando o usuário usar uma palavra listada em _Evite_, diga o termo canônico.

## Tarefas e execuções

**Task**:
Um tipo de trabalho que a factory realiza, definido uma vez e executado muitas vezes: review, explore, implement, ratchet. Uma task pode trabalhar em um ticket, num PR ou na codebase como um todo.
_Evite_: job, workflow, action, como nomes para a task. O arquivo de workflow de um fornecedor de CI e seus jobs são onde uma task é conectada, não a task.

**Trigger**:
O evento que inicia uma run: uma mudança no ticket tracker ou no git host, um relógio no orchestrator, ou outra run.

**Run**:
Uma execução de uma task em um runner, do trigger ao término, tratada como caixa-preta. Uma run dispara outras runs diretamente, por lógica no orchestrator, ou mudando o ticket tracker ou o git host. Uma run nunca espera por um humano: ela termina, e a mudança posterior do humano no ticket tracker ou no git host dispara uma nova run.
_Evite_: session

**Runner**:
A máquina descartável onde uma run executa. Nada nela sobrevive à run, mesmo que a máquina em si seja de longa duração: a única memória que uma run tem de runs anteriores é o ticket tracker, o git host e o orchestrator.
_Evite_: server, host, box, compute, sandbox

## Serviços

**Ticket tracker**:
Onde os tickets moram e a interface humana da factory: humanos agendam trabalho registrando tickets, conversam com agentes nos comentários, e suas mudanças nos tickets disparam runs.
_Evite_: issue tracker, ticket manager, project board

**Ticket source**:
Qualquer coisa fora da factory que cria tickets no ticket tracker: um botão de feedback, um monitor, um rastreador de erros, uma caixa de entrada.
_Evite_: data source, trigger source, intake

**Git host**:
Onde branches, PRs e reviews moram.
_Evite_: code host, forge, repo

**Orchestrator**:
O componente que recebe triggers, inicia runs nos runners e registra quais runs estão na fila, em andamento ou concluídas.
_Evite_: dispatcher, scheduler, control plane

**Observability platform**:
Onde os runners enviam logs, traces e status, para que um humano veja o que aconteceu dentro de cada run. Opcional: o produto que ocupa o slot de runner ou orchestrator costuma mostrar o suficiente por si só. Uma run nunca decide com base nela até que algo seja escrito nela no ticket tracker ou no git host.
_Evite_: observability, logs, monitoring, dashboard

## Projetando uma factory

Um projeto tem duas metades: os **serviços**, cada um um slot preenchido por um produto, e as **tasks** cujas runs movem o trabalho através deles.

Comece pelo problema do usuário, não pela factory: tickets sem triagem, PRs esperando review automatizado, uma checagem automatizada mais rigorosa para migrar, bugs que ninguém lê. Quando o usuário nomear um problema ou não souber o que construir, leia [EXAMPLE-TASKS.md](EXAMPLE-TASKS.md) para as tasks que resolvem problemas comuns.

### Comece devagar

Todo trigger é um acelerador. Aceleradores sem freios fazem um canhão de porcaria. Há três freios:

- **Checagens automatizadas**: portões determinísticos (tipos, lint, testes) que toda run precisa passar.
- **Review automatizado**: uma run separada que lê o diff a frio contra os padrões da codebase e o ticket, quando houver um.
- **Review humano**: um humano lê o PR antes de ele ser mesclado; o que ele encontra vira novas checagens automatizadas e review automatizado mais afiado.

Adicione um trigger automatizado por vez, limitado no começo (um bug report em dez, um relógio uma vez por dia), com review humano em todo PR. Abra a válvula conforme os freios ganham confiança, e limite cada loop de runs a algumas tentativas antes de passar a um humano.

### Preencha todos os slots

Cada serviço é um slot. Um produto pode preencher vários slots, e um servidor pode hospedar vários serviços. Três projetos, lado a lado:

| Serviço                | Tudo no GitHub                    | Tickets no Linear                | Tracker próprio            |
| ---------------------- | --------------------------------- | -------------------------------- | -------------------------- |
| Ticket tracker         | GitHub Issues                     | Linear                           | app própria                |
| Ticket source          | botão de feedback                 | botão de feedback, monitor       | botão de feedback, monitor |
| Git host               | GitHub                            | GitHub                           | GitHub                     |
| Orchestrator           | GitHub Actions                    | servidor + banco próprios        | app própria                |
| Runner                 | runner do Actions                  | Actions, E2B, Daytona ou uma VPS | app própria, ou sandboxes  |
| Observability platform | nenhuma: páginas do Actions bastam | uma plataforma de tracing de LLM | app própria                |

Quando o usuário estiver escolhendo um produto para um slot, leia o levantamento daquele slot para se orientar e pesquise as opções atuais por conta própria; cada levantamento agrupa as opções por tipo e lista as perguntas que decidem o slot:

- [TICKET-TRACKERS.md](TICKET-TRACKERS.md)
- [GIT-HOSTS.md](GIT-HOSTS.md)
- [RUNNERS.md](RUNNERS.md)
- [OBSERVABILITY-PLATFORMS.md](OBSERVABILITY-PLATFORMS.md)

Compre os serviços e construa as tasks: as tasks carregam o projeto do usuário, os serviços são genéricos. Prefira um ticket tracker pronto: é robusto, as pessoas já o conhecem e é fácil deixar usuários externos entrarem.

### Questionar cada task

Para cada task, responda:

1. O que a dispara?
2. O que ela faz e quais serviços ela lê e escreve?
3. O que ela dispara em seguida?
4. Onde um humano volta a entrar?
5. O que impede duas runs de fazerem o mesmo trabalho?

Para cada ticket source, responda: o que impede que ele registre o mesmo ticket duas vezes?

Um projeto está pronto quando todo slot nomeia um produto (ou, para a observability platform, um "nenhuma" deliberado) e toda task e ticket source tem resposta para todas as perguntas.
