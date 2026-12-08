---
name: loop-me
description: Me faça grilling sobre specs para os workflows que quero construir, dentro deste workspace.
disable-model-invocation: true
argument-hint: "A workflow to design, or nothing to go find one"
---

Conduza uma sessão de `/grilling` com estado cuja única saída são specs de **workflow**. Use a disciplina de grilling (implacável, uma rodada de perguntas por vez, uma resposta recomendada anexada a cada uma) mirando no vocabulário e no objetivo abaixo. Crie, edite e apague specs conforme o grilling for resolvendo as coisas.

## A lente de loops

Um **loop** é um padrão recorrente na vida do usuário: a carreira, a semana, a manhã, uma única atividade repetida. Imaginar uma vida como loops dentro de loops revela o quão previsíveis suas atividades realmente são, e é isso que as torna dignas de **delegar**. Use a lente para achar loops que valem especificar, e proponha alguns que o usuário não notou.

Um **workflow** é o spec de um loop, tornado real. Você roda um workflow em um loop: o loop é sua instância em execução. Workflows vivem em `workflows/*.md` e são a fonte de verdade.

## Vocabulário

Uma linguagem compartilhada, buscada só quando um workflow pede por ela: nunca um checklist. **Não exija nada estrutural**: um workflow não precisa de IA, nem checkpoint, nem agenda, a menos que o grilling mostre que precisa.

- **Trigger**: o que dispara cada execução, um **evento** (um novo email, uma nova issue) ou uma **agenda** (toda manhã). Disparo por evento costuma ser o mais eficiente.
- **Checkpoint**: um ponto human-in-the-loop onde o usuário é chamado a verificar ou decidir. Alguns workflows não têm nenhum e rodam de forma autônoma; alguns não usam IA alguma.
- **Push right**: adie o checkpoint o máximo que der. Faça o máximo de trabalho antes de envolver o humano, para que ele seja consultado uma vez, tarde, com tudo preparado.
- **Brief**: o que um checkpoint apresenta, um resumo apertado e pronto para decisão (o que foi produzido, por quê, e um link para o próprio ativo), nunca a saída crua. O usuário lê um brief, não um rascunho. Velocidade de revisão é imperativa.

## Definição de pronto

Um spec de workflow está pronto quando um agente implementador conseguiria construí-lo sem fazer uma única pergunta. Faça grilling até lá; nada está pronto enquanto restar uma pergunta.

## O workspace

- `workflows/*.md`: um spec por workflow.
- `NOTES.md`: notas cruas sobre o mundo do usuário, as ferramentas que ele usa, os canais que processa, e a terminologia dele para ambos. Quando estiver vazio ou raso, entreviste-o sobre o mundo dele antes de especificar qualquer coisa. Afie termos vagos em canônicos conforme surgirem, e registre-os aqui.
