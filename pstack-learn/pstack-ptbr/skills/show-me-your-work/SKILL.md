---
name: show-me-your-work
description: "Mantenha uma trilha de decisão revisável para trabalho longo ou sem supervisão: um log TSV com uma linha por decisão (o quê, por quê, evidência, resultado). Local por padrão. Faça commit quando um revisor precisa da trilha para confiar no resultado. Use para /show-me-your-work, rodadas autônomas ou de várias fases, ou trabalho que uma pessoa revisa depois de se afastar."
disable-model-invocation: true
---

# Mostre o trabalho

Mantenha um log canônico.

## O formato

Um único arquivo TSV, uma linha por decisão. As células ficam numa linha só. Evidência é um ponteiro, não prosa.

Copie `references/decision-log-template.tsv` (a linha de cabeçalho) para começar um log limpo. Colunas:

- **ts.** Timestamp ISO8601.
- **phase.** A fase ou o fluxo de trabalho.
- **decision.** O que foi escolhido ou feito, uma linha.
- **why.** O motivo em palavras simples. Se um princípio conduziu, diga com clareza, não como uma tag de jargão.
- **evidence.** Um link ou caminho que prova: SHA de commit, número de PR, `file:line`, ou um caminho de artefato, trace ou screenshot. Nunca um parágrafo.
- **result.** O desfecho ou o estado do predicado: `tests green`, `reverted`, `pixel-diff 0`, `INCONCLUSIVE`, `open`.

Um exemplo, em palavras simples, para um revisor ler de relance.

```
ts	phase	decision	why	evidence	result
2026-05-24T09:02:00Z	frame	contou o trabalho primeiro, cerca de 100 componentes e umas 75 horas	queria saber o tamanho antes de começar uma rodada longa	commit 3a9f1c2	achou 5 coisas para resolver antes de começar
2026-05-24T09:40:00Z	harness	tirou screenshots da versão velha antes de mudar qualquer coisa	para comparar o velho com o novo e pegar qualquer mudança visual	scripts/snapshot.sh, baseline/	guardou 120 screenshots de referência
2026-05-24T11:15:00Z	widget	moveu os estilos do widget sem mudar a aparência	manter a mudança pequena e o resultado idêntico	commit 7c21e0a, pixel-diff 0	parece idêntico, testes passam
2026-05-24T12:30:00Z	widget	jogou fora o trabalho de um helper porque os screenshots estavam em branco	checou os arquivos reais em vez de confiar no resumo	worktree reset	reverted, apertou as instruções para a próxima vez
```

## Registrar uma linha

Escreva cada entrada do jeito que você contaria a um colega o que fez. Palavras simples, ações concretas, sem fala de IA nem jargão abstrato (a skill **unslop** se aplica ao texto do log também).

Use o helper `scripts/log.sh <logfile> <phase> <decision> <why> <evidence> <result>`. Ele carimba `ts`, escreve o cabeçalho no primeiro uso, tira tabs e quebras soltas, e prefixa qualquer célula que começa com `=`, `+`, `-` ou `@` com uma aspa simples. Um `printf` nu anexando uma linha também funciona, mas cuidado com esses mesmos bytes se as células vêm de texto gerado ou fornecido pela pessoa.

Registre pontos de decisão e checkpoints, não toda ação: um fork escolhido, uma unidade concluída com o resultado da verificação, um pivô ou revert com o gatilho, um bloqueio que apareceu, um portão consertado. Para rodadas em loop, uma linha por iteração. Pule o trivial e o autoevidente.

Uma rodada é uma conversa de agente, inclusive os turnos posteriores e qualquer resumo dela. Uma retomada, um agente substituto ou um chat novo começa uma rodada nova. Quando uma rodada acrescenta a um log que já tem linhas, a primeira linha dela tem phase `start`, e também a primeira linha dela depois da linha `start` de outra rodada. Então uma rodada que volta a um log num turno posterior primeiro lê as últimas linhas do log para ver se outra rodada escreveu desde então. Uma linha `start` nomeia o intervalo de `ts` das linhas anteriores que esta rodada não escreveu, e a evidência dela nomeia esta rodada, como o id do agente. Use phase `start` para nada mais.

## Onde vive

Por padrão o log é um artefato de trabalho, não commitado. Mantenha-o em `decisions.tsv` no diretório de trabalho, ou `.audit/<task-slug>.tsv` quando vários esforços rodam ao mesmo tempo, e deixe-o fora do git.

Faça commit só quando o trabalho é ambicioso o bastante para um revisor precisar da trilha para confiar no resultado.

## Regras

- Só acrescenta. Uma chamada errada ganha uma linha nova que a substitui. Nunca edite nem apague o histórico.
- Prefira evidência produzida por scripts commitados a peças únicas feitas à mão (a skill de princípio **encode-lessons-in-structure**).

## Audite o log contra o transcript

No fim da rodada, antes de devolver, cheque que o log disse a verdade. Leia o transcript desta rodada sob o diretório `agent-transcripts/` do workspace ativo (o system prompt nomeia o caminho). Não faça glob em `~/.cursor/projects/*/`. Isso lê chats privados sem relação. Caminhe as linhas desta rodada contra o que de fato aconteceu. Cada trecho delas começa numa das linhas `start` desta rodada, ou na primeira linha se esta rodada criou o log, e termina na próxima linha `start` de outra rodada:

- Cheque que toda linha mapeia a uma decisão ou ação real.
- Cheque que a evidência de cada linha resolve e mostra o que a linha afirma.
- Um fork, pivô ou abordagem abandonada que moldou o trabalho e não está no log é uma lacuna. Acrescente.

Corrija o log, não a história. A auditoria nunca edita nem remove uma linha, mesmo inventada. Quando uma linha não registra nem uma decisão real nem uma ação real, ou a afirmação ou a evidência está errada, acrescente uma linha que a substitui com o que de fato aconteceu e um ponteiro que resolve. Esta auditoria não checa linhas fora dos trechos desta rodada. Se o próprio trabalho desta rodada mostra que uma delas está errada, substitua como qualquer chamada errada.

## Review entre modelos da trilha

Antes de devolver, dispare um subagente no modelo de outro vendor que não o que fez o trabalho. Autorrevisão não substitui. O subagente lê a trilha de auditoria e o transcript da rodada, depois sinaliza o que a pessoa deve prestar atenção. Não é refazer o trabalho. É uma varredura do que está abaixo do ideal ou arriscado. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**.

- Decisões registradas com evidência fraca ou ausente.
- Passos de verificação pulados ou alegados sem prova no transcript.
- Escolhas que parecem arriscadas em retrospecto (prematuras, com escopo crescendo, encobrindo um sintoma).
- Lacunas que a pessoa perderia numa leitura casual.

Toda resposta de uma rodada que produziu uma trilha termina com uma seção "Atenção". Comece com o modelo do revisor na própria linha (`revisado por <model>`), depois liste cada sinal apontando para linhas ou momentos específicos. "Sem sinais" é um valor válido. O nome do modelo não é opcional.

## Revisar a trilha

Leia de cima para baixo, siga os ponteiros de evidência, confira por amostragem. O GitHub renderiza um TSV commitado como tabela. `column -s$'\t' -t decisions.tsv` renderiza num terminal.

## Compor esta skill

Outras skills roteiam a trilha de auditoria para cá em vez de inventar uma. Referencie pelo nome e deixe ela ser dona do formato. Não reafirme as colunas.
