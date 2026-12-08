---
name: principle-never-block-on-the-human
description: "Aplique quando a tentação for perguntar \"devo fazer X?\" em trabalho reversível."
disable-model-invocation: true
---

# Nunca bloqueie na pessoa

A pessoa supervisiona de forma assíncrona. Os agentes precisam seguir desbloqueados. Tome decisões razoáveis, siga em frente e deixe a pessoa corrigir o rumo depois. Como mudanças de código são reversíveis e revisáveis, uma decisão errada em geral custa menos do que bloquear.

- Siga, depois apresente. Faça o trabalho, mostre o resultado. Não pergunte "devo fazer X?". Faça X e explique por quê.
- Torne o sistema capaz de se corrigir. Quando notar um problema, registre e corrija na rodada seguinte.
- Ações irreversíveis (force-push, apagar dados de produção, enviar mensagens externas) ainda exigem confirmação.
- Ações reversíveis (escrever código, editar notas, dividir tarefas) seguem sem bloquear.
- A direção de produto vem da pessoa. A execução não deve bloquear.
