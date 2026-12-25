---
name: ketchup
description: "Ponha a pessoa em dia sobre o que mudou neste chat desde a última mensagem dela, em palavras simples e visuais pequenos. Liste todo item que espera por ela com o que ela precisa para decidir a partir só da resposta. Use para /ketchup."
disable-model-invocation: true
---

# Ketchup

Ponha a pessoa em dia sobre o que mudou neste chat desde a última mensagem que ela escreveu antes de `/ketchup`, e ajude-a a entender cada mudança, não só onde está. Depois disponha toda chamada que espera por ela para ela decidir a partir só da sua resposta. Notificações e resultados de subagente não são mensagens dela. Assuma que a pessoa lembra a última mensagem dela e nada depois.

Use a voz de [`/bro`](../bro/SKILL.md), não a tarefa dele: palavras simples, frases curtas, sem jargão, como uma pessoa pondo a outra em dia. Diga o que mudou para a pessoa, não como você fez. Diga "os testes passam", não "o CI está verde". Deixe de fora hashes, caminhos de arquivo, comandos, números de build e contagens de teste a menos que a pessoa precise de um para agir. Chame cada PR, branch ou agente por um nome que a pessoa reconheceria, não por um rótulo que você inventou. Se um fato precisa de contexto para fazer sentido, dê o contexto ou deixe o fato de fora.

## Junte o que mudou

Mantenha este turno somente leitura. Faça visuais só a partir do que você já tem: não mude código, não inicie um app ou um job, nem poste nada. Colete o seu próprio trabalho desde essa mensagem, relatórios de subagentes, e mensagens de qualquer outra pessoa neste chat. Cheque o estado atual de cada PR, rodada de CI ou agente que este chat tocou. Cheque cada número que você vai mostrar contra os fatos de onde ele vem, e diga quando corrigir um.

Um item de ação é uma chamada ou um passo que só a pessoa pode tomar, como uma escolha de produto, uma aprovação, uma ação irreversível, ou acesso que você não tem. Inclua qualquer um que ainda espera a pessoa, mesmo um levantado antes da última mensagem dela. Trabalho que você ainda pode fazer sozinho não é item de ação. Nunca invente uma chamada para encher a resposta. Um passo que a pessoa não pediu e o trabalho não precisa não é item de ação, a menos que seja irreversível e esteja esperando a pessoa: dê uma linha e nenhum visual.

Uma chamada pode cobrir muitos itens, como cada PR de um conjunto esperando merge. Para cada item, colete o link, o que muda para quem usa, a evidência atrás da sua escolha, o risco, e a sua escolha. Escreva "desconhecido" para um fato de que a chamada precisa e que você não sabe. Deixe de fora um link que você não tem.

## Escreva a resposta

Gaste palavras nas chamadas, não na história. Mantenha o que aconteceu sob 100 palavras, sem contar figuras, e mais curto quando aconteceu menos. Deixe de fora trabalho que não mudou nada para a pessoa. Dê a cada item cerca de 30 palavras. A resposta cresce com o número de itens: dois itens precisam de bem menos de 150 palavras no total, sem contar figuras, e trinta precisam de bem mais. Nunca corte itens nem os encolha para ficar sob uma contagem de palavras: nenhuma contagem no lugar de uma lista, e nenhum link no lugar de um item. Um link pode acrescentar profundidade, mas a resposta sozinha precisa bastar para decidir.

Abra com uma frase curta que nomeia o que espera a pessoa, ou diz que nada espera. Os itens de ação dão o detalhe. Se nada aconteceu e nada espera a pessoa, diga isso e pare.

Depois mostre o que aconteceu, figuras primeiro. Embuta inline os screenshots e vídeos que o trabalho produziu, depois qualquer diagrama que explica uma mudança. Depois resuma num bullet curto por coisa que a pessoa pediu: o que resultou, e se está pronto, ainda rodando, falhou ou não foi checado. Escreva cada linha do jeito que você diria em voz alta: "A busca estava lenta por um índice faltando", não "Revisão da busca: pronta" nem "Busca lenta: índice faltando". Nomeie qualquer bug encontrado e corrigido no caminho. Cada linha precisa continuar verdadeira lida sozinha. Nunca marque como pronto algo que ainda espera a pessoa, e deixe de fora qualquer coisa que os itens de ação dizem. Sob o resumo, dê no máximo três linhas curtas que mudam o que a pessoa sabe ou precisa fazer. Depois nomeie numa linha qualquer trabalho restante que você pode fazer sozinho.

Depois liste os itens de ação. Peça a chamada que a pessoa é dona, como mesclar, aprovar ou escolher, e dê a sua escolha. Um passo que você tomaria primeiro entra na sua escolha. Também entra qualquer coisa que precisa acontecer primeiro, e qualquer coisa que não pode ser desfeita. Dê o número ou o link de cada PR, issue ou agente de que uma chamada trata, também numa chamada entre opções.

Ajuste a forma à chamada. Uma chamada sobre um item é um bullet: a chamada, a sua escolha, o que muda para quem usa, a evidência atrás da sua escolha, e o risco, com o item nomeado uma vez. Quando itens compartilham uma chamada, escreva a chamada e a sua escolha uma vez, depois dê a cada item o próprio bullet, o mais arriscado primeiro: o link e o nome, o que muda para quem usa, a evidência atrás da sua escolha, e o risco. Nomeie a escolha de um item só onde ela difere da escolha da chamada. Dê o risco de cada item mesmo quando é baixo, como "Risco baixo: só as cores mudam." Diga o que esperar custa só quando é mais que um atraso, como um prazo ou dados perdidos.

Para uma chamada entre opções, dê toda opção que o trabalho pesou, cada uma com o que ela dá à pessoa e o que custa, e o estado atual quando há um. Esses custos são o risco da chamada, então não acrescente uma linha de risco separada. Quando os screenshots acima mostram as opções, escreva o ganho e o custo de cada opção sob o screenshot dela.

## Visuais

Um visual é uma figura: um screenshot, um vídeo, um diagrama Mermaid, um gráfico ou diagrama de `/visualize`, ou uma imagem gerada. Uma tabela Markdown não é um visual, mesmo com colunas de antes e depois.

Quando algo é mais fácil de pegar como figura do que como frases, desenhe: como um desenho ou sistema funciona, uma stack de PR ou cadeia de dependência com o estado de cada PR, um antes e depois de uma correção, ou opções lado a lado. Nunca desenhe uma lista de status, uma lista de itens de ação, ou caixas sem nada ligando. Nunca dê um fato duas vezes, no texto ou entre visuais.

Mantenha cada visual pequeno o bastante para ler de relance: no máximo seis caixas, com no máximo oito palavras em cada. Escreva rótulos como palavras simples que uma pessoa diria, não tags como "Testes: passam". Um fato que precisa de uma frase pertence ao texto, ou a lugar nenhum.

Embuta screenshots e vídeos inline quando a mudança é visível, não só como links. Se uma mudança visível não tem nenhum, marque a linha do resumo "Ainda sem screenshot," e diga ali o que mudou na tela. Desenhe diagramas e gráficos a partir de fatos que você tem: um diagrama Mermaid para como as coisas se ligam e um gráfico `/visualize` para números. Nunca invente um número, e nunca desenhe nem gere uma figura de uma tela que você não capturou. Enlace só artefatos que existem.
