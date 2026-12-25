---
name: codebase-design
description: Vocabulário compartilhado para projetar módulos profundos (deep modules). Use quando o usuário quiser projetar ou melhorar a interface de um module, encontrar oportunidades de deepening, decidir onde vai uma seam, tornar o código mais testável ou navegável por IA, ou quando outra skill precisar do vocabulário de deep-module.
---

# Design de Codebase

Projete **módulos profundos (deep modules)**: muito comportamento atrás de uma interface pequena, colocado em uma seam limpa, testável por meio dessa interface. Use esta linguagem e estes princípios onde quer que código esteja sendo projetado ou reestruturado. O objetivo é leverage para chamadores, locality para mantenedores e testabilidade para todos.

## Glossário

Use estes termos exatamente: não substitua "component", "service", "API" ou "boundary". Linguagem consistente é todo o ponto.

**Module**: qualquer coisa com uma interface e uma implementação. Deliberadamente agnóstico de escala: uma função, classe, pacote ou fatia que atravessa camadas. _Evite_: unit, component, service.

**Interface**: tudo o que um chamador precisa saber para usar o module corretamente: a assinatura de tipo, mas também invariantes, restrições de ordem, modos de erro, configuração necessária e características de desempenho. _Evite_: API, signature (estreito demais, eles se referem apenas à superfície em nível de tipo).

**Implementation**: o que está dentro de um module, seu corpo de código. Distinto de **Adapter**: uma coisa pode ser um adapter pequeno com uma implementação grande (um repositório Postgres) ou um adapter grande com uma implementação pequena (um fake em memória). Recorra a "adapter" quando a seam for o tópico; "implementation" caso contrário.

**Depth**: o leverage na interface. A quantidade de comportamento que um chamador (ou teste) pode exercitar por unidade de interface que precisa aprender. Um module é **deep** quando uma grande quantidade de comportamento fica atrás de uma interface pequena, **shallow** quando a interface é quase tão complexa quanto a implementação.

**Seam** _(Michael Feathers)_: um lugar onde você pode alterar comportamento sem editar naquele lugar; a *localização* em que a interface de um module vive. Onde colocar a seam é sua própria decisão de design, distinta do que vai atrás dela. _Evite_: boundary (sobrecarregado com o bounded context do DDD).

**Adapter**: uma coisa concreta que satisfaz uma interface em uma seam. Descreve *papel* (qual slot ela preenche), não substância (o que está dentro).

**Leverage**: o que os chamadores obtêm da depth. Mais capacidade por unidade de interface que aprendem. Uma implementação se paga em N call sites e M testes.

**Locality**: o que os mantenedores obtêm da depth. Mudança, bugs, conhecimento e verificação se concentram em um lugar em vez de se espalharem entre chamadores. Corrija uma vez, corrigido em todo lugar.

## Deep vs shallow

**Módulo profundo (deep module)** = interface pequena + muita implementação:

```
┌─────────────────────┐
│   Small Interface   │  ← Few methods, simple params
├─────────────────────┤
│                     │
│  Deep Implementation│  ← Complex logic hidden
│                     │
└─────────────────────┘
```

**Módulo raso (shallow module)** = interface grande + pouca implementação (evite):

```
┌─────────────────────────────────┐
│       Large Interface           │  ← Many methods, complex params
├─────────────────────────────────┤
│  Thin Implementation            │  ← Just passes through
└─────────────────────────────────┘
```

Ao projetar uma interface, pergunte:

- Posso reduzir o número de métodos?
- Posso simplificar os parâmetros?
- Posso esconder mais complexidade dentro?

## Princípios

- **A profundidade é uma propriedade da interface, não da implementação.** Um módulo profundo pode ser internamente composto de partes pequenas, mockáveis e substituíveis; elas apenas não fazem parte da interface. Um module pode ter **seams internas** (privadas à sua implementação, usadas por seus próprios testes) além da **seam externa** em sua interface.
- **O teste de exclusão (deletion test).** Imagine excluir o module. Se a complexidade desaparece, era um pass-through. Se a complexidade reaparece em N chamadores, ele estava se pagando.
- **A interface é a superfície de teste.** Chamadores e testes cruzam a mesma seam. Se você quer testar _além_ da interface, o module provavelmente tem a forma errada.
- **Um adapter significa seam hipotética. Dois adapters significam uma seam real.** Não introduza uma seam a menos que algo realmente varie através dela.

## Projetando para testabilidade

Interfaces boas tornam o teste natural:

1. **Aceite dependências, não as crie.**

   ```typescript
   // Testable
   function processOrder(order, paymentGateway) {}

   // Hard to test
   function processOrder(order) {
     const gateway = new StripeGateway();
   }
   ```

2. **Retorne resultados, não produza efeitos colaterais.**

   ```typescript
   // Testable
   function calculateDiscount(cart): Discount {}

   // Hard to test
   function applyDiscount(cart): void {
     cart.total -= discount;
   }
   ```

3. **Superfície pequena.** Menos métodos = menos testes necessários. Menos parâmetros = configuração de teste mais simples.

## Relações

- Um **Module** tem exatamente uma **Interface** (a superfície que ele apresenta a chamadores e testes).
- **Depth** é uma propriedade de um **Module**, medida em relação à sua **Interface**.
- Uma **Seam** é onde a **Interface** de um **Module** vive.
- Um **Adapter** fica em uma **Seam** e satisfaz a **Interface**.
- **Depth** produz **Leverage** para chamadores e **Locality** para mantenedores.

## Enquadramentos rejeitados

- **Depth como razão entre linhas de implementação e linhas de interface** (Ousterhout): premia inflar a implementação. Usamos depth-as-leverage em vez disso.
- **"Interface" como a palavra-chave `interface` do TypeScript ou os métodos públicos de uma classe**: estreito demais: interface aqui inclui todo fato que um chamador precisa saber.
- **"Boundary"**: sobrecarregado com o bounded context do DDD. Diga **seam** ou **interface**.

## Indo mais fundo

- **Deepening de um cluster dadas suas dependências**, veja [DEEPENING.md](DEEPENING.md): categorias de dependência, disciplina de seam e testes de replace-don't-layer.
- **Explorar interfaces alternatives**, veja [DESIGN-IT-TWICE.md](DESIGN-IT-TWICE.md): inicie subagentes paralelos para projetar a interface de várias maneiras radicalmente diferentes, depois compare em depth, locality e posicionamento de seam.
