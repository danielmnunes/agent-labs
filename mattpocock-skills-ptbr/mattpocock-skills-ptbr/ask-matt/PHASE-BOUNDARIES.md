# Fronteiras de fase

Uma **fase** é um pedaço de trabalho dentro de uma sessão: o grilling, a implementação, o QA. A definição é nebulosa de propósito: uma fase termina quando você pensa *"ok, terminamos isso"*.

A **fronteira de fase** é a lacuna entre duas fases, e é o único lugar onde essa decisão pertence. No meio da fase não há decisão a tomar: continue, ou reparta o trabalho que resta em subagentes. Compactar no meio da fase faz o agente perder o fio.

## As cinco opções

| Opção        | O que faz                                                         |
| ------------ | ----------------------------------------------------------------- |
| **Continuar** | Fica na sessão. Nenhuma troca de contexto.                         |
| **`/clear`** | Esvazia a janela de contexto e começa do nada.                     |
| **`/handoff`** | Escreve um arquivo markdown portátil e semeia uma sessão em qualquer lugar com ele. |
| **Subagente** | Manda a tarefa para a própria janela de contexto e recebe um relatório de volta. |
| **`/compact`** | Comprime este contexto e semeia uma sessão nova com o resumo.      |

## A árvore

Trabalhe de cima para baixo na fronteira. O primeiro **sim** vence.

**1. Você pode continuar nesta sessão?** Duas coisas fazem a resposta ser sim: a próxima fase precisa desta fase como **fonte primária**, ou você ainda tem [smart zone](https://www.aihero.dev/ai-coding-dictionary/smart-zone) suficiente (cerca de 150k tokens) para a próxima fase caber. Grilling → implementação é o sim padrão: a implementação quer o raciocínio na íntegra, não um resumo dele. Continuar não custa nada e não perde nada, então descarte-a antes de qualquer outra coisa.

**2. O contexto é irrelevante para o que vem a seguir?** Tudo nesta sessão (a exploração, as decisões, os becos sem saída) é descartável? Se sim, **`/clear`**. É o movimento mais barato do tabuleiro: não toma tempo e devolve a janela inteira. `/clear` também não é terminal: a sessão antiga permanece retomável.

O custo de errar aqui é de mão única. Limpe um contexto *relevante* e você perde o **porquê** por trás do que construiu, e nenhuma releitura do diff traz isso de volta.

**3. Você precisa fazer handoff?** `/handoff` é estreito. Você só precisa dele quando está:

- trocando para um **novo harness** (Claude → Codex),
- indo para um **novo diretório** ou repositório,
- enviando o trabalho para um **colega**,
- ou bifurcando uma tarefa paralela que encontrou **no meio da fase** sem descarrilar o que está fazendo.

Essa lista é a cláusula inteira. O que `/handoff` compra é **portabilidade**: um arquivo que viaja. Se nada está viajando, você não precisa dele.

**4. A tarefa pode ser feita AFK?** Ela está bem delimitada o bastante para rodar com você longe do teclado, sem direcionamento? Então mande para um **subagente** e deixe esta sessão intacta. Review automatizado é o caso padrão: o agente lê o diff e reporta, e você não é necessário enquanto isso acontece.

**5. Caso contrário, `/compact`.** Contexto relevante, mesmo harness, mesmo diretório, e você precisa ficar no loop: é onde a árvore desemboca, e desemboca aqui com frequência. Passe uma instrução (`/compact vamos fazer QA desta área`) para que o resumo mantenha o que a próxima fase precisa.

`/compact` é o **padrão, não o primeiro alcance**. Ele fica na base porque as quatro perguntas acima são todas mais baratas ou mais precisas. O modo de falha quando as pessoas começam por aqui é uma sessão nova que está confiantemente errada sobre uma decisão que o resumo achatou.

## Fontes primárias e secundárias

Todo movimento exceto **Continuar** transforma uma **fonte primária** em uma **fonte secundária**: a sessão como aconteceu, substituída por um resumo dela. A troca é sempre da mesma forma:

| Fonte                             | Informação | Ruído | Espaço para manobrar |
| --------------------------------- | ---------- | ----- | -------------------- |
| Primária (Continuar)              | Completa   | Muito | Pouco                |
| Secundária (`/compact`, `/handoff`) | Com perdas | Menos | Muito                |

É por isso que a pergunta 1 vem primeiro. Você só paga a perda quando ficar custa mais do que economiza.

## Estes são julgamentos

As perguntas não são objetivas: cada uma tem gosto pessoal embutido, e a mesma fronteira pode pender para dois lados em dias diferentes. O valor está em fazê-las **em ordem**, na fronteira em vez de no meio do trabalho.
