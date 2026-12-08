# Desenhe antes de escrever código

Uma tentativa só num desenho difícil trava a primeira forma em que o modelo pensou. `/architect` assenta tipos e fronteiras antes da implementação. `/arena` roda várias tentativas no mesmo brief e funde as melhores partes. `/interrogate` faz outros modelos tentarem quebrar o resultado. Quando o trabalho é cobertura, e não síntese de desenho, `/swarm` espalha fatias ou corridas e agrega os resultados.

Os dois erros de desenho mais comuns são aceitar o primeiro desenho do agente e polir um plano que nenhum código testou. Esta página corrige os dois. Você planeja através de código. Protótipos respondem as perguntas abertas, um README ou um tutorial fixa o alvo, e o plano escrito vem por último.

![Três robôs rascunham modelos concorrentes de ponte nas próprias mesas, sob painéis /architect, /arena e /interrogate, enquanto um robô juiz com prancheta inspeciona com ceticismo.](./images/design.jpg)

## Assente a forma com `/architect`

```text
/architect design the import pipeline before writing any code. i care most about how callers use it.
```

[`/architect`](../../skills/architect/SKILL.md) primeiro rastreia cada sistema que a mudança toca. Depois esboça duas formas diferentes, cada uma com tipos, assinaturas e fronteiras de módulo, e escolhe aquela em que cada pedaço de estado tem um dono, cada tarefa tem um jeito de ser feita, e quem chama precisa saber o mínimo. Para um desenho grande ou contestado, ele roda `/arena` em vez de esboçar sozinho. Se você quer ver o desenho antes de qualquer código, diga isso no prompt.

O desenho não é sagrado depois que o código começa. Se o mesmo paliativo volta, `/architect` redesenha em vez de remendar em volta.

## Espalhe tentativas com `/arena`

```text
/arena take my prompt to the arena verbatim. i want to compare their proposals with yours.
```

[`/arena`](../../skills/arena/SKILL.md) é a ferramenta geral por baixo. N subagentes tentam o mesmo brief de desenho ou de código em paralelo, cada um escrevendo no próprio worktree ou diretório. Um juiz só de leitura, de um fornecedor de modelo diferente, pontua cada candidato contra uma rubrica. Quando nenhum modelo de outro fornecedor consegue rodar, o coordenador pula o juiz e escolhe a base ele mesmo. O coordenador lê cada candidato de ponta a ponta, escolhe uma base, enxerta as melhores ideias dos perdedores, e verifica o resultado.

```mermaid
flowchart LR
    A[Uma tarefa] --> B[Painel configurado]
    B --> C[Candidato 1]
    B --> D[Candidato 2]
    B --> E[Candidato N]
    C --> F[Juiz cruzado]
    D --> F
    E --> F
    F --> G[Escolha uma base]
    G --> H[Enxerte as melhores partes]
    H --> I[Verifique]
```

O painel vem da sua configuração de [`/setup-pstack`](../../skills/setup-pstack/SKILL.md), e você pode ajustá-lo por tarefa. Peça mais candidatos quando a decisão importa, menos quando não importa:

```text
/arena this, 5 candidates. the cache key format is expensive to change later.
```

## Cubra fatias e corridas com `/swarm`

```text
/swarm check every package under packages/ against its check.sh. one worker per package. one report.
```

[`/swarm`](../../skills/swarm/SKILL.md) espalha N workers por fatias independentes, matrizes de cobertura, pistas de gauntlet, partições de exploração, ou braços de corrida declarados. Cada worker ganha o próprio escopo e a própria checagem, depois reporta `PASS`, `ISSUES` ou `BLOCKED`. O pai espera os workers e devolve um relatório compacto com quaisquer lacunas ou desistências.

Recorra a ele quando o paralelismo compra cobertura ou deixa checagens independentes correrem. `/arena` dá a todo worker o mesmo brief de desenho ou de código, depois escolhe uma base e enxerta as melhores partes. `/swarm` cobre fatias ou roda uma corrida com uma regra de seleção declarada na frente. Ele não usa a cerimônia de seleção de base e de enxerto.

## Quebre com `/interrogate`

```text
/interrogate the whole branch, but skeptically. no nitpicks unless it's an actual bug or regression.
```

[`/interrogate`](../../skills/interrogate/SKILL.md) entrega a mudança e a intenção dela a adversários nos modelos configurados, e cada um tenta quebrá-la com uma rodada contra o código real. Adversários acham falhas diferentes. Um achado sobrevive só quando reexecutar o comando dele mostra uma falha que quebra a intenção. O relatório lista cada achado verificado com os adversários que o acharam, depois o que cada adversário descartou e por quê, e não aplica nada.

