# Rode trabalho enquanto você dorme

Este é o pagamento de tudo o que veio antes. Um agente em que você confia para verificar o próprio trabalho é um agente que você pode deixar sozinho com uma tarefa difícil. O que torna isso seguro não é esperança. É uma condição de término checável, um worktree isolado ou um agente na nuvem, e um log de decisão que você audita de manhã.

![Ela acena boa noite da porta enquanto robôs mantêm a fábrica rodando, um atualizando um quadro DECISION LOG sob uma placa BUILD LOOP ACTIVE.](./images/overnight.jpg)

## Ganhe a confiança antes do loop

Um loop em que você não confia só produz trabalho não checado mais rápido, e a bagunça se compõe a cada iteração. Antes de deixar um rodando, confira que ele ganhou isso:

- Você fez a tarefa uma vez à mão, ou viu um agente fazê-la, então sabe como é o bom.
- O agente tem as ferramentas e os sinais que você mesmo usaria: a skill de verificação, o profiler, os logs.
- Cada estágio prova o próprio trabalho e pode parar a linha quando o trabalho não atinge a barra.
- Você leu alguns transcripts e transformou as falhas repetidas em ferramentas, skills ou checagens.

Torne o loop autônomo só depois que os quatro valem. Até lá, rode-o enquanto observa.

## O contrato da noite

Uma boa entrega tem o objetivo, a condição de término, as permissões e uma saída de emergência. Não precisa ser longa:

```text
/poteto-mode im going to bed. migrate every caller to the new parser in a fresh worktree off <base>.
done means zero old callers, all parser fixtures pass, old api deleted.
keep a decision log. don't ask me before committing.
/loop until done. if you're truly stuck after a few hours, stop and write up why.
```

Veja o que cada linha compra:

- "im going to bed" é um override de sessão. O agente para de perguntar e continua.
- "done means..." transforma o objetivo em checagens que toda iteração pode rodar.
- "fresh worktree off `<base>`" impede a rodada de colidir com qualquer outra coisa que você tenha aberta.
- "don't ask me before committing" responde de antemão a permissão em que o agente senão bloquearia.
- `/loop` é o mecanismo embutido de despertar do Cursor, não uma skill do pstack. O [playbook Autonomous run](../../skills/poteto-mode/playbooks/autonomous-run.md) o usa para rechecar a condição de término em eventos ou num heartbeat.
- A saída de emergência deixa ele parar num beco sem saída genuíno e escrever por quê, o que ganha de oito horas de reinterpretação criativa do objetivo.

Como você vai revisar este trabalho depois de se afastar, `/poteto-mode` o encaminha por [`/figure-it-out`](../../skills/figure-it-out/SKILL.md), que desenha as fases da rodada antes de qualquer código e liga o log de decisão.

Para parar uma rodada de propósito, diga ao agente para pausar, ou que você está prestes a ficar offline ou reiniciar o Cursor. O [playbook Pause safely](../../skills/poteto-mode/playbooks/pause-safely.md) termina ou desfaz o passo atual, faz commit de um checkpoint de trabalho em andamento, e escreve uma nota de retomada. Um chat novo retoma o trabalho a partir dessa nota pelo playbook Session pickup. Dizer "keep going" nunca dispara uma pausa.

## O que o loop faz a noite toda

```mermaid
flowchart TD
    A[Cheque a condição de término] --> B[Faça a menor mudança justificada]
    B --> C[Verifique contra o artefato real]
    C --> D{Progresso?}
    D -->|Sim| E[Commit]
    D -->|Não| F[Descarte]
    E --> G[Registre uma linha de decisão]
    F --> G
    G --> A
```

Uma mudança, uma checagem, uma linha de log, toda iteração. Mudanças que não ajudaram são descartadas, não deixadas para seguir junto. Um platô significa pivotar, não parar, e a condição de término nunca relaxa em silêncio para declarar vitória.

## A auditoria da manhã

[`/show-me-your-work`](../../skills/show-me-your-work/SKILL.md) é o que torna a rodada revisável. Cada linha registra o horário, a phase, a decision, o why, um ponteiro de evidence e o result, num TSV em `decisions.tsv` (ou `.audit/<task-slug>.tsv` quando várias rodadas compartilham um diretório). Ele fica local por default. Faça commit dele quando o trabalho for ambicioso o bastante para um revisor precisar da trilha para confiar no resultado.

Quando voltar, peça a rodada em forma de review:

```text
/show-me-your-work catch me up on what you did last night
```

Antes de a skill devolver o resumo, ela dispara um revisor numa família de modelo diferente para ler a trilha e o transcript, e a resposta termina com uma seção Atenção listando o que merece o seu escrutínio. Leia essa seção primeiro, depois as linhas de log para as quais ela aponta. Você está auditando decisões, não relendo a noite inteira.

Para um status rápido em vez de uma auditoria, rode [`/ketchup`](../../skills/ketchup/SKILL.md) no chat que rodou o trabalho. Ele só lê, e conta em palavras simples o que mudou desde a sua última mensagem, com os screenshots e os diagramas pequenos que o trabalho produziu. Depois lista cada chamada esperando por você, como um merge, uma aprovação ou uma escolha entre opções, com a escolha dele, a evidência e o risco, para você decidir só a partir da resposta.

