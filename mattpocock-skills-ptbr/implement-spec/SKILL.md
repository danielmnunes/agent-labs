---
name: implement-spec
description: "Implemente em código o resultado de /to-spec e /to-tickets."
disable-model-invocation: true
---

Você recebeu uma spec. Essa spec deve ter tickets associados, descrevendo como implementar a spec.

O issue tracker deve ter sido informado a você. Se não foi, diga ao usuário para executar `/setup-matt-pocock-skills`.

O objetivo é a spec inteira implementada em uma única **integration branch**, com cada ticket resolvido do jeito que o issue tracker encerra o trabalho.

Os tickets não são uma lista de passos. Eles são um **grafo de tarefas** com relações de bloqueio entre eles. Isso significa que sempre há uma **fronteira** de tickets prontos para serem pegos.

Delegue todo o trabalho prático, incluindo debugging, a subagentes, cada um iniciado com uma janela de contexto nova.

A comunicação de e para subagentes deve ser escassa. Comunique-se principalmente por meio de **context pointers**: para a spec, os tickets, notas de pesquisa e commits anteriores. Não duplique informações já disponíveis por meio de ponteiros.

**Subagentes implementadores** devem ser executados em segundo plano sempre que possível, para máxima concorrência.

## Passos

1. Leia a spec e os tickets para entender o grafo de tarefas.

2. (opcional) Use um **subagente de exploração** para conduzir qualquer exploração exigida pelos tickets - arquivos relevantes da codebase ou documentação externa. Garanta que o subagente de exploração possa salvar arquivos - ele deve salvar suas notas em markdown em um diretório fora do repositório, acessível a todos os subagentes futuros. Isso permite que os **subagentes implementadores** foquem na implementação em vez de na exploração.

3. Crie a integration branch. Se o issue tracker encerra o trabalho por meio de PRs, ou se o usuário pedir um, abra um draft PR depois do primeiro merge no passo 5 (uma branch sem commits à frente da main não consegue abrir um), marcado como encerrando a spec e os tickets.

4. Use um **subagente implementador** novo para cada ticket, cada um em seu próprio worktree, em sua própria branch. Cada subagente implementador:
   - confirma que seu worktree está baseado na integration branch antes de começar, e faz reset para ela se não estiver;
   - chama a Skill tool com `tdd` para construir o ticket;
   - faz merge da ponta da integration branch em sua própria branch antes de reportar que terminou

5. Quando um **subagente implementador** conclui, faça merge do seu trabalho na integration branch com um **subagente merger**.

6. Se isso mudar a **fronteira** de tickets disponíveis, inicie mais **subagentes implementadores** para trabalhar nos novos tickets. Isso permite máxima concorrência.

7. Quando todos os tickets estiverem concluídos, chame a Skill tool com `code-review` na integration branch. Corrija todos os problemas levantados pelo code review em um único **subagente implementador** novo.

8. Se existir um draft PR, reescreva seu corpo (mantendo as referências de encerramento), comente nele os relatórios do code review e marque-o como pronto para review. Caso contrário, resolva cada ticket do jeito que o issue tracker encerra o trabalho, e reporte a integration branch.

9. Limpe todos os worktrees dos **subagentes implementadores**.