Leia a lista Dropped também. Você pode substituir o veredito.

## Prototipe em vez de debater

Nunca aceite o primeiro desenho. Peça alguns, e escolha a partir de evidência que você consegue ver:

```text
/poteto-mode prototype a few options for the new dropdown menu. take screenshots or videos for me to compare.
```

O [playbook Prototype](../../skills/poteto-mode/playbooks/prototype.md) constrói esboços descartáveis num diretório de rascunho, põe as variantes atrás de um seletor só, dirige cada uma, e captura screenshots ou tempos. Também serve para comportamento e algoritmos, não só UI. Protótipos são planejamento com código. Eles deixam o agente responder as próprias perguntas abertas rodando alguma coisa em vez de perguntar a você, e deixam espaço para uma opção em que você não teria pensado.

A mesma ideia escala até um desenho real. Pareie `/architect` com protótipos e mantenha um portão de review:

```text
/poteto-mode we need rate limiting for external webhooks. /architect it first, and answer open questions with prototypes. let me review before proceeding.
```

Não gaste adversários num plano abstrato. `/interrogate` descarta todo achado que uma rodada não prova, então um plano sem código por trás lhes dá pouco para quebrar. Deixe os protótipos assentarem as perguntas, depois revise o que foi construído.

## Escreva o README primeiro para código compartilhado

Para um pacote ou uma API que outro código vai usar, comece pelo doc que um usuário leria:

```text
/poteto-mode write a tutorial for how i would use the new config package first. then /teach me why it beats the current one.
```

Escrever o tutorial primeiro força a visão de quem chama. Você descreve a API para um usuário hipotético e trabalha de volta até a implementação. O doc também vira um alvo concreto contra o qual o agente checa o próprio trabalho. Nomeie [`/technical-writing`](../../skills/technical-writing/SKILL.md) quando o doc em si importa, para um tutorial continuar um tutorial em vez de derivar para referência e explicação ao mesmo tempo.

## Planeje depois que o desenho assenta

O pstack não tem skill de planejamento, de propósito. Quando você quiser um plano escrito, peça-o depois que o desenho estiver assentado:

```text
/poteto-mode turn this design into a plan. small verifiable PRs, each with its own verification steps.
```

O [playbook Multi-phase plan](../../skills/poteto-mode/playbooks/multi-phase-plan.md) assenta quaisquer perguntas abertas que restem por protótipo, depois escreve uma seção por PR, cada uma terminando numa prova de que a mudança funciona. Uma suíte de testes verde sozinha não conta como essa prova. O plano é o entregável. O playbook não o implementa, e a execução só começa quando você diz para ir.

Para uma migração, declare a barra no prompt:

```text
/poteto-mode plan the migration of our ui library to the new styling system. small verifiable PRs, each with visual regression checks. the result must match the original exactly, bugs included.
```

"bugs included" impede a migração de corrigir coisas em silêncio no caminho, o que tornaria a saída antiga e a nova impossíveis de comparar. Para um projeto que atravessa muitos dias, você pode commitar o plano no repositório por um tempo para outros agentes verem o trabalho em andamento. Apague-o quando o trabalho pousar.

## Quanto desenho uma tarefa merece?

Você pode estar se perguntando se toda mudança precisa disto. Não. A maioria das mudanças não precisa de nada disto. Uma escada aproximada:

- Uma mudança pequena e terminada da qual você não tem certeza precisa só de `/interrogate`.
- Uma mudança que cruza fronteiras de função ou move dono ganha `/architect`, que traz `/arena` junto quando o desenho é grande ou contestado.
- Uma decisão avulsa em que tentativas independentes ajudariam, como nomes, formatos ou um algoritmo, é `/arena` direto.
- Uma matriz de cobertura, um conjunto de checagens paralelas, ou uma corrida com braços declarados é `/swarm`.
- Uma pergunta aberta que você poderia responder rodando alguma coisa, como um layout, um tempo ou uma abordagem, ganha um protótipo, não um debate.
- Um desenho contestado que é caro de reverter ganha `/architect`, depois `/interrogate` antes de entregar.
- Trabalho que atravessa vários PRs ganha um plano, escrito depois que o desenho assenta.

`/poteto-mode` já aplica esta escada. Trabalho que cruza fronteira dispara `/architect` sozinho, então você recorre a estes direto sobretudo quando quer mais ou menos escrutínio do que o default.

Próximo: [Construa e limpe a mudança](./05-build-and-clean.md).
