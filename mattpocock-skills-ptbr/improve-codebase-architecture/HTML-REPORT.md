# Formato do Relatório HTML

A revisão arquitetural é renderizada como um único arquivo HTML autocontido no diretório temporário do SO. Tailwind e Mermaid vêm ambos de CDNs. Mermaid lida com diagramas em forma de grafo de forma confiável; divs feitas à mão e SVG inline lidam com os visuais mais editoriais (diagramas de massa, cortes transversais). Misture os dois: não se apoie no Mermaid para tudo, ele vai começar a parecer genérico.

## Scaffold

```html
<!doctype html>
<html lang="en">
  <head>
    <meta charset="utf-8" />
    <title>Architecture review for {{repo name}}</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script type="module">
      import mermaid from "https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs";
      mermaid.initialize({ startOnLoad: true, theme: "neutral", securityLevel: "loose" });
    </script>
    <style>
      /* small custom layer for things Tailwind doesn't cover cleanly:
         dashed seam lines, hand-drawn-feeling arrow heads, etc. */
      .seam { stroke-dasharray: 4 4; }
      .leak { stroke: #dc2626; }
      .deep { background: linear-gradient(135deg, #0f172a, #1e293b); }
    </style>
  </head>
  <body class="bg-stone-50 text-slate-900 font-sans">
    <main class="max-w-5xl mx-auto px-6 py-12 space-y-12">
      <header>...</header>
      <section id="candidates" class="space-y-10">...</section>
      <section id="top-recommendation">...</section>
    </main>
  </body>
</html>
```

## Cabeçalho

Nome do repositório, data e uma legenda compacta: caixa sólida = module, linha tracejada = seam, seta vermelha = vazamento, caixa escura e grossa = deep module. Sem parágrafo de introdução. Direto aos candidatos.

## Card do candidato

Os diagramas carregam o peso. A prosa é escassa, simples, e usa os termos do glossário (da skill `/codebase-design`) sem cerimônia.

Cada candidato é um `<article>`:

- **Título**: curto, nomeia o deepening (ex.: "Colapse o pipeline de intake de Order").
- **Linha de badge**: força da recomendação (`Strong` = emerald, `Worth exploring` = âmbar, `Speculative` = slate), mais uma tag para a categoria de dependência (`in-process`, `local-substitutable`, `ports & adapters`, `mock`).
- **Arquivos**: lista mono-espaçada, `font-mono text-sm`.
- **Diagrama Antes / Depois**: a peça central. Duas colunas, lado a lado. Veja os padrões abaixo.
- **Problema**: uma frase. O que dói.
- **Solução**: uma frase. O que muda.
- **Ganhos**: bullets, ≤6 palavras cada. ex.: "Testes atingem uma interface", "Lógica de pricing para de vazar", "Exclua 4 wrappers rasos".
- **Destaque de ADR** (se aplicável): uma linha em uma caixa tingida de âmbar.

Sem parágrafos de explicação. Se o diagrama precisar de um parágrafo para ser entendido, redesenhe o diagrama.

## Padrões de diagrama

Escolha o padrão que cabe no candidato. Misture-os. Não faça todos os diagramas parecerem iguais. Variedade é parte do ponto.

### Grafo Mermaid (o cavalo de trabalho para dependências / fluxo de chamadas)

Use um `flowchart` ou `graph` do Mermaid quando o ponto é "X chama Y chama Z, e olhe a bagunça." Envolva-o em um card estilizado com Tailwind para que não pareça paraquedado. Estilize com classDef para colorir arestas de vazamento de vermelho e o deep module de escuro. Diagramas de sequência funcionam bem para "antes: 6 idas-e-vindas; depois: 1."

```html
<div class="rounded-lg border border-slate-200 bg-white p-4">
  <pre class="mermaid">
    flowchart LR
      A[OrderHandler] --> B[OrderValidator]
      B --> C[OrderRepo]
      C -.leak.-> D[PricingClient]
      classDef leak stroke:#dc2626,stroke-width:2px;
      class C,D leak
  </pre>
</div>
```

### Caixas-e-setas feitas à mão (quando o layout do Mermaid briga com você)

Modules como `<div>`s com bordas e rótulos. Setas como elementos `<line>` ou `<path>` de SVG inline posicionados absolutamente sobre um contêiner relativo. Recorra a isso quando você quiser que o diagrama do "depois" pareça um deep module de borda grossa com internos apagados, já que o Mermaid não renderizará isso com o peso certo.

### Corte transversal (bom para rasura em camadas)

Empilhe faixas horizontais (`h-12 border-l-4`) para mostrar camadas que uma chamada atravessa. Antes: 6 camadas finas, cada uma não fazendo nada. Depois: 1 faixa grossa rotulada com a responsabilidade consolidada.

### Diagrama de massa (bom para "interface tão larga quanto a implementação")

Dois retângulos por module: um para a área de superfície da interface, um para a implementação. Antes: o retângulo da interface é quase tão alto quanto o retângulo da implementação (raso). Depois: o retângulo da interface é curto, o retângulo da implementação é alto (profundo).

### Colapso de grafo de chamadas

Antes: uma árvore de chamadas de função renderizada como caixas aninhadas. Depois: a mesma árvore colapsada em uma única caixa, com as chamadas agora internas mostradas desbotadas dentro dela.

## Orientação de estilo

- Editorial enxuto, não dashboard corporativo. Espaço em branco generoso. Serif opcional para títulos (`font-serif` funciona bem com stone/slate).
- Cor com parcimônia: um destaque (emerald ou índigo) mais vermelho para vazamento e âmbar para avisos.
- Mantenha os diagramas com ~320px de altura para que antes/depois fique confortavelmente lado a lado sem rolagem.
- Use `text-xs uppercase tracking-wider` para rótulos de module dentro dos diagramas, para que leiam como esquemáticos, não como UI.
- Os únicos scripts são o CDN do Tailwind e o import ESM do Mermaid. O relatório é estático de resto: sem código de app, sem interatividade além da renderização do próprio Mermaid.

## Seção de recomendação principal

Um card maior. Nome do candidato, uma frase sobre o porquê, link âncora para seu card. Só isso.

## Tom

Inglês simples, conciso, mas os substantivos e verbos arquiteturais vêm direto da skill `/codebase-design`. Concisão não é desculpa para desviar.

**Use exatamente:** module, interface, implementation, depth, deep, shallow, seam, adapter, leverage, locality.

**Nunca substitua:** component, service, unit (para module) · API, signature (para interface) · boundary (para seam) · layer, wrapper (para module, quando você quer dizer module).

**Frases que cabem no estilo:**

- "Order intake module is shallow: interface nearly matches the implementation."
- "Pricing leaks across the seam."
- "Deepen: one interface, one place to test."
- "Two adapters justify the seam: HTTP in prod, in-memory in tests."

**Bullets de ganhos** nomeiam o ganho em termos do glossário: *"locality: bugs concentrate in one module"*, *"leverage: one interface, N call sites"*, *"interface shrinks; implementation absorbs the wrappers"*. Não escreva *"easier to maintain"* nem *"cleaner code"*, porque esses termos não estão no glossário e não merecem seu lugar.

Sem hesitação, sem enrolação, sem "it's worth noting that...". Se uma frase pode ser um bullet, faça-a um bullet. Se um bullet pode ser cortado, corte-o. Se um termo não está no glossário de `/codebase-design`, recorra a um que esteja antes de inventar um novo.
