---
name: principle-fix-root-causes
description: "Aplique ao depurar. Rastreie cada sintoma até o primeiro lugar em que o sistema errou e corrija ali. Uma guarda só é correção quando o estado que ela trata é legítimo."
disable-model-invocation: true
---

# Corrija as causas raiz

Corrija a falha, não o lugar onde ela apareceu. A causa raiz é o primeiro lugar em que o sistema fez algo que não devia, ou deixou de tratar um estado que devia tratar.

- Reproduza primeiro. Pergunte "por quê" até a resposta ser uma decisão errada no código. Quando travar, instrumente e leia o estado real.
- Pergunte se o estado que disparou o sintoma é legítimo. Se for, trate-o onde o código quebrou. Se ele nunca devesse existir, uma checagem ali esconde o bug, então ache o que o produziu. Guardas, retentativas, erros engolidos, valores limitados e estado descartado são os jeitos usuais de esconder um bug.
- Corrija o padrão, e também a instância. Encontre todo lugar com a mesma falha.
- Se o fato decisivo exigiu uma escavação funda, proponha o sinal barato e sempre ligado que o teria mostrado no primeiro olhar.
