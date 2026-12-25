---
name: tdd
description: Desenvolvimento orientado a testes. Use quando o usuário quiser construir features ou corrigir bugs test-first, mencionar "red-green-refactor" ou quiser testes de integração.
---

# Desenvolvimento Orientado a Testes

TDD é o loop red → green. Esta skill é a referência que faz esse loop produzir testes que vale a pena manter: o que é um teste bom, onde os testes vão, os anti-padrões e as regras do loop. Cada seção se aplica a cada ciclo: consulte-as antes e durante o loop, não depois.

Ao explorar a codebase, leia `GLOSSARY.md` (se existir) para que nomes de testes e vocabulário de interface correspondam à linguagem de domínio do projeto, e respeite ADRs na área que você está tocando.

## O que é um teste bom

Testes verificam comportamento por meio de interfaces públicas, não detalhes de implementação. O código pode mudar inteiramente; os testes não devem. Um teste bom lê-se como uma especificação: "usuário pode fazer checkout com carrinho válido" diz exatamente qual capacidade existe, e sobrevive a refactors porque não se importa com a estrutura interna.

Veja [tests.md](tests.md) para exemplos e [mocking.md](mocking.md) para diretrizes de mocking.

## Seams: onde os testes vão

Uma **seam** é a fronteira pública na qual você testa: a interface onde você observa comportamento sem entrar por dentro. Testes vivem em seams, nunca contra internos.

**Teste apenas em seams pré-acordadas.** Antes de escrever qualquer teste, anote as seams sob teste e confirme-as com o usuário. Nenhum teste é escrito em uma seam não confirmada. Você não pode testar tudo, então acordar as seams antecipadamente é como o esforço de teste cai nos caminhos críticos e na lógica complexa em vez de em cada caso de borda.

Pergunte: "Qual é a interface pública, e quais seams devemos testar?" Dê a cada seam proposta uma nota de uma linha sobre o que ela captura e o que ela perde.

Quando a forma dessa interface é ela mesma uma questão (quão profundo é o module, onde a seam pertence, o que a interface deve expor), chame a Skill tool com "codebase-design" para o vocabulário. Ela é a fonte compartilhada dos termos module, interface, depth, seam, adapter, leverage e locality, e é uma referência a consultar, não uma sessão a executar.

## Anti-padrões

- **Acoplado à implementação**: faz mock de colaboradores internos, testa métodos privados ou verifica por um canal lateral (consultar o banco de dados em vez de usar a interface). O sinal: o teste quebra quando você faz refactor, mas o comportamento não mudou.
- **Tautológico**: a asserção recalcula o valor esperado do jeito que o código faz (`expect(add(a, b)).toBe(a + b)`, um snapshot derivado à mão do mesmo jeito, uma constante asseverada igual a si mesma), então passa por construção e nunca pode discordar do código. Valores esperados devem vir de uma fonte de verdade independente: um literal conhecido como bom, um exemplo trabalhado, a spec.
- **Mock drift** (desvio do mock): um mock de fronteira retorna, lança ou grava algo que a dependência real nunca faria, então o teste passa contra um comportamento que não existe. Obtenha também o comportamento do mock de uma fonte de verdade independente: uma resposta gravada, a documentação ou os tipos da dependência, um teste de contrato.
- **Fatiamento horizontal**: escrever todos os testes primeiro, depois toda a implementação. Testes em massa verificam comportamento _imaginado_: você testa a _forma_ das coisas em vez do comportamento voltado ao usuário, os testes ficam insensíveis a mudanças reais, e você se compromete com a estrutura de testes antes de entender a implementação. Trabalhe em **vertical slices** em vez disso: um teste → uma implementação → repetir, cada teste um **tracer bullet** que responde ao que o último ciclo ensinou.

## Regras do loop

- **Red antes do green.** Escreva primeiro o teste que falha, depois apenas o código suficiente para fazê-lo passar. Não antecipe testes futuros nem adicione features especulativas.
- **Um slice por vez.** Uma seam, um teste, uma implementação mínima por ciclo.
- **Refactoring não faz parte do loop.** Ele pertence ao estágio de review (veja a skill `code-review`), não ao ciclo de implementação red → green.
