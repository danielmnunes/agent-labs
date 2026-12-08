# Conduza com os nomes dos princípios

O pstack entrega 24 princípios como skills individuais. `/poteto-mode` lê o índice deles no começo de toda tarefa de vários passos, aplica os que a tarefa dispara, e nomeia cada princípio aplicado na resposta junto com a decisão que ele mudou.

Você não invoca princípios. Você usa os nomes deles para conduzir. Cada nome aponta para uma regra completa que o agente já leu, então uma frase redireciona o trabalho com mais precisão do que um parágrafo de instruções.

## Condução na prática

Digamos que o agente está prestes a aparafusar um adaptador novo em três que já existem:

```text
use subtract before you add. delete the obsolete adapters first, then design what's left.
```

Digamos que ele alega sucesso porque o build passou:

```text
apply prove it works. run the real import flow and show me the written records.
```

Digamos que duas tentativas paralelas estão prestes a escrever na mesma branch:

```text
separate before serializing shared state. give each attempt its own worktree, no locks.
```

Cada frase acerta porque a regra por trás dela é específica. O agente ainda tem que dizer, na resposta, qual decisão a regra mudou. Uma citação de princípio sem decisão por trás significa que o agente nomeou a regra sem aplicá-la.

## Os 24, em breve

Os princípios de núcleo decidem quanto construir e quando repensar o desenho:

- [Laziness Protocol](../../skills/principle-laziness-protocol/SKILL.md) prefere apagar e a menor mudança que resolve o problema.
- [Foundational Thinking](../../skills/principle-foundational-thinking/SKILL.md) escolhe as estruturas de dados centrais antes de escrever lógica.
- [Redesign from First Principles](../../skills/principle-redesign-from-first-principles/SKILL.md) integra um requisito novo como se ele estivesse ali desde o primeiro dia.
- [Attack the Premise](../../skills/principle-attack-the-premise/SKILL.md) escreve a premissa que duas ou mais correções falhas compartilharam e a testa direto antes da próxima correção.
- [Subtract Before You Add](../../skills/principle-subtract-before-you-add/SKILL.md) remove peso morto antes de construir em cima dele.
- [Minimize Reader Load](../../skills/principle-minimize-reader-load/SKILL.md) colapsa camadas e estado escondido que quem lê precisa segurar na cabeça.
- [Outcome-Oriented Execution](../../skills/principle-outcome-oriented-execution/SKILL.md) converge reescritas no desenho alvo em vez de preservar estados de compatibilidade descartáveis.
- [Experience First](../../skills/principle-experience-first/SKILL.md) escolhe o resultado do usuário acima da conveniência de implementação.
- [Exhaust the Design Space](../../skills/principle-exhaust-the-design-space/SKILL.md) constrói dois ou três protótipos concorrentes quando não há precedente.
- [Build the Lever](../../skills/principle-build-the-lever/SKILL.md) constrói o script que faz ou prova o trabalho, para um revisor poder rodá-lo de novo. Quando um agente continua fazendo a mesma coisa à mão, faça-o escrever a ferramenta ou a skill que ele gostaria de ter. Se um script pode fazer um passo do mesmo jeito toda vez, use o script, e guarde agentes para as chamadas de julgamento.

Os princípios de arquitetura decidem onde vivem estado, validação e compatibilidade:

- [Model the Domain](../../skills/principle-model-the-domain/SKILL.md) codifica regras repetidas numa estrutura só, não em condicionais espalhados.
- [Boundary Discipline](../../skills/principle-boundary-discipline/SKILL.md) valida na fronteira e confia nos tipos internos.
- [Type System Discipline](../../skills/principle-type-system-discipline/SKILL.md) torna estados ilegais irrepresentáveis.
- [Make Operations Idempotent](../../skills/principle-make-operations-idempotent/SKILL.md) converge retries no mesmo estado final.
- [Migrate Callers Then Delete Legacy APIs](../../skills/principle-migrate-callers-then-delete-legacy-apis/SKILL.md) migra e apaga numa onda só.
- [Separate Before Serializing Shared State](../../skills/principle-separate-before-serializing-shared-state/SKILL.md) remove o compartilhamento antes de acrescentar coordenação.

Os princípios de verificação definem o que conta como prova:

- [Prove It Works](../../skills/principle-prove-it-works/SKILL.md) verifica o artefato real, não um substituto.
- [Fix Root Causes](../../skills/principle-fix-root-causes/SKILL.md) reproduz e rastreia até a causa antes de mudar código.
- [Sequence Work into Verifiable Units](../../skills/principle-sequence-verifiable-units/SKILL.md) termina cada unidade pequena numa checagem antes de começar a próxima.
- [Test Behavior, Not Implementation](../../skills/principle-test-behavior-not-implementation/SKILL.md) afirma o que os usuários do código podem observar, para um teste falhar quando esse comportamento quebra e sobreviver a uma mudança nos internos.
- [Explain the Number](../../skills/principle-explain-the-number/SKILL.md) nomeia o que limita um número medido e descarta que ele mediu outra coisa, antes de alguém confiar nele ou reportá-lo. [`/benchmark-checklist`](../../skills/benchmark-checklist/SKILL.md) transforma isso em sete perguntas que você responde a partir de rodadas reais.

Os princípios de delegação mantêm o trabalho paralelo são:

- [Guard the Context Window](../../skills/principle-guard-the-context-window/SKILL.md) encaminha leitura em volume a subagentes e mantém os achados no chat principal.
- [Never Block on the Human](../../skills/principle-never-block-on-the-human/SKILL.md) segue no trabalho reversível e apresenta o resultado.

E um princípio meta:

- [Encode Lessons in Structure](../../skills/principle-encode-lessons-in-structure/SKILL.md) transforma um conselho que você repetiu duas vezes em lint, checagem ou script. [`/correct`](../../skills/correct/SKILL.md) aplica isso a um repositório inteiro, como mostrado em [Deixe do seu jeito](./09-make-it-yours.md#fix-the-environment-with-correct).

Não decore a lista. Passe o olho agora, e volte quando pegar o agente fazendo algo que um nome daqui teria impedido. É assim que o vocabulário gruda.

Próximo: [Deixe do seu jeito](./09-make-it-yours.md).
