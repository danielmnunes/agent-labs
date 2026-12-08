---
name: principle-subtract-before-you-add
description: "Aplique ao sequenciar uma adição, um refactor ou uma reescrita. Remova primeiro código morto, validadores redundantes e referências stub, e depois construa sobre a base mais simples."
disable-model-invocation: true
---

# Subtraia antes de adicionar

Ao evoluir um sistema, remova complexidade primeiro, depois construa. O padrão é subtrair.

Faça da simplificação um investimento contínuo. Deixe o desenho um pouco mais simples e mais capaz, atrás da mesma superfície ou de uma menor do que a que você encontrou.

- Sequencie a remoção antes da construção
- Corte antes de polir (chegue ao mínimo antes de investir em qualidade)
- Desenhe para o uso observado, não para casos de borda especulativos
- Sem validadores, parsers ou guardas especulativos além do que a spec exige
- Simplifique prompts (remova instruções redundantes, templates excessivos)
- Quando uma referência não tem conteúdo novo, apague-a em vez de deixar um stub
