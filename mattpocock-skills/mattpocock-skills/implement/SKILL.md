---
name: implement
description: "Implemente um pedaço de trabalho com base em um spec ou conjunto de tickets."
disable-model-invocation: true
---

Implemente o trabalho descrito pelo usuário no spec ou nos tickets.

Se o usuário passar uma referência de ticket, busque-a (e o spec dela, se houver) no issue tracker e declare o título antes de começar. Se a referência for ambígua, pergunte.

Chame a Skill tool com "tdd" onde possível, nas costuras pré-acordadas.

Rode typechecking com frequência, arquivos de teste individuais com frequência, e a suíte de testes completa uma vez ao final.

Uma vez terminado, faça commit do seu trabalho no branch atual.

Depois chame a Skill tool com "code-review" para revisar todos os commits feitos nesta sessão. Faça commit de quaisquer correções por cima.
