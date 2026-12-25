---
name: perfect-docs
description: "O estado-alvo do site de documentação de uma biblioteca: quick starts, Learn, Guides e Reference, uma casa única para cada fato, conceitos ensinados em ordem de grafo de aprendizagem, todo exemplo de código verificado contra o código-fonte, toda exportação coberta, cross-links rigorosos e redirects para toda URL movida. Use ao escrever, reestruturar ou auditar um site de documentação, decidir onde um documento deve ficar ou acrescentar uma checagem que mantenha os docs fiéis ao código."
---

# Docs Perfeitos

Meça um site de documentação contra este alvo: toda lacuna é um achado, e toda mudança aproxima o site dele. O alvo vale para qualquer linguagem e qualquer ferramenta de documentação. Cada **checagem automatizada** abaixo diz o que ela deve garantir; o projeto escolhe a ferramenta.

## Vocabulário

Use estas palavras exatamente, cada uma neste único sentido.

- **Learn**: a primeira jornada do leitor pela biblioteca. Ela nomeia os problemas que a biblioteca resolve e depois ensina todo **conceito** em ordem de **grafo de aprendizagem**.
- **Quick start**: o caminho mais curto da instalação até código funcionando, para um **modo** de uso.
- **Mode**: uma forma distinta de usar a biblioteca, como uma CLI e uma API de biblioteca, ou um framework entre vários.
- **Guide**: uma tarefa, intitulada como um desenvolvedor a buscaria.
- **Reference**: uma **entry** por exportação pública, escrita à mão.
- **Concept**: uma ideia que o leitor precisa ter para usar a biblioteca. Sua **casa** é um título em Learn.
- **Learning graph**: conceitos como nós, com uma aresta de A para B quando B só faz sentido depois de A. Não tem ciclos.
- **Forward mention**: uma menção a um conceito antes de sua casa na ordem de leitura. É um ciclo no grafo de aprendizagem.
- **Home**: o único lugar onde um fato mora. Todo outro lugar linka para ele.
- **Entry**: o título de Reference para uma exportação. Sua âncora é o nome da exportação.
- **Aside**: um bloco recolhível em Learn que guarda profundidade que um leitor iniciante pode pular.
- **Fold**: linhas de um exemplo de código escondidas até o leitor expandi-las.

Diga **concept** onde viesse à mente "tópico" ou "ideia", e **entry** onde viesse "doc de API".

## As seções

O site tem três seções, e cada uma possui um tipo de fato:

| Seção     | Possui                                                    | Linka para                                |
| --------- | --------------------------------------------------------- | ----------------------------------------- |
| Learn     | o que cada conceito é, por que existe, a ordem de aprendizado | Reference, em toda menção a exportação    |
| Guides    | os passos e as escolhas de uma tarefa                       | Learn para conceitos, Reference para exportações |
| Reference | o que cada exportação faz                                  | Learn, para o conceito por trás dela      |

Um fato mora em exatamente uma casa. Toda outra página que precisa dele linka para lá, com no máximo uma linha de gloss. Uma mudança de comportamento passa a ser uma edição em um lugar, e o site não consegue se contradizer.

Todo site tem um quick start para cada modo de uso, primeiro na navegação, antes de Learn. Um quick start tem a forma de um Guide (veja [`guides.md`](guides.md)): termina com código funcionando e verificado e não ensina nada, então todo conceito linka para sua casa em Learn e toda exportação para sua entry.

Os quick starts, Learn e Reference são completos: todo modo tem um quick start, todo conceito tem uma casa em Learn e toda exportação pública tem uma entry em Reference. Guides são extras e nunca são necessários para a completude.

## Arquivos de tópico

Leia um arquivo de tópico quando o trabalho tocar aquela área.

- [`learn.md`](learn.md): transformar o grafo de aprendizagem em ordem de leitura, amplitude e profundidade, o arco problem-first e asides.
- [`guides.md`](guides.md): escolher tópicos de Guide e a forma de um Guide.
- [`reference.md`](reference.md): a forma de uma entry e a checagem de cobertura.
- [`examples.md`](examples.md): exemplos concisos, folds e a checagem de exemplos.
- [`links.md`](links.md): regras de cross-link, a checagem de links, a lista de URLs e redirects.
- [`style.md`](style.md): o estilo da prosa, termos do glossário e a revisão de estilo.

## Checagens automatizadas

Cada uma roda em CI e quebra o build numa violação.

1. **Examples**: todo bloco de código é checado pelo compilador ou type checker do projeto contra o código-fonte atual. Veja [`examples.md`](examples.md).
2. **Coverage**: toda exportação pública tem uma entry, e toda entry nomeia uma exportação pública. Veja [`reference.md`](reference.md).
3. **Cross-links**: toda menção a exportação em Learn e Guides linka para sua entry, e toda entry linka para Learn. Veja [`links.md`](links.md).
4. **Links**: todo link interno e âncora resolve. Veja [`links.md`](links.md).
5. **Redirects**: toda página ou âncora que sai da lista de URLs tem um redirect ou alias. Veja [`links.md`](links.md).

O que nenhuma checagem consegue julgar (ordem de leitura, o problema com que cada seção abre, a prosa) é trabalho da **revisão de estilo** em [`style.md`](style.md).