## Quando a noite tem uma fila, não uma tarefa

O contrato acima leva uma tarefa até uma condição de término. Algumas noites têm mais, uma fila de mudanças independentes ou um programa inteiro. Dois playbooks e uma skill escalam a mesma confiança.

[Autopilot-full](../../skills/poteto-mode/playbooks/autopilot-full.md) roda uma fila de PRs independentes até merged. Cada PR ganha um agente dono que o carrega do build até o merge, e nenhum dono faz merge no próprio veredito. Um swarm de verificadores novos checa a ponta pronta para código do dono. Um rebase posterior ou uma correção menor ganha um verificador novo, e só comportamento novo ou um diff novo grande chama o swarm completo de novo. Só um veredito limpo no patch que faz merge autoriza o merge:

```text
/poteto-mode full autopilot on this queue. each item is independent. i want them merged by morning.
```

[Autopilot-stack](../../skills/poteto-mode/playbooks/autopilot-stack.md) é o Autopilot-full sem o merge. Você acorda com PRs verificados, cada um com o veredito, e você revisa e pousa você mesmo. Um PR só empilha sobre um PR em que ele se apoia. Escolha-o em vez do Autopilot-full quando quiser os próprios olhos no trabalho antes de qualquer merge:

```text
/poteto-mode autopilot these five changes, but don't merge. i'll land them in the morning.
```

Um programa inteiro, como uma migração através de muitos pacotes, não tem playbook próprio. `/poteto-mode` encaminha trabalho grande ou transversal a [`/figure-it-out`](../../skills/figure-it-out/SKILL.md), que desenha uma rodada rigorosa para ele:

```text
/poteto-mode migrate every package to the new store. own it until each one is converted and merged. i'll check in twice a day.
```

<a id="run-many-projects-in-parallel"></a>

## Rode vários projetos em paralelo

Um [Project do Cursor](https://cursor.com/blog/projects) dá a um agente coordenador uma thread persistente. O coordenador não escreve código. Ele dirige subagentes, que rodam na nuvem por default, então o trabalho continua quando o laptop está fechado. Comece os prompts ao coordenador com `/poteto-mode`, e os subagentes que ele dispara seguem os playbooks. Cada agente que ele inicia lê [`worker.md`](../../skills/poteto-mode/worker.md) primeiro, então os workers seguram a barra do kickoff, decidem chamadas reversíveis em vez de perguntar a você, e abrem PRs prontos para review.

Alguns hábitos ajudam:

- Dê a cada corpo de trabalho o próprio Project, como uma feature, uma migração, um empurrão de perf ou uma limpeza de dívida técnica. Vários podem rodar lado a lado.
- Arraste chats relacionados para o Project, inclusive os terminados. Eles viram contexto para todo agente nele.
- Dê a cada PR um swarm de verificação antes do merge, e deixe Autopilot-stack ou Autopilot-full carregar a fila.
- Peça ao coordenador um plano sustentado por dados, e faça-o responder perguntas abertas com protótipos antes de perguntar a você.

Um prompt pode carregar um Project inteiro, da pesquisa até a execução:

```text
/poteto-mode refactor this repo so its architecture is more agent friendly. use /correct and /architect on past commits and review comments to find the mistakes agents make most here. use /recall for context from past chats. answer open questions with prototypes instead of asking me. come back with a plan backed by real data. once i approve it, run it with autopilot-stack or autopilot-full, and ask me which.
```

## Deixe os loops se iniciarem sozinhos

Todo loop acima ainda espera você iniciá-lo. Uma automation agendada ou disparada por evento tira esse passo. Manutenção de software se parte em estágios que combinam bem com isto: triar um relato, reproduzi-lo, corrigi-lo, verificar a correção. Duas regras mantêm uma linha dessas confiável:

- Todo estágio pode parar a linha. A triagem pode decidir que o relato é comportamento esperado, a repro pode falhar em reproduzi-lo, e quem corrige pode julgar a mudança arriscada demais. Cada um desses desfechos é útil, porque impede trabalho ruim de chegar ao estágio seguinte, onde custa mais desfazer.
- Todo estágio entrega evidência. A repro anexa screenshots e vídeo do estado quebrado, e a correção anexa prova de antes e depois. Um humano pode então checar que o agente corrigiu a coisa certa antes de ler uma linha de código.

O pstack entrega isto como um [pacote de automation](../../automations/benny/README.md) adormecido para relatos de issue no Slack. Uma automation tria cada relato. A outra reproduz bugs confirmados e pode preparar uma correção pequena em rascunho. Aponte um agente para o [`FOR_AGENTS.md`](../../automations/benny/FOR_AGENTS.md) dela e nomeie o repositório alvo para configurar.

**Armadilha:** uma duração não é uma condição de término. "work on this for 4 hours" não dá ao agente nada para checar, e você vai acordar com quatro horas de movimento em vez de um resultado. Dê a `/loop` um predicado que possa passar ou falhar.

Próximo: [Conduza com os nomes dos princípios](./08-principles.md).
