---
name: principle-foundational-thinking
description: "Aplique antes de escrever lógica: ao escolher tipos centrais e estruturas de dados, ao sequenciar trabalho de esqueleto versus funcionalidade, ao perguntar o que atores concorrentes compartilham. Acerte as estruturas de dados para o código seguinte ficar óbvio."
disable-model-invocation: true
---

# Pensamento fundacional

Acerte a forma dos dados antes de escrever a lógica. Defina os tipos centrais cedo, rastreie cada padrão de acesso e escolha estruturas que combinem com os caminhos dominantes. Aplique DRY à estrutura, não a cada linha.

Antes de compartilhar estado entre atores, pergunte o que acontece se outro ator o modificar ao mesmo tempo. Se a resposta for outra que "nada", isole.

O esqueleto primeiro. O que ajuda toda fase seguinte (CI, testes, tipos compartilhados) vem primeiro, depois de remover código morto. Mantenha os commits pequenos e de um só propósito.
