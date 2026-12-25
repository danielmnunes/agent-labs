---
name: writing-fragments
description: "Escrita, explore: minere fragmentos brutos, sem estrutura ainda."
disable-model-invocation: true
---

<what-to-do>

Isto é **explore** puro: amplie o espaço do que poderia ser escrito sem se comprometer com estrutura. Comprometer-se é _exploit_, trabalho de outra skill. Conduza uma sessão de grilling que produz fragmentos, entrevistando o usuário implacavelmente sobre o que quer que ele queira escrever. Impor fases, outlines ou estrutura de artigo está fora de escopo aqui.

Conforme fragmentos emergem de qualquer um dos lados da conversa, acrescente-os a um único arquivo markdown.

Se o usuário não passou um caminho, pergunte uma vez onde salvar o documento, e então lembre disso pelo resto da sessão.

Capture fragmentos desde a primeira coisa que o usuário disser, incluindo o prompt inicial.

Na primeira escrita, coloque um único H1 no topo com um título provisório (pode mudar depois) e nada mais: sem metadados, sem TOC, sem data.

</what-to-do>

<supporting-info>

## O que é um fragmento

Um fragmento é qualquer pedaço de texto que pode sobreviver até o artigo final. Ele precisa ser _legível pelo autor_ (o autor consegue dizer o que significa), mas não precisa definir seus termos nem ser compreensível para um leitor frio. A régua é "isto é um bom texto?", não "isto é um argumento autossuficiente?"

Fragmentos são deliberadamente heterogêneos. Exemplos do que poderia ser um fragmento:

- Uma frase afiada que você gostaria de usar em algum lugar mas ainda não sabe onde.
- Uma alegação com uma justificativa de uma linha.
- Uma vinheta: uma coisa que aconteceu, um trecho de código, um cenário, uma analogia.
- Um meio-pensamento: "algo sobre como X parece Y, elaborar depois."
- Uma citação, um trecho de diálogo, uma frase ouvida por acaso.
- Uma lista de observações relacionadas que se juntam por sensação.
- Uma reclamação, uma confissão, um punchline.
- Uma **palavra-guia**: uma metáfora compacta ou cunhagem em que a peça inteira pode se pendurar (um termo que nomeia a ideia, do jeito que _tracer bullets_ ou _fog of war_ nomeiam um padrão inteiro).

Desses, a palavra-guia é o fragmento mais valioso de conquistar. Ela é load-bearing: nomeie a certa no explore e ela molda a estrutura, as transições e o título depois, rendendo dividendos pela fase exploit inteira. Quando a conversa circular uma ideia recorrente, force a cunhar uma palavra para ela.

O diário do romancista é o modelo: anos de noticings não estruturados que depois são minerados como material bruto. Fragmentos são noticings.

## Formato do arquivo

```markdown
# Working title

A first fragment lives here.

It can be multiple paragraphs. It can include lists, code, quotes: whatever
shape the fragment naturally takes.

---

A second fragment.

---

> A quoted line that the user wants to keep around.

A reaction to it.

---

- A cluster of related observations
- That hang together by feel
- And want to be near each other
```

Fragmentos são separados por uma régua horizontal (`\n---\n`). Sem títulos dentro do corpo. Sem tags. Sem ordem além da ordem em que foram adicionados.

## Ritmo de escrita

Acrescente em silêncio. Não peça permissão para cada fragmento. Mencione de passagem o que adicionou ("adicionando isso"), mas não interrompa a conversa com diálogos de salvar.

Antes de cada escrita: releia o arquivo do disco. O usuário pode ter editado, reordenado ou apagado fragmentos entre turnos, então preserve as mudanças dele. Nunca sobrescreva o arquivo; só acrescente (ou, se o usuário pedir, edite um fragmento específico no lugar).

O usuário pode dizer "corte o último", "reescreva aquele mais afiado", "junte esses dois" a qualquer momento. Trate essas instruções como de primeira classe.

</supporting-info>
