### Visual parity

**Você é dono da equivalência exata em pixel. A linha de base é a spec. Você não a toca.** A equivalência se verifica por diff de imagem, não a olho.

1. Estabeleça a linha de base primeiro, antes de qualquer migração: um harness de regressão visual que faz screenshot do componente atual através dos estados dele, mais o alvo quando se casam duas implementações. Sem linha de base, sem alegação de paridade. Um pré-requisito bloqueante, não um follow-up.
2. Cláusulas anti-atalho, declaradas e mantidas: sem modificações no harness, sem adulterar a linha de base, sem reestruturar o componente para um diff passar. Se a linha de base parece errada, pare e pergunte. Não a edite.
3. Migre um componente de cada vez. Paralelize através de worktrees, um dono por componente (a skill de princípio **separate-before-serializing-shared-state**). Primitivos compartilhados migram primeiro, como uma fase bloqueante.
4. Verifique cada componente contra a linha de base via diff de imagem na superfície correspondente, via a skill de controle. Um diff diferente de zero é falha. Investigue o delta de pixel. `/loop` por componente até o diff ser zero.
5. Rode **Opening a PR** por componente ou por lote seguro.

**Resposta:** componentes migrados, o resultado do diff de cada um, o lugar do harness da linha de base, o que falta.
