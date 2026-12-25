---
name: recall
description: "Reconstrua o contexto recente de trabalho a partir do seu próprio histórico de chat, do estado ao vivo e do registro compartilhado (relatos de usuários, correções anteriores, incidentes), e devolva um brief apertado do estado atual. Use para \"recall my work on X\", \"recupere meu trabalho em X\", \"catch me up\", \"me ponha em dia\", \"what have I been working on\", \"no que eu estava trabalhando\", \"where did I leave off\", \"onde eu parei\", antes de começar ou retomar trabalho."
disable-model-invocation: true
---

# Recuperar

**Antes de começar ou retomar trabalho, você reconstrói o contexto recente de trabalho da pessoa e devolve uma cápsula apertada de onde as coisas estão agora e o que fazer em seguida.**

Mantenha apertado e no assunto. Leia só o que as threads no escopo precisam, depois pare.

O seu contexto vive em dois registros. O seu próprio histórico de chat guarda o que você fez e decidiu. O registro compartilhado guarda tudo o que aconteceu em volta do mesmo código sob outros nomes: os sintomas que as pessoas continuam reportando, as correções que entregaram e foram revertidas, os erros que ainda disparam em prod. Esse segundo registro vive no controle de fonte, no rastreador de issues, nos canais de chat e de issue, em docs longos e no rastreamento de erro. Uma funcionalidade com uma cauda longa de bugs guarda a maior parte da história ali, então não a reconstrua só a partir dos seus transcripts.

Transcripts ficam em `~/.cursor/projects/<slug>/agent-transcripts/<uuid>/<uuid>.jsonl`, onde `<slug>` é o caminho do workspace sem a barra inicial e com cada "/" virado em "-" (então `/Users/you/proj` vira `Users-you-proj`). Cada linha é uma mensagem de chat.

1. Classifique, depois roteie. Um chat anterior específico para retomar é o playbook `session-pickup`, não isto. Transformar hábitos numa skill durável é `automate-me`. Um resumo legível por pessoa do seu trabalho é uma tarefa diferente. Recall carrega contexto de trabalho através de chats recentes antes de você agir. Se a pessoa já deu uma cápsula de estado completa (caminhos, branch, a mudança), use-a e pule a mineração.
2. Trave o escopo antes de buscar. Pine a janela ("recente" é um intervalo real, padrão os últimos 7 dias), o tópico se nomeado, e o workspace (padrão o ativo. Nunca leia transcripts de outro projeto sem que peçam). Devolva o escopo. Nunca transforme "tudo" em "os N recentes" em silêncio.
3. Espalhe pelo seu histórico de chat. Dispare subagentes paralelos num modelo rápido e barato, cada um com uma fatia do corpus. Diga a todo subagente para ordenar candidatos pelo tempo real de modificação (`ls -t`) e nunca pelo nome do UUID, fazer grep do tópico primeiro e depois ler só os chats que casam e só as regiões relevantes, e pular o chat atual mais o ruído óbvio (chats de subagente, eval e teste). Cada um devolve o mesmo schema, um bloco por chat: tópico, o objetivo da pessoa, decisões, threads abertas, dificuldades e correções, e artefatos (PRs, tickets, branches), cada um citando o UUID do chat. Para um ou dois chats, pule o fan-out e busque direto. Os transcripts crus ficam nos subagentes. A thread principal recebe só os achados. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**.
4. Varra o registro compartilhado sempre que o tópico nomeia uma funcionalidade, arquivo, subsistema, área ou bug. Isto é o padrão, não uma chamada de julgamento, e "meu trabalho em X" não isenta. Dispare um subagente investigador por fonte, em modo agente porque readonly tira o acesso MCP, e pergunte a cada um "qual é o estado atual, o que foi tentado e não se sustentou, e o que as pessoas ainda reportam". Rode-os em paralelo com a mineração do histórico de chat. Resultados nulos são achados. Pule um MCP indisponível e diga isso. Dobre o que volta no brief. Pule este passo só para recall puro de atividade sem alvo nomeado ("o que eu fiz esta semana"), onde o seu próprio histórico e o estado ao vivo são a resposta inteira.
5. Verifique contra o estado ao vivo. Tome os PRs, branches e tickets que a mineração e a varredura trouxeram e cheque com `git` e `gh`. Quando a resposta depende do que um agente de fato fez (as ferramentas que rodou, os arquivos que leu, os erros que encontrou), leia o transcript completo, não só uma cópia local aparada.
6. Escreva o brief no contrato abaixo. Agrupe por thread. Fique no tópico nomeado.

## Contrato de saída

Comece pela cápsula, depois o status das threads, depois os problemas, depois o próximo movimento. Detalhe mais fundo vai abaixo ou é cortado.

- **Cápsula.** No máximo 5 bullets. O que este trabalho é e onde está no todo.
- **Threads.** Uma linha cada, prefixada com exatamente uma tag de status: `[merged #N]`, `[open PR #N]`, `[in flight <branch>]`, `[verified, uncommitted]`, `[reverted #N]` ou `[planned, not started]`. Uma thread sem tag ainda não está pronta, então marque.
- **Problemas.** No máximo 5, os recorrentes. Inclua os sintomas que as pessoas continuam reportando e qualquer correção que entregou e foi revertida, para a próxima tentativa começar onde a última falhou.
- **Próximo movimento.** A única próxima ação mais útil, concreta.

Uma funcionalidade ou ticket adjacente fica de fora a menos que bloqueie este. Quando a cápsula e as linhas de thread passam de uma tela, corte detalhe antes de cortar threads. Escreva o brief através da skill **unslop**, cite achados de chat pelo UUID e achados do registro compartilhado pela fonte (PR #, id de ticket, permalink de chat, issue do rastreador de erro), e sanitize contexto privado antes de qualquer saída pública.

**Resposta:** o brief, no contrato acima.
