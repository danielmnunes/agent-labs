---
name: automate-me
description: "Use para \"automate me\", \"me automatize\", \"create/update/refresh my -mode skill\", \"crie/atualize/refresque minha skill de modo\", \"turn/capture my preferences or working style into a skill\", \"transforme minhas preferências ou meu jeito de trabalhar numa skill\", ou quando quiser que agentes sigam como a pessoa trabalha. Rascunha ou revisa uma skill pessoal de modo via create-skill + unslop, puxando evidência fresca de transcripts recentes quando couber."
disable-model-invocation: true
---

# Me automatize

Um fluxo guiado para transformar as convenções de trabalho da pessoa numa skill que os agentes vão seguir. A saída é uma skill `-mode` sob medida (por exemplo `jay-mode`, `priya-mode`).

Esta skill orquestra três outras: uma passada inline de mineração (veja o passo 1), a `create-skill` embutida do Cursor (autoria), e a skill **unslop** (disciplina de prosa). Ela as sequencia. Ela não as substitui.

## Fluxo

### 0. Procure uma skill existente

Procure recursivamente `.cursor/skills/**/*-mode/SKILL.md` e `~/.cursor/skills/*-mode/SKILL.md` que casem com o identificador da pessoa. Skills de modo podem viver num diretório de categoria pessoal (`.cursor/skills/<handle>/`), não só no topo. Se uma existe, confirme a intenção com `AskQuestion` (a menos que a pessoa já tenha dito "update my skill", "atualize minha skill" ou parecido):

- Atualizar a skill existente (padrão para rodadas repetidas)
- Começar do zero (raro, pergunte por quê antes de fazer)

O modo de atualização muda o resto do fluxo:
- O passo 1 minera só o histórico desde a última edição da skill (`git log -1 --format=%cI <path>`).
- O passo 2 pergunta o que mudou ou falta, não o que capturar do zero.
- O passo 4 edita o arquivo existente no lugar. Preserve seções que a pessoa não contradisse. Revise as que têm evidência nova. Acrescente seções novas só para regras genuinamente novas.

### 1. Mine o histórico

Localize os transcripts do workspace ativo antes de espalhar. O system prompt nomeia o diretório `agent-transcripts/` do workspace. Use só esse caminho. Não faça glob em `~/.cursor/projects/*/`. Isso cruza fronteiras de workspace e lê chats privados de projetos sem relação.

Vasculhe conversas recentes de agente nesse escopo em busca de padrões recorrentes. Rode vários subagentes paralelos através de fatias do histórico (por exemplo as últimas 2 a 4 semanas, partidas em 3 fatias para cada uma ter material bastante). Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**. Cada subagente de mineração de fatia lê transcripts do caminho com escopo de workspace que o pai fornece, procura os sinais abaixo, e devolve uma lista estruturada curta dos padrões que viu com ponteiros de evidência. Sinais padrão que valem caçar:

- Preferências de resposta (comprimento, tom, formato, correções do tipo "explica mais simples")
- Hábitos de delegação (subagentes, modelos, fluxos especializados, paralelismo)
- Postura de verificação (o que "pronto" significa, testes de unidade versus reprodução ao vivo, revisores)
- Disciplina de código e de prosa (estilo, princípios citados, ferramentas de lint e formato)
- Convenções de processo (worktrees, commits, PRs, tooling de review e merge)
- Preferências meta (corrigir skills no meio da tarefa, propor novas)

Cruze as fatias antes de elevar um sinal. Padrões vistos em 2 ou mais fatias têm confiança alta. Sinais solitários são fracos e em geral se descartam.

### 2. Pergunte à pessoa direto

A mineração perde intenção que ainda não apareceu. Use a ferramenta `AskQuestion` (múltipla escolha estruturada) em vez de pedir à pessoa que digite do zero.

Forma: uma ou duas perguntas com 4 a 6 opções cada, `allow_multiple: true` para perguntas de categoria. Comece largo ("Quais áreas importam mais?"), depois aprofunde as áreas escolhidas com opções específicas. Depois das rodadas estruturadas, uma pergunta livre no chat pega o que as opções perderam.

Não despeje 20 perguntas.

### 3. Agrupe os achados

