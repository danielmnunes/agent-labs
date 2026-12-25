# Learn

Learn transforma um grafo em uma linha. O grafo de aprendizagem tem todo conceito como nó, com uma aresta de A para B quando B só faz sentido depois de A. O trabalho difícil é escolher quais conceitos vêm primeiro e quais ficam juntos em uma seção.

## Mapear o grafo de aprendizagem

Antes de escrever ou reestruturar Learn, esboce o grafo de aprendizagem nas suas notas de trabalho: todo conceito e os conceitos que cada um exige primeiro. O grafo é uma ferramenta de pensamento. Ele fica nas suas notas e nunca é commitado nem checado.

O grafo não tem ciclos. Um **forward mention** é um ciclo: ele depende de um conceito que o leitor encontrará depois. Ordene as seções para que a casa de cada conceito venha antes de seu primeiro uso. Onde um forward mention sobreviver a todas as ordenações, mantenha-o a um nome e um link, e conte-o como um custo a remover depois.

## Ordenar as seções

- **Agrupe conceitos relacionados.** Conceitos que compartilham um problema ou são usados juntos compartilham uma seção.
- **Amplo primeiro.** Seções iniciais dão ao leitor noção do todo: vários conceitos em profundidade rasa.
- **Profundo depois.** Seções posteriores retornam a um conceito para seus detalhes.
- **Profundo cedo em um conceito destravante.** Quando um conceito destrava a maior parte do restante, ensine-o em profundidade desde cedo.

A primeira seção nomeia os problemas que a biblioteca resolve e por que o leitor precisa dela. É o único lugar dos docs que vende.

## O arco problem-first

Toda seção segue este arco. É um arco, não um template: os títulos são livres, e uma seção ampla pode percorrê-lo uma vez para um grupo de conceitos.

1. **O problema.** Algo que o leitor tenta fazer, com as palavras dele. Mostre com código que dói sem o conceito. Um problema também pode ser conceitual, ou uma **lacuna**: algo que o leitor espera que a plataforma ou outra ferramenta preencha. Nomeie a lacuna.
2. **O conceito.** Apresente-o como a solução, pelo termo do glossário. Linke para os conceitos nos quais ele se baseia.
3. **O conceito funcionando.** Um exemplo conciso que resolve o problema. Veja [`examples.md`](examples.md).
4. **O que ele destrava.** Uma linha apontando para as seções que se baseiam nele.

## Asides

Profundidade que um leitor iniciante pode pular vai em um **aside**: um bloco recolhível, fechado por padrão. Folhas do grafo de aprendizagem e casos de borda são asides típicos. Um leitor que volta o abre; um leitor iniciante mantém seu lugar na linha.

## Casas

A casa de cada conceito é um título em Learn. Um conceito não precisa de página ou capítulo próprio, mas seu título tem uma âncora estável, porque Reference, Guides e o restante de Learn linkam para ele.
