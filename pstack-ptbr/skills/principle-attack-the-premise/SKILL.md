---
name: principle-attack-the-premise
description: "Aplique quando duas ou mais correções que compartilham uma premissa tiverem falhado na mesma barreira. Escreva a premissa e teste-a diretamente antes de escrever outra correção que a assuma."
disable-model-invocation: true
---

# Ataque a premissa

Quando duas ou mais correções que compartilham uma premissa falharam na mesma barreira, desconfie da premissa, não das correções.

- Escreva a premissa: a frase única que toda correção fracassada assumiu.
- Teste-a antes da próxima correção. Encontre uma observação que sairia diferente se a premissa fosse falsa, e produza essa observação. Olhe como as falhas se distribuem, não só o tamanho delas.
- Se a evidência contradiz a premissa, procure o que as falhas têm em comum e que ela não previa. Se uma parte sempre cai do lado que perde, mude o que a coloca ali em vez de acrescentar um mecanismo que limpa depois.

Não comece a próxima correção antes de a premissa estar escrita e testada.
