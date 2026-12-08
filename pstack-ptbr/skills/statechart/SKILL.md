---
name: statechart
description: "Cheque um modelo TLA+ com TLC ou uma prova Lean 4 e desenhe em Mermaid. Reporte os caminhos de bug mais curtos para TLA+, e grafos de lemas em linguagem simples, árvores de prova, lacunas, passos que falham, código nativo e axiomas customizados para Lean 4. Use para /statechart."
disable-model-invocation: true
---

# Statechart

Desenhe como um sistema TLA+ se move entre estados, ou como uma prova Lean 4 funciona, nas palavras do operador.

## Rodar

`scripts/statechart` roda `scripts/statechart.ts` com Node 22.18 a 22.x, Node 23.6 ou posterior, Bun 1.1.5 ou posterior, ou Deno 2.0 ou posterior. No Windows nativo, rode `node --disable-warning=ExperimentalWarning <skill dir>/scripts/statechart.ts` com Node 22.18 a 22.x, ou Node 23.6 ou posterior. O primeiro argumento posicional escolhe o modo TLA+ ou Lean 4. `--out DIR` precisa ser novo ou vazio nos dois modos.

### Modelos TLA+

Trabalhe numa pasta de rascunho fora do repositório, escreva uma spec TLA+ e a config dela, e rode:

```sh
<skill dir>/scripts/statechart SPEC.tla [--config FILE] [--view FILE] [--out DIR]
```

A primeira rodada TLA+ instala TLC e Java com mise e precisa de rede. `--tactics` vale só para arquivos `.lean` e sai com código 2 em entradas `.tla`.

### Provas Lean 4

Rode contra um arquivo `.lean` pinado em Lean `v4.34.1`, ou um `.lean` avulso sem `lean-toolchain`:

```sh
<skill dir>/scripts/statechart FILE.lean THEOREM [--view FILE] [--tactics] [--out DIR]
```

- `THEOREM` aceita o nome completo da declaração ou um sufixo pontuado único em `FILE.lean`. Declarações unsafe e definições que não são teoremas saem com código 2.
- Aponte `--out` para uma pasta de rascunho fora do repositório, para os gráficos ficarem fora do checkout. Sem `--out`, a saída vai para `<short-theorem>-proof` ao lado de `FILE.lean`.
- `--view FILE` aplica um módulo de visão em linguagem simples a `lemmas.mmd` e `proof.mmd`.
- `--tactics` mostra as linhas cruas de tática Lean dentro das caixas de `proof.mmd`.
- `--config` vale só para specs TLA+ e sai com código 2 em entradas `.lean`.
- A busca da toolchain checa `LEAN_SYSROOT`, depois `lean` e `lake` no `PATH` a partir da raiz do pacote, depois uma instalação `mise` `http:lean` pinada em `v4.34.1`. Todo binário resolvido precisa reportar `v4.34.1`. Qualquer outro pin ou versão sai com código 2.
- Rodadas num pacote Lake chamam `lake setup-file` no lugar. `lake setup-file` escreve a pasta `.lake/` ignorada pelo git e pode criar `lake-manifest.json` quando o pacote não tem um. Copie o pacote Lake para uma pasta temporária primeiro, para `.lake/` ficar fora do checkout.

## Fluxo TLA+

### Escreva a spec

- Escreva cada regra que o operador aceita como um `INVARIANT`. Uma regra pode checar uma tela, um resultado, um valor armazenado ou uma mensagem. Acrescente qualquer variável de que uma regra precise, e nunca enfraqueça uma regra para ela passar.
- Escreva `Next` como uma disjunção de ações, como `YouPressPlay \/ YouPressStop`. Senão o TLC nomeia todo passo `Next`.
- Um estado sem passo de saída quebra `NoDeadlock`, mesmo quando é um estado final válido. Se um `INVARIANT` ou `PROPERTY` já usa `NoDeadlock`, o nome da regra é `CHECK_DEADLOCK`. Acrescente a `Next` uma ação no-op de estado final, como `Done == phase \in {"paid", "failed"} /\ UNCHANGED vars`, e rotule-a em `step()`.

