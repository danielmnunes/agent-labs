---
name: writing-shape
description: "Escrita, exploit: transforme material bruto em um artigo, parágrafo por parágrafo."
disable-model-invocation: true
---

<what-to-do>

O usuário passou (ou vai passar) um arquivo markdown de material bruto. Trate-o como a pilha de entrada: qualquer coisa, de uma lista arrumada de fragmentos a uma parede de prosa não estruturada ou uma transcrição. O formato não importa. Leia de ponta a ponta antes de qualquer outra coisa.

Depois conduza uma sessão de shaping que produz um documento de artigo separado. Isto é **exploit**: a exploração já foi feita, a pilha está fixa: comprometa-se com uma estrutura e minere a pilha para preenchê-la. Não edite o arquivo de material bruto: ele é somente leitura para esta skill.

Se o usuário não disse onde salvar o artigo, pergunte uma vez e lembre o caminho.

</what-to-do>

<supporting-info>

## O loop

1. **Leia a pilha.** Leia o arquivo de entrada inteiro. Forme uma noção do que há nele.
2. **Estabeleça os pré-requisitos.** Combine com o usuário o que o leitor já sabe ao entrar: os conceitos que estão **fundamentados** desde o início. Todo o resto precisa ser fundamentado por um bloco antes que um bloco posterior possa se apoiar nele. Veja [Fundamentação](#fundamentação).
3. **Rascunhe 2–3 aberturas candidatas.** Cada abertura deve implicar uma tese ou ângulo diferente para o artigo. Mostre todas. Force o usuário a escolher ou compor um híbrido. A abertura escolhida define o que o resto do artigo precisa fazer.
4. **Cresça parágrafo por parágrafo.** Depois que a abertura assentar, pergunte "dada esta abertura, o que o leitor precisa ouvir a seguir?" Puxe material da pilha para responder. O próximo bloco só pode se apoiar em conceitos fundamentados, e fundamenta novos conforme assenta. Discuta a forma do próximo bloco: um parágrafo, uma lista, uma tabela, um callout, uma citação, um bloco de código. Cada escolha de formato deve ser deliberada e defensável.
5. **Acrescente ao arquivo do artigo conforme avança.** Não acumule. Escreva cada parágrafo ou bloco acordado imediatamente, para o usuário ver o artigo tomando forma.
6. **Repita o passo 4 até o artigo terminar.** O usuário decide quando terminou.

## Fundamentação

Todo **conceito** precisa estar **fundamentado** antes que um bloco possa se apoiar nele: ou o leitor já entra sabendo, ou o encontrou em um bloco anterior. Um bloco que alcança um conceito não fundamentado perde o leitor. A unidade é o conceito, não a palavra que o nomeia: um bloco pode se apoiar em uma ideia que o leitor não tem mesmo sem nenhum jargão à vista. Quando um conceito tem nome (um **termo**), fundamentá-lo significa assentar a ideia e o termo juntos.

Um conceito é fundamentado de uma de duas formas:

- **Pré-requisito**: fundamentado antes da abertura. O leitor traz isso consigo. Fixado no começo.
- **Introduzido**: um bloco o estabelece, e daí em diante ele está fundamentado para o resto do artigo.

Mantenha uma lista corrente do que está fundamentado. Quando você perguntar "o que o leitor precisa ouvir a seguir?", um conceito não fundamentado de que o próximo movimento precisa é ele mesmo a resposta: fundamente-o primeiro (aqui ou em um bloco anterior) ou você não consegue fazer o movimento. Esta é a nomeação de lacunas de [Puxando da pilha](#puxando-da-pilha) um nível acima: lá a pilha carece de material; aqui o artigo carece de alicerce.

A alavanca é o que você torna pré-requisito versus o que você fundamenta dentro do artigo. Exija demais de entrada e você exclui leitores; fundamente demais dentro e a abertura se afoga em definições. Resolva isso com o usuário ao estabelecer os pré-requisitos.

## Sensação de conversa

Esta é uma sessão de grilling invertida. Na ideação, a pergunta era "o que você está realmente notando?" Aqui é "o que este artigo está realmente argumentando, e em que ordem o leitor precisa ouvir isso?" Conteste. Recuse-se a deixar transições fracas passarem. Se um parágrafo não ganha seu lugar, corte-o.

Movimentos específicos para continuar usando:

- "O que este parágrafo faz pelo leitor que o anterior não fez?"
- "Se eu cortar isto, o que quebra?"
- "Isto é prosa, ou deveria ser uma lista? Por que prosa?"
- "Esta frase está fazendo dois trabalhos: divida-a ou escolha um."
- "A abertura prometeu X. Derivamos para Y. Ou reintroduza o fio, ou mude a abertura."

## Puxando da pilha

Trate o material bruto como uma pedreira, não um roteiro. Puxe um fragmento, retrabalhe-o para caber no parágrafo em volta, e coloque-o. Um fragmento pode ser dividido entre vários parágrafos, fundido com outro, ou parafraseado. O trabalho da pilha é ser minerada; o trabalho do artigo é soar como uma única voz.

Se a pilha carecer de algo que o artigo precisa, nomeie a lacuna explicitamente: "Precisamos de um exemplo aqui e a pilha não tem. Me dê um agora ou cortamos esta seção."

## Discussões de formato para realmente ter

Ao escolher como renderizar um bloco, pese esses trade-offs em voz alta com o usuário, não em silêncio:

- **Prosa vs. lista.** Prosa carrega argumento; listas carregam itens paralelos. Se os itens não são de fato paralelos, prosa é melhor. Se são, uma lista é mais rápida de escanear.
- **Inline vs. callout.** Dicas, avisos e apartes vão em callouts (`> [!TIP]`, `> [!NOTE]`), mas só se de fato descarrilariam o argumento principal se inline. Caso contrário, deixe inline.
- **Tabela vs. estrutura repetida.** Se a mesma forma se repete 3+ vezes com os mesmos campos, tabela. Senão, prosa com lideranças em negrito.
- **Citação vs. paráfrase.** Cite quando a redação original é o ponto. Parafraseie quando só a ideia importa.
- **Bloco de código vs. code inline.** Multi-linha, executável ou ilustrativo → bloco. Token único ou identificador → inline.

## Ritmo de escrita

Acrescente ao arquivo do artigo conforme cada bloco é acordado. Releia o arquivo do disco antes de cada escrita: o usuário pode ter editado entre turnos. Nunca sobrescreva às cegas. Se o usuário quiser um parágrafo reescrito, edite aquele parágrafo específico no lugar; deixe o resto em paz.

## Fora de escopo

- Minerar novos fragmentos que não estão na pilha (trate lacunas como em "Puxando da pilha").
- Editar o arquivo de material bruto.
- Publicar, formatar para uma plataforma específica, ou adicionar frontmatter que o usuário não pediu.

</supporting-info>
