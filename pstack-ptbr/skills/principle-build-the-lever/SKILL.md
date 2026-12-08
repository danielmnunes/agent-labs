---
name: principle-build-the-lever
description: "Aplique a qualquer trabalho não trivial, e também ao trabalho em massa: edições, migrações, análises, checagens. Construa a ferramenta que faz ou prova o trabalho (codemod, script, gerador, ou uma skill que seus subagentes seguem) em vez de fazer à mão. A ferramenta é o artefato que um revisor consegue rodar de novo."
disable-model-invocation: true
---

# Construa a alavanca

Quando o trabalho não é trivial, construa a ferramenta que o faz (um codemod, script, gerador ou checagem reexecutável) em vez de fazê-lo à mão. A barra é a trivialidade, não a repetição. Pule a ferramenta só para um par de edições óbvias.

- Faça a primeira unidade à mão, depois construa a ferramenta e prove-a rodando de novo nessa unidade. Deixe seguro rodar de novo.
- Uma ferramenta determinística ganha de um fan-out. Quando espalhar o trabalho, escreva a receita, o contrato de verificação e as cercas como uma skill que os delegados leem e não podem editar.
- Aplicar isto produz um arquivo. Nenhum script, codemod, gerador ou skill de delegado no diff significa que você não aplicou. Faça o commit quando o trabalho sobreviver à sessão.
- Construa o menor script que faz ou prova o trabalho, nunca um framework.