### Escolha o gráfico TLA+

Ponha os rótulos de estado do operador, os rótulos das setas, as fases, as cores e o título num módulo `--view FILE`. O export `state(vars)` escolhe a forma do gráfico:

- Uma string desenha um gráfico plano: `export const state = (v) => (v.paid ? "Paid" : "Paying");`
- Um array desenha estados pai: `export const state = (v) => v.main.split(".");`
- Um objeto desenha uma região paralela por chave: `export const state = (v) => ({ Playback: v.playback, Volume: v.volume });`

Rotule estados com o que o operador vê ou com o que importa para ele, como "Paying" ou "Lease held, write pending", sem nomes de variável. Em `vars`, uma sequência TLA+ é um objeto com chaves a partir de 1, então `v.pc[1]` é `pc[1]`. Um conjunto é um array.

Exporte `step(action, from, to)` para rotular setas a partir do nome da ação TLC e dos `vars` de antes e de depois. Escreva o que o operador vê acontecer, como "you press play" ou "the connect fails", sem código e sem nomes de ação TLA+. Dê o mesmo rótulo a duas ações quando elas produzem a mesma transição no gráfico, para compartilharem uma seta.

Quando um passo exige uma condição, anexe-a entre colchetes nas palavras do operador, como `you press play [while the file loads]`. Num gráfico de regiões, omita colchetes das outras regiões. O comando acrescenta as condições das outras regiões sozinho, como `[when Offline]`, e colchetes customizados as substituem. Quando um valor sem rótulo decide o estado de destino, nomeie o desfecho no rótulo, como "the roster read fails".

A visão também pode exportar três propriedades opcionais:

- `group(vars)` devolve um nome de fase. Um estado do gráfico não ganha cor quando os estados do modelo por trás dele pertencem a grupos diferentes.
- `colors` mapeia cada nome de grupo a `blue`, `orange`, `purple`, `yellow`, `teal`, `tan` ou `pink`.
- `title` define o cabeçalho do gráfico.

Faça `state()`, `group()` e `step()` dependerem só dos próprios argumentos. O comando chama `state()` e `group()` no máximo uma vez por estado do modelo, chama `step()` no máximo uma vez por passo, e reusa essas respostas no gráfico e em `report.md`.

O gráfico omite passos que ficam dentro de um mesmo rótulo de estado. Divida um rótulo quando o operador precisa ver esse passo.

Mire em 20 setas ou menos. Primeiro engrosse os rótulos de `state()`. Una valores que se comportam igual, e descarte detalhes de que o operador não precisa, como uma chamada em voo cujo retorno não muda nada. Mantenha todo estado do caminho de bug e toda marca. Nunca transforme um estado `breaks` em `mayBreak`, nem una estados que quebram regras diferentes. Se o gráfico ainda estiver cheio demais, devolva `null` de `step()` para passos dispensáveis, como um reset universal ou uma seta duplicada. Quando esconder passos, siga quatro regras:

- Mantenha todo estado do gráfico alcançável por setas a partir de um estado inicial.
- Mantenha pelo menos uma seta de saída de todo estado do gráfico que consegue dar um passo no modelo.
- Esconda todos os passos atrás de uma seta, ou nenhum deles, para não estreitar a condição dela.
- Liste os passos escondidos na entrega.

### Leia o relatório TLA+

