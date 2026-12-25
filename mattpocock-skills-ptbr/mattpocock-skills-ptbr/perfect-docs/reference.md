# Reference

Reference descreve o que cada exportação pública faz, para um leitor que já entende a biblioteca. É escrita à mão, como páginas nativas do site de docs: faz cross-links livremente e adota a forma que servir ao leitor. Nunca é gerada a partir de doc comments.

## Entries

Cada exportação pública tem exatamente uma **entry**: um título cuja âncora é o nome da exportação. Uma entry contém:

1. **A assinatura**, como um bloco de código checado (veja [`examples.md`](examples.md)). Quando a assinatura muda, o build falha até a entry ser atualizada.
2. **O que faz**: parâmetros, valor de retorno e os erros que levanta.
3. **Links para Learn**: pelo menos um, para o conceito por trás da exportação.

Uma entry descreve. O porquê e o ensino moram em Learn, atrás de um link.

Coisas sem exportação (arquivos de configuração, flags de CLI, variáveis de ambiente) também recebem entries escritas à mão. Cada uma precisa de uma checagem de cobertura contra o lugar onde suas opções são definidas.

## A checagem de cobertura

A checagem roda nos dois sentidos:

- Ela lista as exportações públicas do pacote a partir de seus entry points, com a ferramenta própria da linguagem (o compilador, um grafo de módulos). Toda exportação sem entry falha.
- Ela lista toda entry. Toda entry cujo nome não é uma exportação pública falha, para que um rename ou uma exclusão não deixe uma entry obsoleta.

"Público" significa o que o pacote expõe aos seus usuários, não todo símbolo no código-fonte. A checagem lê as exportações do código, nunca seus comentários.
