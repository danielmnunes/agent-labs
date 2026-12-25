# Deepening

Como aprofundar com segurança um cluster de módulos rasos (shallow modules), dadas suas dependências. Pressupõe o vocabulário em [SKILL.md](SKILL.md): **module**, **interface**, **seam**, **adapter**.

## Categorias de dependência

Ao avaliar um candidato a deepening, classifique suas dependências. A categoria determina como o módulo aprofundado é testado através de sua seam.

### 1. In-process

Computação pura, estado em memória, sem I/O. Sempre aprofundável: faça merge dos modules e teste diretamente por meio da nova interface. Nenhum adapter necessário.

### 2. Local-substitutable

Dependências que têm substitutos locais de teste (PGLite para Postgres, sistema de arquivos em memória). Aprofundável se o substituto existir. O módulo aprofundado é testado com o substituto rodando na suíte de testes. A seam é interna; sem port na interface externa do module.

### 3. Remoto, mas próprio (Ports & Adapters)

Seus próprios serviços através de uma fronteira de rede (microservices, APIs internas). Defina um **port** (interface) na seam. O deep module detém a lógica; o transporte é injetado como um **adapter**. Os testes usam um adapter em memória. A produção usa um adapter HTTP/gRPC/fila.

Forma da recomendação: *"Defina um port na seam, implemente um adapter HTTP para produção e um adapter em memória para testes, de modo que a lógica fique em um único deep module, mesmo implantada através de uma rede."*

### 4. Externo verdadeiro (Mock)

Serviços de terceiros (Stripe, Twilio, etc.) que você não controla. O módulo aprofundado recebe a dependência externa como um port injetado; os testes fornecem um mock adapter.

## Disciplina de seam

- **Um adapter significa seam hipotética. Dois adapters significam uma seam real.** Não introduza um port a menos que pelo menos dois adapters sejam justificados (tipicamente produção + teste). Uma seam de adapter único é apenas indireção.
- **Seams internas vs seams externas.** Um deep module pode ter seams internas (privadas à sua implementação, usadas por seus próprios testes) além da seam externa em sua interface. Não exponha seams internas por meio da interface só porque os testes as usam.

## Estratégia de testes: substituir, não empilhar

- Testes unitários antigos em módulos rasos viram desperdício uma vez que existam testes na interface do módulo aprofundado; exclua-os.
- Escreva novos testes na interface do módulo aprofundado. A **interface é a superfície de teste**.
- Os testes asseveram resultados observáveis por meio da interface, não estado interno.
- Os testes devem sobreviver a refactors internos, já que descrevem comportamento, não implementação. Se um teste precisa mudar quando a implementação muda, ele está testando além da interface.