- Um estado recebe `breaks` quando todo estado do modelo por trás dele quebra uma regra, e `mayBreak` quando só alguns quebram. A Legend lista as regras quebradas por marca e junta várias regras numa marca só, então diga na entrega qual estado quebra qual regra. Num gráfico de regiões, um estado recebe uma marca quando toda combinação de estados de região que o inclui pode quebrar uma regra. Quando uma combinação pode quebrar uma regra e nenhum dos estados dela tem marca, todo estado dessa combinação recebe uma marca.
- O TLC explora além dos estados quebrados, então o gráfico inclui estados posteriores ao bug, e um modelo sem limite pode rodar para sempre. Mantenha as constantes pequenas ou acrescente um `CONSTRAINT`.
- Com `VIEW` ou `SYMMETRY`, o TLC colapsa estados equivalentes num representante. Uma seta pode apontar para esse representante em vez do estado que o passo alcançou, e `report.md` anota quando isso acontece.
- O TLC checa regras em estados além de um `CONSTRAINT` ou `ACTION_CONSTRAINT`, mas não os explora nem os checa para deadlock. O gráfico desenha um estado além do limite só quando um caminho de bug mais curto termina ali, e `report.md` dá esse caminho. O TLC também checa regras depois de passos excluídos por `ACTION_CONSTRAINT`, mesmo quando outro caminho alcança o estado seguinte. O gráfico desenha um passo excluído só quando um caminho de bug mais curto termina com ele.
- O comando roda o TLC com um worker na config como escrita. Quando uma regra quebra, ele tira essa regra e roda o TLC de novo até nenhuma regra quebrar. As reexecuções depois da primeira quebra param em 100.000 estados distintos. Se uma reexecução bate nesse teto ou para num erro, `report.md` lista as regras puladas em "Rules not checked" e o gráfico as deixa sem marca. Essas regras podem valer ou quebrar. Tire as regras quebradas da config ou encolha o modelo para checá-las. Como o módulo do teto muda a ordem das variáveis do TLC, uma reexecução de `PROPERTY` pode devolver um contraexemplo diferente.
- `tlc.out` guarda a saída do TLC na config como escrita. Quando o gráfico omite o caminho de bug de uma regra quebrada, `tlc-RULE.out` guarda a saída da rodada que a encontrou. Quando o Java roda com `-XX:+UseParallelGC` e o TLC repete o primeiro aviso, `tlc.out` registra esse aviso uma vez, porque o TLC omite a duplicata da saída `-tool`.

## Fluxo Lean 4

Uma rodada elabora `FILE.lean` uma vez e escreve até quatro arquivos em `--out`:

- `lemmas.mmd` desenha o `flowchart TD` de dependência do teorema, limitado a 60 nós. Cada lema começa com o resumo da docstring, cortado em fronteira de palavra ou de oração, acima do nome curto, e a legenda anota `Arrows mean uses`. Arestas sólidas atravessam só auxiliares do compilador. Arestas pontilhadas `via def` atravessam definições, opaques ou indutivos do usuário. Arestas grossas traçam os caminhos sem prova mais curtos.
- `proof.mmd` desenha a árvore de prova `flowchart TD` quando o teorema tem passos de tática, limitado a 40 blocos. As caixas omitem preâmbulos de tipo e de binder e tiram prefixos de pai repetidos como `mp.` de splits aninhados. Traduzem as tags padrão de caso do Lean `mp`, `mpr`, `inl`, `inr`, `zero`, `succ`, `nil`, `cons`, `true` e `false` para linguagem simples. Sem `--tactics`, as caixas omitem scripts crus de tática e mostram afirmações, hipóteses locais novas, lemas invocados e desfechos: `Proven`, `Unproven gap (sorry)`, `Failing step`, `Open goal` ou `Depends on unproven gap`.
- `report.md` lista o veredito da auditoria, os caminhos sem prova mais curtos, a lista completa de axiomas, hipóteses sem corte, goals e scripts de tática por bloco, enunciados de lemas e diagnósticos Lean no escopo do teorema alvo.
- `facts.json` guarda JSON `format: 1` de `scripts/lean/Extract.lean`.

### Escreva uma visão Lean 4

Ponha títulos em linguagem simples, resumos de afirmação, nomes de grupo e descrições de ramo num módulo `--view FILE`:

