---
name: principle-explain-the-number
description: "Aplique antes de medir, e antes de confiar, reportar ou agir sobre um número que você mediu: um ganho de velocidade, uma regressão, uma vazão, uma latência ou um resultado de eval. Encontre o que o limita, e descarte a hipótese de que ele mediu outra coisa que não o trabalho que você pensa."
disable-model-invocation: true
---

# Explique o número

- **Escreva a decisão antes de rodar.** Nomeie o resultado que a mudaria, e o piso de ruído. Pare quando a variação entre rodadas for maior que o efeito.
- **Pergunte "por que não o dobro?".** Nomeie o recurso ou o caminho de código que limita o resultado, a partir de um profile ou de contadores tirados durante uma rodada. Um palpite de quem leu o código não é um limitador.
- **Liste o que mais o número poderia estar medindo** (erros, trabalho pulado ou em cache, código que nunca rodou, um lado sem ajuste, ruído, um pedaço pequeno demais para importar) e descarte cada um com evidência.
- **Guarde a contagem de rodadas, a variação e o limitador junto com o número.**

Para um número de performance, rode a skill [benchmark-checklist](../benchmark-checklist/SKILL.md). Para um resultado de eval, pergunte se toda rodada fez a tarefa, se a diferença se sustenta entre tentativas e modelos, e se o cenário importa.
