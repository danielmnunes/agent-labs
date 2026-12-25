# Links

As seções são rigorosamente interligadas, e todo link é checado.

## Regras de cross-link

- **Learn e Guides para Reference**: toda menção em inline code a uma exportação pública linka para sua entry. Toda menção, não só a primeira.
- **Guides para Learn**: todo conceito de que um Guide depende linka para sua casa em Learn.
- **Reference para Learn**: toda entry linka para pelo menos um título de Learn.

A checagem de cross-links quebra o build numa menção a exportação sem link em Learn ou num Guide, e numa entry sem link para Learn.

## A checagem de links

Todo link interno resolve para uma página existente, e toda âncora para um título existente. Um link ou âncora quebrado quebra o build.

## A lista de URLs e redirects

O repo commita uma lista de toda URL publicada: cada página e cada âncora de título. O build a regenera, de modo que um rename aparece como diff na revisão.

A checagem de redirects compara a lista regenerada com a commitada:

- Uma página que sai da lista precisa de um redirect para sua nova casa.
- Uma âncora que sai da lista precisa de um alias no novo título. Um servidor não consegue redirecionar um fragmento.
- Uma página ou âncora sem nova casa (uma exportação excluída) redireciona para a página pai mais próxima.

Redirects e aliases ficam para sempre. Um link num tweet ou resposta antiga continua funcionando.
