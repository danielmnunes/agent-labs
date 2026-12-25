### Autonomous run

**Você é dono da condição de saída. Defina pronto, depois dirija até lá sem parar.**

1. Declare a condição de saída como um predicado checável antes da primeira iteração (testes verdes, reprodução corrigida, todos os N PRs mesclados, pixel-diff zero).
2. Escolha o mecanismo de despertar usando o comando `/loop` do Cursor (um embutido, não uma skill do pstack). Um evento a vigiar (CI, um merge, uma ref avançando) ganha um subagente vigia que acorda você no evento, com um heartbeat longo baseado em tempo como fallback. Sem evento, um heartbeat de intervalo fixo dimensionado para quando o resultado vale uma nova checagem. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes.
3. Cada iteração faz a menor mudança que a evidência justifica, verifica contra o predicado, faz commit se avançou, descarta mudanças que não ajudaram. Cinto e suspensório que "podem ajudar" são revertidos, não deixados para acompanhar.
   Sequencie o trabalho via a skill de princípio **sequence-verifiable-units**, verificando cada unidade antes da seguinte em vez de juntar as checagens no fim.
4. Descobertas no meio da rodada que apoiam o objetivo são suas. Trate skills quebradas, bugs relacionados, verificadores instáveis, ruído de review, falhas de tooling, follow-ups órfãos e deriva corrigível você mesmo via poteto-mode. Ponha correções fora da faixa no próprio PR. Não estacione trabalho reversível para a pessoa nem use `AskQuestion`. Traga à tona só ações irreversíveis, chamadas genuínas de produto ou de preferência que nenhum experimento resolve, ou um beco sem saída real. Mantenha o predicado como o impulso principal, e volte a ele depois de cada correção lateral.
5. Faça checkpoint a cada iteração via a skill **show-me-your-work**, uma linha do que mudou e se o predicado se moveu.
6. Pare quando o predicado estiver atendido. Um platô não é uma parada, então continue e mude de abordagem para passar dele. Traga à tona um beco sem saída genuíno em vez de girar no lugar, e nunca afrouxe o predicado para declarar vitória.

**Resposta:** a condição de saída, iterações rodadas, o que pousou, o que foi descartado, o estado final do predicado.
