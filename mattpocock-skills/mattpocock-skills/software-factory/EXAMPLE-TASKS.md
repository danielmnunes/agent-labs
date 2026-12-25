# Tasks de exemplo

Tasks agrupadas pelo problema que resolvem. Cada uma nomeia o trigger que inicia suas runs, o que uma run faz e o que ela dispara em seguida. A maioria das factories começa como uma destas e cresce encadeando a próxima.

## Tickets sem triagem se acumulam

**Explore task**
- Trigger: um ticket é criado ou um humano o rotula.
- Faz: verifica as afirmações do ticket contra a codebase, reproduzindo-as quando possível, classifica-o em uma categoria (decisão fácil, precisa de humano, não é bug) e deixa seus achados no ticket para quem for implementar. Nunca faz push.
- Dispara: uma run de implementação para decisões fáceis. Qualquer outra coisa termina com o ticket rotulado como aguardando humano.

## Tickets prontos esperam alguém para construí-los

**Implementer task**
- Trigger: um ticket é rotulado como pronto, por um humano ou por uma run de explore.
- Faz: constrói o ticket até que as checagens automatizadas passem e abre um PR em rascunho.
- Dispara: uma run de review automatizado.

## PRs esperando review

**Automated review task**
- Trigger: um PR abre sem review automatizado ainda, ou um humano o rotula.
- Faz: revisa o diff contra os padrões da codebase e o ticket de origem.
- Dispara: uma run de rework em caso de falha. Em caso de sucesso, termina, e o PR espera o review humano antes de um humano mesclá-lo.

## Reviews automatizados falhados ficam sem correção

**Rework task**
- Trigger: uma run de review automatizado reprova um PR.
- Faz: corrige apenas o que o review automatizado apontou e faz push.
- Dispara: uma run de review automatizado. Após um número definido de falhas, termina com o PR rotulado como aguardando humano.

## Specs grandes demais para uma run

**Decompose task**
- Trigger: um ticket de spec é rotulado.
- Faz: divide a spec em tickets, cada um registrando de quais tickets depende.
- Dispara: uma run de implementação.

A run de implementação aqui escolhe o próximo ticket cujas dependências estão todas fechadas e se dispara novamente até não restar nenhum ticket.

## Migrando para uma checagem automatizada mais rigorosa

Uma nova regra de lint (ou uma configuração de tipos mais rigorosa) é ativada, mas só alguns arquivos a satisfazem. A regra é aplicada aos arquivos que passam, e os que falham ficam numa lista de exceções.

**Ratchet task**
- Trigger: um relógio diário.
- Faz: retira um arquivo da lista de exceções, corrige-o até passar na checagem mais rigorosa e abre um PR.
- Dispara: uma run de review automatizado. Quando a lista de exceções esvazia, a run de ratchet não tem mais o que retirar e a migração está concluída.

Um PR pequeno por dia mantém o review humano barato, e a checagem só fica mais rigorosa.

## Usuários relatam bugs que ninguém lê

Um botão de feedback no app é um ticket source: ele registra cada relato como ticket com o rótulo de explore já aplicado. A run de explore faz o restante.

## Problemas de produção são descobertos tarde

Um monitor (consultas lentas, taxas de erro) é um ticket source. Ele registra um ticket por problema e, quando vê o mesmo problema de novo, comenta no ticket aberto em vez de criar outro. Depois que a correção é mesclada, ele reabre o ticket se o problema persistir.

## As próprias runs da factory falham

**Fix task**
- Trigger: o orchestrator reporta uma run falha.
- Faz: registra o log da falha como ticket e tenta uma correção como PR quando a falha é corrigível.
- Dispara: uma run de review automatizado. Uma falha no próprio trabalho de uma run de fix não dispara nada, então correções nunca se encadeiam. Como a correção muda a própria factory, ela sempre recebe review humano.

## A codebase se desvia

**Architecture task**
- Trigger: um relógio noturno.
- Faz: examina mudanças recentes em busca de candidatos a refactor e os registra como um único ticket.
- Dispara: nada. Um humano escolhe um candidato e o rotula, o que inicia a cadeia usual.

## Os mesmos erros voltam sempre

**Retro task**
- Trigger: um PR é mesclado, limitado a um PR mesclado em dez.
- Faz: lê o PR, seu ticket, seus reviews automatizados e seus logs de run, e propõe mudanças nas próprias instruções da factory como um PR.
- Dispara: uma run de review automatizado.
