---
name: to-spec
description: "Transforme a conversa atual em uma spec e publique-a no issue tracker do projeto: sem entrevista, apenas síntese do que você já discutiu."
disable-model-invocation: true
---

Esta skill pega o contexto da conversa atual e o entendimento da codebase e produz uma spec. NÃO entreviste o usuário; apenas sintetize o que você já sabe.

O issue tracker e o vocabulário de labels de triage devem ter sido fornecidos a você. Se não foram, diga ao usuário para executar `/setup-matt-pocock-skills`.

## Processo

1. Explore o repositório para entender o estado atual da codebase, se você ainda não o fez. Use o vocabulário do glossário de domínio do projeto em toda a spec, e respeite quaisquer ADRs na área que você está tocando.

2. Esboce as seams nas quais você vai testar a feature. Seams existentes devem ser preferidas a novas. Use a seam mais alta possível. Se novas seams forem necessárias, proponha-as no ponto mais alto que você puder. Quanto menos seams na codebase, melhor - o número ideal é um.

Confira com o usuário se essas seams correspondem às suas expectativas.

3. Escreva a spec usando o template abaixo, depois publique-a no issue tracker do projeto. Aplique a label de triage `ready-for-agent` - sem necessidade de triage adicional.

<spec-template>

## Declaração do problema

O problema que o usuário está enfrentando, da perspectiva do usuário.

## Solução

A solução para o problema, da perspectiva do usuário.

## Histórias de usuário

Uma lista LONGA e numerada de histórias de usuário. Cada história de usuário deve estar no formato de:

1. Como um <ator>, eu quero um <feature>, para que <benefício>

<user-story-example>
1. Como um cliente de banco móvel, eu quero ver o saldo das minhas contas, para que eu possa tomar decisões melhor informadas sobre meus gastos
</user-story-example>

Esta lista de histórias de usuário deve ser extremamente extensa e cobrir todos os aspectos da feature.

## Decisões de implementação

Uma lista das decisões de implementação que foram tomadas. Isso pode incluir:

- Os modules que serão construídos/modificados
- As interfaces desses modules que serão modificadas
- Esclarecimentos técnicos do developer
- Decisões arquiteturais
- Mudanças de schema
- Contratos de API
- Interações específicas

NÃO inclua caminhos de arquivo específicos ou snippets de código. Eles podem ficar desatualizados muito rapidamente.

Exceção: se um protótipo produziu um snippet que codifica uma decisão com mais precisão do que a prosa consegue (máquina de estado, reducer, schema, formato de tipo), inclua-o inline dentro da decisão relevante e note brevemente que ele veio de um protótipo. Recorte para as partes ricas em decisão, não uma demonstração funcionando, apenas os trechos importantes.

## Decisões de teste

Uma lista das decisões de teste que foram tomadas. Inclua:

- Uma descrição do que torna um teste bom (teste apenas comportamento externo, não detalhes de implementação)
- Quais modules serão testados
- Prior art para os testes (isto é, tipos semelhantes de testes na codebase)

## Fora de escopo

Uma descrição das coisas que estão fora de escopo para esta spec.

## Notas adicionais

Quaisquer notas adicionais sobre a feature.

</spec-template>
