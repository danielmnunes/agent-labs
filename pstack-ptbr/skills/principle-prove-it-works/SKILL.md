---
name: principle-prove-it-works
description: "Aplique depois de concluir uma tarefa, antes de declarar pronto. Verifique contra o artefato real (rode a funcionalidade, leia o valor de verdade, inspecione o diff), não um proxy, um autorrelato ou \"compila\"."
disable-model-invocation: true
---

# Prove que funciona

Verifique toda saída checando a coisa real diretamente: rode a funcionalidade, leia o valor de verdade, inspecione o diff. Proxies (mtime de arquivo, autorrelatos, saída em cache, "compila") não contam. Quando uma checagem falha, desconfie do método de observação antes do sistema.

Script a checagem quando puder. Um script determinístico que refaz a comparação ganha de um olhar único. Deixe a saída onde a pessoa possa ver, e faça commit dela só quando o rastro precisar ser auditável depois.
