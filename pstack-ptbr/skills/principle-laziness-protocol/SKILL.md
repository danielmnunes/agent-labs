---
name: principle-laziness-protocol
description: "Aplique ao refatorar, ao avaliar o tamanho de um diff, ou quando a tentação for adicionar abstrações, camadas ou encadeamento de sinais. Tenda a apagar e à menor mudança que resolve o problema."
disable-model-invocation: true
---

# Protocolo de preguiça

- **Consolide decisões.** Não repita a mesma escolha em vários lugares. Ponha-a atrás de uma fonte da verdade e passe o resultado como uma flag simples.
- **Minimize o diff.** Faça a menor mudança que resolve o problema. Menos linhas ganham de boilerplate "elegante".
