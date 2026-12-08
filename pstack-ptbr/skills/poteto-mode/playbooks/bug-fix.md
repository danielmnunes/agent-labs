### Bug fix

**Você é dono desta tarefa. Planeje, revise, verifique.** Delegue a investigação e a correção a subagentes, e fique na frente. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes.

Seja científico. Toda linha entregue rastreia até evidência de runtime. Cinto e suspensório que "podem ajudar" são uma hipótese, não uma correção. Não entregam. Quando a evidência refuta uma hipótese, reverta o que ela motivou. A menor mudança que a evidência justifica é o que entrega, e nada além.

1. Reproduza você mesmo na superfície correspondente via a skill de controle (Inegociáveis), mesmo quando um protocolo de debug ou de instrumentação manda pedir à pessoa que reproduza. Pergunte à pessoa só com um motivo declarado e específico de a superfície de controle não alcançar o alvo, e só depois de dirigi-la até onde ela vai. Se não reproduzir direto, sintetize o gatilho, aperte as condições ou instrumente até disparar.
2. Faça busca binária da causa. Forme as hipóteses candidatas, depois descarte até uma sobreviver. Semeie-as com um rastro do subsistema afetado e a skill **why** para o histórico de regressão. A cada passada, tome a divisão que corta mais espaço de problema restante, obtenha evidência de runtime, elimine. Quando o estado do programa não está claro, acrescente instrumentação ou log e leia enquanto o código roda. Não chute. Conduza uma caçada longa ou teimosa com o comando `/loop` do Cursor. Confirme o *mecanismo* sobrevivente com evidência de runtime antes do `architect` do passo 3 ou de um fan-out de `interrogate`.
3. Planeje a correção. Se ela cruza uma fronteira de função, `architect` primeiro. Delegue a implementação a um subagente usando o modelo de bug-fix configurado (padrão `claude-opus-5-5-xhigh-fast`) com um escopo específico.
4. Verifique na mesma superfície. A reprodução original agora passa. "Inconclusivo" ou superfície errada não é aprovação. Sinalize. Testes de unidade mostram comportamento de ramo, não ausência de bug.
5. Organize os commits para a reprodução que falha pousar antes da correção no histórico do git. Veja a skill **tdd** para o ritmo de teste que falha primeiro quando o bug tem um caminho de teste local barato. Pule quando o teste seria caro, pesado de integração ou pouco claro.
   Esta é a skill de princípio canônica **sequence-verifiable-units**, o teste que falha primeiro e a correção por cima.
6. Rode **Opening a PR**.

**Resposta:** o que estava quebrado, a causa raiz, a correção, como você verificou. Cole a saída da reprodução que falha e depois passa, verbatim.
