---
name: principle-make-operations-idempotent
description: "Aplique ao desenhar comandos, passos de ciclo de vida ou laços de processamento que rodam no meio de crashes, reinícios e retentativas. Convirja para o mesmo estado final independentemente de rodadas parciais anteriores."
disable-model-invocation: true
---

# Torne as operações idempotentes

Desenhe toda operação que muda estado para convergir ao estado correto, não importa quantas vezes rode e onde a rodada anterior parou.

Derive cada passo do estado que existe, não do que a rodada anterior pretendia fazer. Leia o estado atual, compare com o objetivo e aplique só a diferença.

Qualquer coisa que uma rodada deixe para trás (um lock, um arquivo temporário, um registro pela metade, um job reivindicado) precisa ser reconhecível como velha pela próxima rodada, por uma evidência que vale onde quer que a rodada anterior tenha parado. Escreva num caminho temporário e renomeie para o lugar.

O teste: o que acontece se isto rodar duas vezes? E se a rodada anterior tiver caído em cada ponto possível? Se a resposta depender do que ficou para trás, acrescente um passo de reconciliação.
