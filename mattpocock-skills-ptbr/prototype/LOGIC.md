# Protótipo de Lógica

Um único arquivo HTML autocontido (uma **demonstração compartilhável**) que permite a qualquer pessoa conduzir um modelo de estado clicando em botões. Use isto quando a pergunta for sobre **lógica de negócio, transições de estado ou formato de dados**: o tipo de coisa que parece razoável no papel, mas só parece errado quando você o leva por casos reais.

Como é um único arquivo sem nada para instalar, você pode entregá-lo a um não desenvolvedor (um designer, um PM, um especialista de domínio) e deixar que ele sinta o modelo por conta própria. Então ele fala a linguagem deles, não a do código.

## Quando esta é a forma certa

- "Não tenho certeza se esta máquina de estado trata o caso de borda em que X então Y."
- "Este modelo de dados realmente me permite representar o caso em que..."
- "Quero sentir como a API deveria parecer antes de escrevê-la."
- Qualquer coisa em que alguém queira **apertar botões e ver o estado mudar**.

Se a pergunta é "como isso deveria parecer", este é o ramo errado. Use [UI.md](UI.md).

## Processo

### 1. Declare a pergunta

Antes de escrever código, escreva qual modelo de estado e qual pergunta você está prototipando. Um parágrafo, no topo da demonstração (em uma introdução visível, não apenas um comentário). Um protótipo de lógica que responde à pergunta errada é desperdício puro, então torne a pergunta explícita para que ela possa ser verificada depois, esteja o usuário assistindo agora ou voltando a ela de forma assíncrona (AFK).

### 2. Isole a lógica em um módulo portátil

Coloque a lógica real (o trecho que está respondendo à pergunta) em um único bloco `<script>` escrito como um pequeno módulo puro que poderia ser retirado e largado na codebase real depois. A página ao redor dele é descartável; este módulo não.

A forma certa depende da pergunta:

- **Um reducer puro**: `(state, action) => state`. Bom quando ações são eventos discretos e o estado é um único valor.
- **Uma máquina de estado**: estados e transições explícitos. Bom quando "quais ações são sequer legais agora" faz parte da pergunta.
- **Um pequeno conjunto de funções puras** sobre um tipo de dado simples. Bom quando não há estado atual implícito, apenas transformações.
- **Uma classe ou module com uma superfície clara de métodos** quando a lógica genuinamente detém estado interno contínuo.

Escolha a forma que melhor se encaixa na pergunta feita, *não* a mais fácil de ligar a uma página. Mantenha-a pura: sem DOM, sem `document`, sem handlers de botão entrando dentro dela. A página chama para dentro dela; nada flui na direção contrária. É isso que torna o protótipo útil além de sua própria vida: uma vez respondida a pergunta, o reducer / máquina / conjunto de funções validado se ergue para o module real por conta própria.

### 3. Construa o arquivo HTML compartilhável

Um arquivo, HTML/CSS/JS simples: sem framework, sem bundler, sem servidor, tudo inline para que abra com duplo clique e sobreviva a ser enviado por email. Qualquer pessoa deve conseguir executá-lo abrindo-o.

Escreva-o para um não desenvolvedor. Cada rótulo está em **linguagem de domínio**, não código: botões e estado leem como o negócio, não como o reducer. Explique em palavras simples o que está acontecendo.

Disponha-o com uma hierarquia limpa, de cima para baixo:

1. **Título e explicação de uma linha** do que esta demonstração permite explorar (a pergunta do passo 1).
2. **Estado atual**: o estado relevante completo, renderizado como um painel legível (campos rotulados, não um despejo bruto de JSON), re-renderizado após cada clique para que a mudança seja visível. Onde ajudar um não desenvolvedor a acompanhar, sinalize o que acabou de mudar.
3. **Botões de exploração livre**: um botão por ação, sempre disponível, para que qualquer pessoa possa cutucar o modelo em qualquer ordem. Cada clique despacha sua ação e re-renderiza o estado.
4. **Walkthroughs guiados**: um conjunto de **cenários**, um por aba. Cada aba contém uma descrição curta em linguagem simples do cenário (a situação que ele monta e o que observar) e, abaixo dela, os **botões a apertar** ordenados para aquele cenário. Cada passo é um botão real: clicar nele executa aquela ação e avança para o próximo passo. Iniciar um walkthrough reseta para um estado inicial conhecido para que o cenário rode do mesmo jeito toda vez.

Escolha cenários que demonstrem os casos desajeitados, os difíceis de raciocinar no papel: o caminho feliz, um caso de borda traiçoeiro, uma tentativa de algo que deveria ser ilegal.

Mantenha-o bonito, mas contido: tipografia limpa, espaçamento generoso, uma cor de destaque. Sem animações, sem truques: nada que compita com o estado e os botões.

### 4. Entregue

Envie o arquivo a eles, ou abra-o para eles. Eles vão clicar pelos walkthroughs e pela exploração livre quando chegarem a isso; os momentos interessantes são quando dizem "espera, isso não deveria ser possível" ou "hã, assumi que X seria diferente"; esses são os bugs na _ideia_, que é todo o ponto. Se quiserem novas ações ou um novo cenário, adicione-os. Protótipos evoluem.

### 5. Capture a resposta e o protótipo

Uma vez que o protótipo respondeu à sua pergunta, capture a resposta, depois capture o protótipo do jeito que a [SKILL](SKILL.md) descreve. O mapeamento específico da lógica: o reducer / máquina / conjunto de funções validado se ergue para o module real (a decisão, absorvida); a casca HTML vai junto para a branch descartável que mantém o protótipo como fonte primária, e, sendo um único arquivo autocontido, continua trivialmente reexecutável lá.

## Anti-padrões

- **Não adicione testes.** Um protótipo que precisa de testes não é mais um protótipo.
- **Não o ligue ao banco de dados real.** Use estado em memória, a menos que a pergunta seja especificamente sobre persistência.
- **Não generalize.** Nada de "e se quiséssemos suportar X depois". O protótipo responde a uma pergunta.
- **Não misture a lógica e a página.** Se o módulo puro referencia o DOM, `document` ou handlers de botão, ele não é mais erguível. Mantenha a página como uma casca fina sobre um módulo puro.
- **Não recorra a framework, bundler ou servidor.** Um arquivo que o destinatário abre com duplo clique; um app React ou um servidor de desenvolvimento derrota o "compartilhável".
- **Não envie a casca HTML para produção.** A página é otimizada para ser clicada à mão. O módulo de lógica atrás dela é o trecho que vale a pena manter.
