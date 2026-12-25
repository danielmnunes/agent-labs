---
name: principle-test-behavior-not-implementation
description: "Aplique quando você escreve, muda ou mantém um teste. Afirme o que os usuários do código conseguem observar, de modo que o teste falhe quando esse comportamento quebra e continue passando quando só o interno muda."
disable-model-invocation: true
---

# Teste comportamento, não implementação

Um teste é uma afirmação sobre o que os usuários do código conseguem observar pela interface: valores de retorno, erros, estado que eles conseguem ler de volta, e efeitos em sistemas de fora. Helpers privados, ordem interna de chamadas e dados intermediários são implementação.

Julgue cada teste contra duas edições imaginadas:

- **Quebre o comportamento** (um valor errado, um efeito pulado ou dobrado). Se o teste ainda passa, ele não prova nada. As causas usuais são uma asserção frouxa, um valor esperado calculado pelo código sob teste, e uma asserção sobre dados que o próprio teste montou.
- **Mude o interno** e mantenha todo resultado observável. Se o teste falha, ele está preso à implementação.

Mantenha um teste que pega a primeira edição e sobrevive à segunda. Reescreva ou apague o resto. Dirija o código pela interface pública com uma entrada concreta, e derive o valor esperado do requisito. O que um serviço externo recebe é comportamento. Uma chamada a um helper interno não é. Par "isto nunca acontece" com um caso em que acontece. Afirme o tipo de erro em que os chamadores ramificam, não a mensagem.
