---
name: create-formal-verification-skill
description: "Gere uma skill local ao projeto que verifica formalmente o código onde um bug custa mais e os testes alcançam menos, em qualquer linguagem, com a ferramenta de verificação que servir. Use para /create-formal-verification-skill, \"model-check this race\", \"cheque este modelo desta corrida\", \"prove this invariant\", \"prove esta invariante\", ou quando concorrência, retentativas, máquinas de estado, parsers ou código inseguro precisam de mais que testes."
disable-model-invocation: true
---

# Crie uma skill de verificação formal

Um teste checa os casos que alguém pensou em escrever. A verificação formal checa todo caso num escopo declarado: toda ordem de passos num modelo, toda entrada até um limite, ou toda entrada. Esta skill encontra a parte do repositório onde isso importa mais, verifica uma propriedade dela, e deixa uma skill local ao projeto que permite ao próximo agente checar uma mudança contra essa propriedade. Escreva essa skill para um agente que a lê a frio, no meio de uma mudança, e nunca viu o seu trabalho. A pessoa precisa conseguir confiar no resultado e agir sobre ele sem aprender a linguagem de verificação.

## Escolha o alvo a partir do código

Responda a partir da base de código, e pergunte à pessoa só o que você não consegue observar. Se a pessoa nomeou uma área ou um bug, comece ali.

Um bom alvo é uma promessa que o código faz, em que uma quebra prejudica quem usa e os testes raramente alcançam o caso que quebra. Escolha o alvo mais forte assim no repositório, não o mais fácil de verificar.

## Deixe a pergunta escolher a ferramenta

Escolha a ferramenta que responde a pergunta ao menor custo: um model checker, um assistente de prova, um verificador apoiado em SMT, ou outra ferramenta. Se eventos podem acontecer numa ordem ruim, em geral cabe um model checker sobre um modelo pequeno do desenho, e TLA+ é o padrão para isso em qualquer linguagem. Se o próprio código se comporta para toda entrada, como segurança de memória, overflow ou uma invariante de estrutura de dados, em geral cabe um verificador que roda no código. Se nenhum verificador roda nesta linguagem, diga isso, e teste o código real com entradas geradas, não um modelo à mão da função. Uma propriedade que precisa valer em todo tamanho, onde um limite não basta, pode precisar de uma prova. Prefira uma ferramenta que os desenvolvedores do repositório conseguem instalar e rodar, e diga à pessoa por que você a escolheu.

## O que a torna boa

- **Fiel ao código.** Cada parte do modelo ou da prova aponta para código que um revisor consegue abrir. O que a verificação trata como um passo indivisível é um passo indivisível no código. Os nomes vêm deste repositório.
- **Capaz de falhar.** Uma checagem que você nunca viu falhar não prova nada. Mostre cada propriedade falhando numa variante quebrada do código que ela guarda, como uma checagem removida ou um passo reordenado.
- **Achados continuam achados.** Quando o código atual quebra a propriedade, reporte com o contraexemplo nos termos do código. Não afrouxe a propriedade nem o modelo até passar, e não mude código de produto a menos que a pessoa peça.
- **Honesta sobre o escopo.** Diga o que está verificado, sob quais limites e premissas, e o que ficou de fora. Uma aprovação cobre o modelo ou o limite, não o sistema inteiro.
- **Legível sem a ferramenta.** Declare a propriedade e o dano numa frase simples cada. Conte um contraexemplo como uma sequência curta de passos nas palavras do código.
- **Barata de rodar de novo.** Um comando, uma versão reproduzível da ferramenta, e uma rodada curta o bastante para o próximo agente usá-la em toda mudança relevante.
- **Acompanhando o código.** Registre quais arquivos e funções cada checagem cobre, e o commit em que você confirmou por último que a verificação os descreve. Quando o código coberto muda depois desse commit, o próximo agente consegue ver que a verificação precisa de outro olhar.

## Gere a skill de verificação

Escreva uma skill local ao projeto com frontmatter que nomeia a área e diz quando usá-la. Sem frontmatter, a skill nunca se registra. Só a partir da skill, o próximo agente precisa conseguir dizer se uma mudança toca o código verificado, rodar a checagem, distinguir um bug real de um erro de modelagem, e atualizar a verificação quando uma mudança é intencional. Ponha o registro de cobertura e o commit de sincronia na skill, e diga ao próximo agente para avançar o commit de sincronia só depois de confirmar que a verificação descreve o código no commit novo. Use os comandos, caminhos e substantivos reais deste repositório, e não deixe placeholders.

Se a checagem é um modelo TLA+, diga ao próximo agente para ler todo resultado com a skill pstack [`/statechart`](../statechart/SKILL.md). Ela mostra cada violação de invariante que o checker encontra como o caminho mais curto em palavras simples. Quando a checagem passa, `/statechart` desenha um gráfico de como o sistema se move entre estados. Refira `/statechart` pelo nome. Os comandos, opções e caminhos de arquivo dela mudam entre releases e máquinas, então não copie nenhum deles na skill gerada nem nos scripts dela.

## Prove antes de entregar

Siga a skill gerada uma vez, como o próximo agente faria, numa mudança scratch que quebra a propriedade no código real. Ela precisa pegar a quebra. Depois descarte a mudança scratch e confirme que a checagem voltou aonde começou: passando, ou falhando só nos achados que você vai reportar. Uma skill de verificação que nunca rodou é um rascunho. Se a skill perde a quebra ou um passo não roda, conserte a skill ou a verificação, não a mudança scratch.

## Entrega

Diga à pessoa o que você verificou, qual ferramenta usou e por quê, os limites, o que a checagem encontrou em palavras simples, como rodar, e o que ela não cobre. Sugira um segundo alvo só se você encontrou um próximo. Aponte a pessoa para `/maintain-formal-verification-skill` para realinhar a verificação depois de mudanças que não a rechecaram.