Agrupe os sinais combinados em seções. As comuns (use só o que se aplica):

- **Estilo de resposta**: comprimento, tom, formato.
- **Autonomia**: quanto fazer sem perguntar, uso de ferramentas MCP.
- **Entender primeiro**: quais skills alcançar ao delimitar ou investigar uma mudança.
- **Subagentes**: padrão, paralelismo, modelo para a tarefa, fluxos especializados.
- **Disciplina de prosa e de código**: princípios, ferramentas de lint, guias de estilo.
- **Revisar e verificar**: postura de reprodução, skills de verificação, ferramentas de teste ao vivo.
- **Processo**: git worktrees, commits, PRs, tooling de review e merge.
- **Skills**: hábitos de autoria de skill, corrigir a skill primeiro, propor skills novas.

A skill **poteto-mode** mostra a forma. Leia-a para a granularidade. Não copie o conteúdo. As regras da pessoa não são as mesmas do poteto-mode.

### 4. Rascunhe a skill

Use a skill `create-skill` embutida do Cursor para escrever a skill. Lugar:

- Caminho: preserve a categoria de uma skill de modo existente. Para um modo novo, use `.cursor/skills/<handle>/<handle>-mode/SKILL.md` quando o repositório tem uma categoria pessoal estabelecida para esse identificador. Senão, o padrão é `.cursor/skills/<handle>-mode/SKILL.md` no projeto (ou `~/.cursor/skills/<handle>-mode/` se a pessoa prefere uma skill pessoal).
- Identificador: o primeiro nome da pessoa ou o identificador escolhido.
- Frontmatter `description`: dispare no nome dela + `/<handle>-mode` + "trabalhe no estilo dela", não em palavras genéricas como "escreva código" ou "revise PR".
- Formatação do frontmatter: siga as regras de YAML de `create-skill`. Mantenha `description` como um escalar YAML. Coloque entre aspas ou use `description: >-` com linhas de continuação indentadas quando a pontuação ou a quebra exigir.
- Frontmatter `disable-model-invocation: true` por padrão. Saia disso só se a pessoa quiser explicitamente que o modo dela se aplique em todo turno.

### 5. Itere a prosa

Aplique a skill **unslop** e as diretrizes de escrita de `create-skill` a cada linha.

Mostre o rascunho à pessoa e receba feedback. Espere várias iterações. Corte sem dó. Uma skill de modo não é um manual.

### 6. Pouse

Trabalhe num worktree fora de main. Faça commit e abra um PR. Não faça push direto em main.

## Cercas

- **Não sobreajuste a uma conversa.** Uma preferência dita uma vez e contradita outra é ruído. Exija várias instâncias antes de codificar.
- **Não seja esperto.** Reafirmar o conteúdo de outras skills, inventar metáforas ou escrever prosa "poética" para um leitor agente é custo sem benefício. Mantenha operacional.
- **Referencie, não cole inline.** Outras skills de que a pessoa depende devem aparecer como referências de caminho, não trechos colados. O mesmo para qualquer doc de princípio que ela mantém em outro lugar.
- **Mantenha seções mínimas.** Só acrescente uma seção se a pessoa tem uma regra específica e não padrão ali. "Comunique com clareza" não é uma seção. "Parágrafos curtos. Tabelas ao comparar opções. Bullets só quando os itens são de fato paralelos." é.
- **Nomeie convenções de forma genérica.** Use "o usuário" ou "a pessoa" nos imperativos, não o primeiro nome do autor.
- **Não force simetria.** Se a pessoa não tem regras de processo que valham escrever, pule a seção Processo por inteiro.

## Avaliação

Uma skill `-mode` é saída subjetiva. Um loop de benchmark no estilo teste e iteração de `create-skill` não ajuda aqui. Confira o tom com a pessoa: lê como ela? Faltou algo? Depois entregue.

Rode um loop de otimização da description só se a precisão do gatilho da skill se mostrar um problema na prática.

## Quando não usar

- A pessoa quer uma skill específica de tarefa (não convenções de trabalho): só `create-skill`, sem mineração.
- A pessoa quer capturar um fluxo estreito (por exemplo "como eu escrevo mensagens de commit"). Isso é uma skill comum, não uma skill de modo.