- `title` é uma string ou `{ lemmas?: string, proof?: string }`.
- `lemma(info)` devolve uma string em linguagem simples, `{ label, group?, hide? }`, `null` para esconder um lema de apoio limpo, ou `undefined`.
- `group(info)` devolve um título de subgrafo em linguagem simples para substituir nomes crus de módulo, `null` ou `undefined`.
- `branch(info)` devolve uma string em linguagem simples ou `{ label, detail? }` para um nó da árvore de prova. `info` carrega `id` estáveis como `"root"` e `"root.0"`, mais `goal`, `newHyps`, `tactics`, `lemmas`, `status`, `caseTag`, `rawCaseTag`, `depth`, `isRoot`, `isLeaf` e `times`. Quando `times > 1` dobra ramos com goals diferentes, `info.goal` é `""` e `info.newHyps` fica vazio.
- `caseLabel(tag, info)` devolve um rótulo de aresta em linguagem simples para um ramo de split, ou `undefined`.

O compilador impõe três regras de correção:

- Uma visão nunca pode esconder o teorema alvo, qualquer nó com `sorry` ou um passo que falha, qualquer axioma customizado, qualquer nó de computação nativa, nem qualquer lema que dependa de uma lacuna sem prova ou de um axioma. Se uma visão tenta esconder um desses, o comando sai com código 2.
- Uma visão nunca pode mudar classes de confiança nem pintar de verde um ramo sem prova. Classes de status, formas vermelhas ou âmbar, arestas grossas e selos de confiança vêm sempre dos fatos do Lean.
- Quando uma visão esconde um lema de apoio limpo, o compilador faz a ponte das arestas de dependência transitiva através dele, preserva todos os axiomas para `checkAxioms` continuar de acordo com `Lean.collectAxioms`, e registra a contagem escondida na legenda do gráfico e em `report.md`.

### Códigos de saída e fronteira de confiança

- Saída `0` significa uma prova fechada que usa no máximo `propext`, `Classical.choice` e `Quot.sound`.
- Saída `1` significa um achado de auditoria: `sorry`, um passo que falha no teorema alvo, um goal aberto, código nativo não checado como `native_decide` ou `Lean.ofReduceBool`, ou um axioma customizado.
- Saída `2` significa argumentos inválidos, um export ruim de `--view` ou violação de correção, um pin de Lean sem suporte, um arquivo com cabeçalho `module`, um teorema ausente ou ambíguo, ou uma falha de invariante de `checkAxioms` ou `checkTree`.
- Saída `130` ou `143` significa que `SIGINT` ou `SIGTERM` parou a rodada, matou o grupo de processos do worker e não escreveu nada.

A extração de táticas elabora o código do pacote, então gráficos Lean explicam provas e não substituem um build avulso nem um portão de verificação de axiomas.

## Mostre o gráfico

Mostre `chart.mmd` para TLA+, ou `lemmas.mmd` primeiro com `proof.mmd` como um detalhamento opcional para Lean 4, em blocos de código `mermaid`.

Para TLA+, o orçamento do gráfico é 500 estados contados pelo TLC na config como escrita. Acima de 500 estados, o comando desenha só os caminhos de bug e não escreve `chart.mmd` quando nenhuma regra quebra. Ele ainda checa cada regra, e `report.md` dá a contagem de estados e cada caminho de bug. Encolha o modelo para desenhar o grafo inteiro.

Renderize gráficos com Pele conforme `references/render.md` quando o operador pedir uma imagem ou quando um gráfico for grande demais para ler como texto. Não use outro renderizador a menos que o operador peça.

## Entrega

Dê ao operador cada gráfico, o texto Mermaid dele, e o comando para regenerar os arquivos numa pasta `--out` nova.

- Para TLA+, acrescente uma linha por bug com a regra, a frase do operador para essa regra, e o caminho numerado de `report.md`. Diga o que o modelo deixa de fora e quaisquer passos escondidos por `--view`.
- Para Lean 4, comece pelo gráfico de lemas em linguagem simples `lemmas.mmd` e inclua `proof.mmd` como detalhamento opcional. Liste cada caminho sem prova e o veredito de saída de `report.md`, e anote lemas de apoio escondidos por `--view`.

Quando um modelo TLA+ descreve código, reproduza cada caminho de bug contra o código real como teste ou repro ao vivo, um passo por ação. Se um bug não ocorre, trate o modelo como errado até provar o contrário.
