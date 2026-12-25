---
name: claude-handoff
description: "Passe a conversa atual para um agente de background novo, que assume o trabalho imediatamente."
argument-hint: "What will the next session be used for?"
disable-model-invocation: true
---

Escreva um resumo de handoff da conversa atual para que um agente novo possa continuar o trabalho. Salve-o no diretório temporário do sistema operacional do usuário e, em seguida, inicie um agente de background usando o resumo como prompt: `claude --bg --name "<descriptive name>" -- "$(cat <summary file>)"`. Passar o arquivo evita que o shell execute backticks ou expanda `$` no resumo. O agente começa no diretório de trabalho atual e retorna imediatamente; o usuário o gerencia com `claude agents`.

Sempre passe `-n`/`--name` com um nome descritivo (por exemplo, `--name "Fix login bug"`); ele define o nome de exibição mostrado na lista de jobs, no seletor de sessões e no título do terminal.

Inclua no resumo uma seção "suggested skills", indicando quais skills o próximo agente deve chamar pela Skill tool.

Não duplique conteúdo já registrado em outros artefatos (specs, planos, ADRs, issues, commits, diffs). Referencie-os por caminho ou URL em vez disso.

Redija qualquer informação sensível, como chaves de API, senhas ou dados pessoais identificáveis, já que o resumo se torna o prompt do agente.

Se o usuário passou argumentos, trate-os como uma descrição do foco da próxima sessão e adapte o resumo a eles.
