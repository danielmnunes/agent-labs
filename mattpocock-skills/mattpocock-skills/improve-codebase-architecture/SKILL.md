---
name: improve-codebase-architecture
description: Varra uma codebase em busca de oportunidades de deepening, apresente-as como um relatório HTML visual e depois faça grilling daquela que você escolher.
disable-model-invocation: true
---

# Melhore a Arquitetura da Codebase

Revele fricção arquitetural e proponha **oportunidades de deepening**: refactors que transformam módulos rasos em profundos. O objetivo é testabilidade e navegabilidade por IA.

Este comando é _informado_ pelo modelo de domínio do projeto e construído sobre um vocabulário de design compartilhado:

- Chame a Skill tool com "codebase-design" para o vocabulário de arquitetura (**module**, **interface**, **depth**, **seam**, **adapter**, **leverage**, **locality**) e seus princípios (o teste de exclusão, "a interface é a superfície de teste", "um adapter = seam hipotética, dois = real"). Use esses termos exatamente em toda sugestão, e não desvie para "component", "service", "API" ou "boundary".
- A linguagem de domínio em `GLOSSARY.md` dá nomes a seams boas; ADRs em `docs/adr/` registram decisões que este comando não deve re-litigar.

## Processo

### 1. Explore

**Delimite o escopo antes de varrer: YAGNI.** Aprofundar um module se paga tornando futuras mudanças nele mais fáceis, então dê peso extra às partes da codebase que mudaram recentemente. Decida *onde* olhar antes de olhar:

- Se o usuário nomeou uma direção (um module, um subsistema, um ponto de dor), pegue-a, e pule a inferência abaixo.
- Caso contrário, volte uma boa extensão no histórico de commits (`git log --oneline`) para encontrar os hot spots da codebase, os arquivos e áreas que vivem aparecendo, e deixe esses caminhos puxarem sua atenção primeiro. Se as mudanças estiverem espalhadas sem hot spot claro, alargue a rede.

Leia primeiro o glossário de domínio do projeto (`GLOSSARY.md`) e quaisquer ADRs na área que você está tocando.

Depois dispare um subagente com uma janela de contexto nova para percorrer a codebase. Não siga heurísticas rígidas; explore organicamente e note onde você sente fricção:

- Onde entender um conceito exige ricochetear entre muitos modules pequenos?
- Onde modules são **rasos (shallow)**, com uma interface quase tão complexa quanto a implementação?
- Onde funções puras foram extraídas só para testabilidade, mas os bugs reais se escondem na forma como são chamadas (sem **locality**)?
- Onde modules fortemente acoplados vazam através de suas seams?
- Quais partes da codebase não são testadas, ou são difíceis de testar pela interface atual?

Aplique o **teste de exclusão** a qualquer coisa que você suspeite ser rasa: excluí-la concentraria a complexidade, ou apenas a moveria? Um "sim, concentra" é o sinal que você procura.

### 2. Apresente candidatos como um relatório HTML

Escreva um arquivo HTML autocontido no diretório temporário do SO para que nada caia no repositório. Resolva o diretório temporário a partir de `$TMPDIR`, com fallback para `/tmp` (ou `%TEMP%` no Windows), e escreva em `<tmpdir>/architecture-review-<timestamp>.html` para que cada execução ganhe um arquivo novo. Abra-o para o usuário (`xdg-open <path>` no Linux, `open <path>` no macOS, `start <path>` no Windows) e diga-lhe o caminho absoluto.

O relatório usa **Tailwind via CDN** para layout e estilo, e **Mermaid via CDN** para diagramas onde um grafo/fluxo/sequência comunica a estrutura de forma confiável. Misture Mermaid com visuais CSS/SVG feitos à mão: use Mermaid quando relacionamentos tiverem forma de grafo (gráficos de chamada, dependências, sequências), e divs/SVG construídos à mão quando você quiser algo mais editorial (diagramas de massa, cortes transversais, animações de colapso). Cada candidato ganha uma **visualização antes/depois**. Seja visual.

Para cada candidato, renderize um card com:

- **Arquivos**: quais arquivos/modules estão envolvidos
- **Problema**: por que a arquitetura atual está causando fricção
- **Solução**: descrição em inglês simples do que mudaria
- **Benefícios**: explicados em termos de locality e leverage, e como os testes melhorariam
- **Diagrama Antes / Depois**: lado a lado, desenhado à medida, ilustrando a rasura (shallowness) e o aprofundamento
- **Força da recomendação**: uma de `Strong`, `Worth exploring`, `Speculative`, renderizada como um badge

Termine o relatório com uma seção **Recomendação principal (Top recommendation)**: qual candidato você atacaria primeiro e por quê.

**Use o vocabulário de GLOSSARY.md para o domínio, e o vocabulário da skill `codebase-design` para a arquitetura.** Se `GLOSSARY.md` define "Order", fale sobre "o módulo de intake de Order", não "o FooBarHandler", e não "o serviço de Order".

**Conflitos com ADR**: se um candidato contradisser um ADR existente, só o apresente quando a fricção for real o bastante para justificar revisitar o ADR. Marque-o claramente no card (ex.: um aviso em destaque: _"contradiz ADR-0007, mas vale reabrir porque..."_). Não liste todo refactor teórico que um ADR proíbe.

Veja [HTML-REPORT.md](HTML-REPORT.md) para o scaffold HTML completo, padrões de diagrama e orientação de estilo.

NÃO proponha interfaces ainda. Depois que o arquivo estiver escrito, pergunte ao usuário: "Qual destes você gostaria de explorar?"

### 3. Loop de grilling

Uma vez que o usuário escolha um candidato, chame a Skill tool duas vezes, para "grilling" e "domain-modeling". Percorra a árvore de decisões com ele: restrições, dependências, a forma do módulo aprofundado, o que fica atrás da seam, quais testes sobrevivem.

Efeitos colaterais acontecem inline à medida que as decisões cristalizam:

- **Nomear um módulo aprofundado a partir de um conceito que não está em `GLOSSARY.md`?** Adicione o termo a `GLOSSARY.md`. Crie o arquivo preguiçosamente se ele não existir.
- **Refinando um termo difuso durante a conversa?** Atualize `GLOSSARY.md` bem ali.
- **Usuário rejeita o candidato com um motivo estrutural?** Ofereça um ADR, enquadrado como: _"Quer que eu registre isso como um ADR para que futuras revisões de arquitetura não voltem a sugeri-lo?"_ Só ofereça quando o motivo realmente seria necessário a um futuro explorador para evitar re-sugerir a mesma coisa; pule motivos efêmeros ("não vale a pena agora") e autoevidentes.
- **Quer explorar interfaces alternativas para o módulo aprofundado?** Chame a Skill tool com "codebase-design" e use seu padrão de subagentes paralelos de design-it-twice.
