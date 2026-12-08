---
name: ketchup-video
description: "Ponha a pessoa em dia como /ketchup, com um vídeo curto legendado de slides do que aconteceu e as chamadas em espera como texto embaixo. Use para /ketchup-video."
disable-model-invocation: true
---

# Vídeo do ketchup

Siga [`/ketchup`](../ketchup/SKILL.md), mas mostre o que aconteceu num vídeo curto legendado em vez do resumo e dos visuais dele. A janela dele começa na última mensagem que a pessoa escreveu antes de `/ketchup-video`, não antes de qualquer `/ketchup` anterior. Escrever e renderizar o vídeo, fora do repositório, é a única exceção à regra de somente leitura dele. A resposta é a frase de abertura do ketchup, o vídeo embutido, uma linha nomeando qualquer trabalho restante que você pode fazer sozinho, e os itens de ação. Quando o vídeo mostra as opções de uma chamada, chame cada opção pelo nome que o vídeo dá. Se o render falha, diga isso numa linha e dê só as chamadas.

## Slides

Use os screenshots, gravações, diffs e dados que o trabalho produziu, não a prosa do chat sobre eles. Antes de desenhar, escreva a frase com que a pessoa deve sair e uma linha por slide. Derrube cada slide que não muda o que a pessoa sabe. Use no máximo 10 slides, e menos é melhor. Nenhuma das duas notas vai na resposta.

Cada slide faz um ponto. Construa os slides sobre uma figura e mude-a de slide a slide, em vez de cortar para uma sem relação. Uma cor ou forma significa a mesma coisa em todo slide. Mostre o trabalho em figuras, como um sistema funciona, uma stack de PR com o estado de cada PR, um antes e depois de uma correção, ou opções lado a lado. Aponte o que mudou com setas, destaques e movimento. Um slide nunca é uma lista de bullets, uma lista de status, uma tabela, ou caixas sem nada ligando.

Mantenha o texto no mínimo. Ponha cada rótulo na coisa que ele nomeia, em palavras simples que uma pessoa diria, não tags como "Testes: passam". Nunca legende o que uma figura mostra, e nunca dê um fato duas vezes, entre slides ou no texto sob eles.

Mostre o que resultou de cada coisa que a pessoa pediu, e se está pronto, ainda rodando, falhou ou não foi checado. Nunca mostre como pronto algo que ainda espera a pessoa. Mostre qualquer bug encontrado e corrigido no caminho. Se uma mudança visível não tem screenshot, diga isso no slide dela e nomeie o que mudou na tela. Desenhe só a partir de fatos que você tem. Nunca invente um número, e nunca desenhe uma tela que você não capturou.

## Legendas

Dê a cada slide uma linha curta de legenda, cerca de dez palavras, que diz o ponto do jeito que você contaria à pessoa, só a partir do que aquele slide mostra. Diga o que a figura significa em vez de ler os rótulos. Ponha a legenda numa faixa abaixo do slide, da mesma altura em todo slide e vazia fora da legenda, para ela nunca cobrir o slide. Deixe-a pequena, mas legível quando o vídeo toca no tamanho do chat.

## Render

Renderize um vídeo mudo em paisagem, como um mp4, com movimento entre slides. Cada frame é o próprio slide, de borda a borda, acima da faixa de legenda. Faça os frames a partir dos slides, nunca gravando uma tela, e queime cada legenda nos frames do slide dela para ela ficar na tela durante toda a permanência do slide. A permanência é o tempo em que um slide está totalmente na tela, sem contar o movimento de entrada ou de saída. Segure cada slide o bastante para ler as palavras que ele acrescenta, pelo menos um segundo para cada três palavras. Um slide acrescenta a legenda e cada palavra que não estava no slide anterior, inclusive um rótulo que ele muda. O primeiro slide acrescenta todas as palavras dele. Palavras dentro de um screenshot não contam.

Antes de embutir o vídeo, cheque o arquivo renderizado. Olhe um frame de cada slide no tamanho do chat, e cheque que a legenda é legível e não cobre nada. Meça cada permanência casando os frames do arquivo ao slide, não com um detector de frame parado, que conta as pontas fracas de um fade como paradas. Conte as palavras que cada slide acrescenta contra a permanência medida. Conserte qualquer slide que você não consegue ler nesse tempo, renderize de novo, e cheque de novo.
