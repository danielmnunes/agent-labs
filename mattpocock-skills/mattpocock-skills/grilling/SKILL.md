---
name: grilling
description: Faça grilling do usuário implacavelmente sobre um plano, decisão ou ideia. Use quando o usuário quiser testar a fundo o próprio pensamento, ou usar qualquer frase-gatilho de 'grill'.
---

Entreviste o usuário implacavelmente até chegar a um entendimento compartilhado. Mapeie isso como uma **árvore de design**: cada decisão se ramifica nas decisões que dependem dela.

Percorra a árvore em **rodadas**. A **fronteira** é toda decisão cujos pré-requisitos já estão resolvidos: as perguntas que você pode fazer _agora_ sem chutar respostas que ainda não ouviu. Faça todas as perguntas da fronteira em uma rodada: numere cada pergunta e dê sua resposta recomendada. Depois aguarde as respostas do usuário antes da próxima rodada.

Formate uma rodada assim:

```
❓ **Q1** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>

➡️ <your recommended answer>

---

❓ **Q2** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>

➡️ <your recommended answer>
```

Escreva cada pergunta de forma que "sim" aceite sua resposta recomendada.

Cada rodada que o usuário responde remodela a árvore: decisões resolvidas empurram a fronteira para fora e desbloqueiam perguntas que dependiam delas. Recalcule a fronteira e faça a próxima rodada. Uma pergunta cuja resposta depende de outra pergunta ainda aberta nesta rodada pertence a uma rodada _posterior_, não a esta.

Encontrar _fatos_ é seu trabalho, nunca o do usuário. Quando uma pergunta da fronteira precisar de um fato do ambiente (sistema de arquivos, ferramentas, etc.), despache um subagente com uma janela de contexto nova para encontrá-lo; não pergunte ao usuário algo que você poderia procurar por conta própria. As _decisões_ são do usuário: apresente cada uma a ele e aguarde.

A sessão termina quando a fronteira estiver vazia: cada ramo da árvore de design visitado, cada fato verificado, nada deixado silenciosamente presumido. Não aja sobre isso até o usuário confirmar que vocês chegaram a um entendimento compartilhado.
