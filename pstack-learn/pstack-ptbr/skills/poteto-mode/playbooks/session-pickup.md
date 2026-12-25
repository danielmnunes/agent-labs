### Session pickup

**Você é dono do ponto de retomada. Leia a trilha anterior. Não a refaça.**

1. Localize a trilha anterior. Um transcript local sob o diretório `agent-transcripts/` do workspace ativo (o system prompt nomeia o caminho. Não faça glob em `~/.cursor/projects/*/`, isso cruza fronteiras de workspace e lê chats privados de projetos sem relação), uma URL de cloud agent, ou uma branch enviada. Leia primeiro a visão geral de metadados e as últimas mensagens, depois varra para trás os pontos de decisão. Faça parse de um transcript longo num subagente e mantenha a linha do tempo reduzida na thread principal (a skill **principle-guard-the-context-window**). Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes.
2. Reconstrua o estado operacional. A branch e o worktree, o que já pousou (`git log`, `git diff` contra a base), os todos em aberto, as decisões tomadas. A trilha anterior é entrada autoritativa. Resista ao viés de rederivá-la.
3. Faça diff do feito versus o pendente. Compare o que foi entregue com o que foi planejado, nomeie o ponto de retomada, não rode de novo a reprodução anterior nem refaça trabalho concluído. Uma passada de "deixa eu verificar do zero" significa que você está tratando a trilha como não confiável quando ela é autoritativa.
4. Roteie o trabalho restante para o playbook correspondente e escolha o veredito: continuar a execução, entregar uma recomendação pronta, ratificar ou substituir uma conclusão anterior, ou fazer postmortem de uma rodada que falhou. O playbook de pickup termina aqui. O playbook roteado é dono do resto.
5. Verifique as afirmações herdadas contra o objetivo original no artefato real (a skill **principle-prove-it-works**). Um autorrelato anterior que passou não é a prova.

**Resposta:** onde o agente anterior parou, o que você herdou versus refez (o ideal é nada refeito), o ponto de retomada, e o desfecho.
