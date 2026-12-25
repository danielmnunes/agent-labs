---
name: how
description: "Use para \"how does X work\", \"como X funciona\", walkthroughs de código antes de mudar algo, e perguntas de lugar, dono e camada (\"where should this live\", \"onde isto deve morar\", \"which package owns this\", \"qual pacote é dono disto\", \"is this the right layer\", \"esta é a camada certa\"). Explica a arquitetura do subsistema, o fluxo em runtime, modelos mentais de onboarding. Use why para a motivação."
disable-model-invocation: true
---

# Como

Explore a base de código para responder perguntas do tipo "como X funciona?".

Se o escopo for ambíguo, declare sua interpretação e explore. A pessoa pode redirecionar.

## 1. Explique

Dispare um subagente de Task com `subagent_type: generalPurpose` e `readonly: true` que explore e explique numa passada só. Dê a ele a pergunta da pessoa e este brief:

> Você está escrevendo uma explicação de arquitetura para um engenheiro sênior. Explore a base de código e escreva uma explicação que um engenheiro sênior sem familiaridade com esta área consiga ler e sair com um modelo mental sólido. A pessoa deve entender a arquitetura o bastante para começar a trabalhar nela com confiança. Você tem acesso somente leitura à base de código.

## 2. Apresente

Apresente a saída do subagente. Edições leves de clareza ou de contexto da conversa estão bem. Não reescreva de forma substancial.
