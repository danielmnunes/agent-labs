---
name: handoff
description: "Compacte a conversa atual em um documento de handoff para outro agente continuar o trabalho."
argument-hint: "What will the next session be used for?"
disable-model-invocation: true
---

Escreva um documento de handoff que resuma a conversa atual para que um agente novo possa continuar o trabalho. Salve-o no diretório temporário do sistema operacional do usuário (`$TMPDIR`, senão `/tmp`; `%TEMP%` no Windows) - não no workspace atual.

Comece o documento com a data e a hora em que o escreveu e diga ao próximo agente que todas as afirmações eram verdadeiras naquele momento, mas podem ter mudado: verifique qualquer estado (branches, PRs, issues) antes de agir com base nele.

Inclua no documento uma seção "suggested skills", indicando quais skills o próximo agente deve chamar pela Skill tool.

Não duplique conteúdo já registrado em outros artefatos (specs, planos, ADRs, issues, commits, diffs). Referencie-os por caminho ou URL em vez disso.

Redija qualquer informação sensível, como chaves de API, senhas ou dados pessoais identificáveis.

Se o usuário passou argumentos, trate-os como uma descrição do foco da próxima sessão e adapte o documento a eles.
