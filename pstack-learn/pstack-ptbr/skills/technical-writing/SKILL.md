---
name: technical-writing
description: "Padrão de escrita técnica em camadas: estrutura Diátaxis, frases no estilo Google para desenvolvedores, regras de instrução STE, sintaxe de Global English. Use para /technical-writing ou ao escrever ou revisar docs, RFCs, readmes, descrições de PR ou mensagens de commit."
disable-model-invocation: true
---

# Escrita técnica

Escreva para um engenheiro cansado entender na primeira leitura.

- Corte toda palavra que não trabalha.
- Use a palavra curta do dia a dia: "usar", não "utilizar".
- Quando uma regra piora uma frase, conserte a frase de outro jeito ou deixe quieta.
- Escreva o símbolo, arquivo, flag ou nome de comando real, não um sinônimo nem uma descrição dele.
- Não invente jargão. Use as palavras que um desenvolvedor diria em voz alta. Diga o que um padrão nomeado significa na primeira vez.

## Varie o ritmo

- Misture o comprimento das frases. Parta a frase que carrega dois pensamentos. Mantenha a frase longa que carrega um.
- Tenha um ponto de vista na explicação. Mantenha a referência seca.
- Seja específico. Não "mudanças de schema podem causar problemas", e sim "renomear uma coluna falha o build".

## Escolha o modo primeiro (Diátaxis)

Um documento, um modo. Não misture modos. Parta e enlace.

- **Tutorial: aprender fazendo.** Diga o que quem aprende vai construir. Cada passo produz um resultado visível, e você diz o que a pessoa deve ver. A explicação ganha uma oração e um link.
- **How-to: passos até um objetivo.** Resolva o problema de quem lê. Assuma competência. Só ação. Permita bifurcações. Nomeie o guia pela tarefa.
- **Reference: fatos para consulta.** Só descreva. Seja seco, completo e seguro. Espelhe a estrutura da coisa descrita.
- **Explanation: entender e o porquê.** Um tópico delimitado. Dê contexto: decisões de desenho, história, restrições, alternativas. Opinião é permitida aqui e em nenhum outro lugar.

## Escreva frases para quem lê (Google developer style)

- Fale com quem lê como "você", no presente.
- Diga quem faz o quê. A passiva só está bem quando o ator é desconhecido ou não vem ao caso.
- Escreva instruções como comandos. Ponha a condição antes da instrução e o caso comum primeiro.
- Sem buzzwords, sem linguagem figurada, sem "por favor", e nunca "simplesmente", "fácil" ou "rapidamente" num procedimento.
- Não pré-anuncie, e não comece frases consecutivas com a mesma expressão.
- Enlace com palavras que dizem para onde o link vai.
- Títulos carregam o ponto, em sentence case. Um h1 por página, sem níveis pulados.
- Listas numeradas para sequências, bullets para o resto. Introduza uma lista com uma frase completa. Mantenha os itens paralelos.
- Código vai em fonte de código. Elementos de UI vão em negrito. Use vírgula serial. Largue "etc.".

## Faça as afirmações carregarem uma de cada vez (regras STE)

- Uma instrução por frase. Um pensamento por frase em todo o resto.
- Parta instruções mais longas que cerca de 20 palavras e outras frases mais longas que cerca de 25.
- Ponha o aviso ou a condição antes do passo que ela guarda.
- Mantenha "o" e "um".
- Dê a cada palavra um sentido, e escolha uma palavra por ação.
- Escreva procedimentos como comandos diretos, nunca como narração e nunca na passiva.
- Evite palavras em "-ndo" / "-ing" quando puder.

## Não deixe frase aberta a duas leituras (Global English)

- Mantenha palavras como "só" e "não" junto da palavra que elas mudam.
- Quebre cadeias longas de substantivos.
- Faça todo "ele", "eles" e "isto" apontar para uma coisa óbvia. Nunca use "isto" ou "o que" para apontar uma oração inteira.
- Não derrube verbos, nem as palavrinhas que mostram a estrutura, como "que".
- Repita o artigo numa série quando isso evita uma leitura errada. Diga quais partes "e" ou "ou" junta.
- Use pontos, não ponto e vírgula nem travessões. Sem barras, e sem "(s)". Faça o texto entre parênteses uma unidade gramatical completa.
- Chame cada coisa por um nome, em todo lugar.
- Pule expressões idiomáticas, coloquialismos, abreviações latinas e metáforas.

## Voz e especificidades do repositório

- Aplique a skill **unslop** a todo doc que esta skill toca. Essa skill é dona do catálogo de padrões de slop: vocabulário de IA, enchimento, ressalva, marcas de formatação.
- Descrições de PR e mensagens de commit também são escrita. Toda camada exceto Diátaxis se aplica a elas. O corpo de um PR é um briefing que um revisor lê em menos de um minuto. Não cole logs de swarm, listas de SHA ou tabelas de métrica. Enlace-os.
- Strings de UI de produto não são documentação. Use as diretrizes de copy do seu produto para elas.
- Indente trechos de código com tabs. Escreva caminhos reais. Faça toda contagem ou afirmação de árvore verdadeira no commit que a pousa, e inclua o comando que a regenera.
