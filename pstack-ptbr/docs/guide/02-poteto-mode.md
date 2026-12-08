# Encaminhe o trabalho por `/poteto-mode`

`/poteto-mode` é a porta da frente. Você dá um objetivo, ele casa um de vinte e dois playbooks, copia os passos desse playbook para a lista de tarefas, e chama as outras skills conforme os passos precisam. Nesta página você aprende como é um bom prompt, e quão pouco dele você de fato precisa.

![Uma despachante puxa a alavanca para encaminhar robôs em vagonetes sobre trilhos rumo a portões acesos, sob um painel de partida /poteto-mode que lista BUG FIX, FEATURE e INVESTIGATION.](./images/router.jpg)

## O que acontece com o prompt

```mermaid
flowchart TD
    A[Seu prompt] --> B[poteto-mode]
    B --> C[Lê a seção Princípios]
    C --> D{Casa a tarefa}
    D -->|Pergunta só de leitura| E[Investigation]
    D -->|Defeito| F[Bug fix]
    D -->|Comportamento novo| G[Feature]
    D -->|Só estrutura| H[Refactoring]
    D -->|Lentidão medida| I[Perf issue]
    D -->|Trabalho grande ou sem casamento| J[figure-it-out]
    E --> K[Verifica e reporta]
    F --> K
    G --> K
    H --> K
    I --> K
    J --> K
```

O diagrama mostra as rotas comuns. Também há playbooks para hillclimb de uma métrica, diagnóstico de sintomas em runtime e de traces capturados, protótipos, paridade visual, autoria e avaliação de skills, rodadas autônomas, abrir um PR, acompanhar um PR ou uma stack até pronto para merge, pousar uma stack verificada, rodar uma fila de PRs ou uma stack no piloto automático, retomar uma sessão, pausar com segurança, planos em várias fases, e limpeza de worktree. O [diretório de playbooks](../../skills/poteto-mode/playbooks/) tem o conjunto completo.

## Diga o objetivo, não o cerimonial

Você não escreve uma spec. Você diz o que está errado ou o que quer, mais qualquer coisa que já saiba e que economize tempo do agente:

```text
/poteto-mode users get two notifications after a retry. repro first, then fix and verify.
```

Esse é um prompt de Bug fix. "repro first" é uma restrição real, não educação, e o playbook a honra. Veja a lista de tarefas encher com os passos de Bug fix.

<a id="what-goes-in-a-prompt"></a>

## O que entra num prompt

Um prompt útil carrega até cinco coisas, e cada uma cabe numa frase:

- **O objetivo.** Diga o que está errado, ou o que você quer.
- **A checagem de pronto.** Ela precisa poder passar ou falhar. "Melhore" e "trabalhe nisso por uma hora" não são checagens.
- **A prova que você quer ver.** Peça a saída real do comando, um vídeo do fluxo, o valor armazenado, ou um número de antes e depois.
- **O que você já sabe.** Um sintoma, um passo de repro, uma linha de log ou um link economiza uma busca do agente.
- **As restrições reais.** "repro first", "don't change any code yet", "zero behavior change" e "let me review before proceeding" mudam cada um o que o agente faz.

Aqui vai um prompt com os cinco:

```text
/poteto-mode the csv export drops its last row since yesterday's deploy. failing job id is 4812. repro first, then fix. done means the 60k-row fixture exports every row. show me the row counts before and after.
```

Duas coisas valem a pena deixar de fora:

- **O como.** Diga o que alcançar, e deixe espaço para o agente achar um caminho melhor do que o que você escolheria. O mesmo vale para uma lista de skills, coberta na armadilha abaixo.
- **A sua teoria da causa, no começo.** Um palpite declarado estreita a busca para onde você apontou. Deixe o agente reafirmar o problema antes de você contar o palpite.

Para um relato ruidoso, como uma thread longa ou um bug vago, faça a reafirmação o primeiro passo:

```text
/poteto-mode read this thread. restate the underlying issue in your own words, in plain english. don't change any code yet.
```

Uma leitura errada aparece na reafirmação, antes de existir qualquer código. Corrija ali, e custa uma mensagem em vez de uma correção errada. Para a reafirmação sozinha, sem playbook, rode [`/in-your-own-words`](../../skills/in-your-own-words/SKILL.md). Ele reafirma o que o agente acha que são os seus objetivos e qual problema você está tentando resolver.

Quando não tiver certeza se um prompt está mirado certo, rode [`/sharpen`](../../skills/sharpen/SKILL.md) nele antes de enviar:

```text
/sharpen write a migration guide for the v2 config format.
```

O agente diz o que um profissional de topo faria que você não pediu, a matéria-prima mais crua de onde começaria, os métodos e as ferramentas que usaria, e o que, além de você ou do agente, mostraria que o resultado está certo. Depois reescreve o seu prompt para pedir exatamente isso, mais fundo mas não maior. A reescrita pede ao agente que prototipe qualquer escolha que um experimento possa assentar e que recomende uma opção a partir do que observou, e deixa escolhas de produto e de preferência com você. Ela não faz a tarefa. Leia a reescrita, depois envie, por exemplo com `/poteto-mode`.

Quando você não consegue nomear o que busca, rode [`/reframe`](../../skills/reframe/SKILL.md) na sua própria descrição e nos arquivos primeiro:

```text
/reframe the settings page saves some fields right away and others only on submit, and people lose edits.
```

O agente dá 8 a 12 termos de especialista, ordenados por quanto cada um mudaria o que você constrói. Cada um vem com a parte da sua descrição que ele nomeia, um projeto real que o usa, com o link checado, e o que ele deixa você pedir a um agente. Também empresta termos de 2 ou 3 campos vizinhos que resolveram o mesmo problema com outros nomes, e diz onde cada analogia quebra. Depois reescreve a sua descrição com as palavras novas. Envie a reescrita, ou rode `/sharpen` nela.

## Continue curto

Quando a conversa já carrega o contexto, o prompt encolhe até quase nada. Todos estes bastam:

```text
/poteto-mode do it
```

```text
continue
```

```text
keep going until done
```

Curto funciona porque o playbook segura a estrutura, e um Custom Mode mantém `/poteto-mode` no contexto em todo turno. [Instale o pstack](./01-setup.md#run-your-first-task) mostra como começar um. As suas palavras carregam a intenção, e a skill carrega o rigor.

## Troque de tarefa com "new task"

Um chat longo acumula contexto da tarefa anterior. Quando mudar de assunto, diga:

```text
/poteto-mode new task. figure out why the cache entry survives logout. don't change any code yet.
```

"new task" diz a `/poteto-mode` para casar de novo em vez de continuar o playbook anterior. "don't change any code yet" prende este ao Investigation. Sem essas duas frases, um modo no meio de Feature tende a tratar a sua pergunta como o próximo passo de feature.

## Dê ao trabalho paralelo a própria máquina

Se você roda vários agentes contra um repositório num computador só, eles vão brigar pela árvore de trabalho, pelas portas e pela saída do build. O isolamento mais limpo é um [subagente na nuvem](https://cursor.com/docs/subagents#cloud-subagents). Cada um ganha a própria VM e a própria branch, então pode instalar dependências, rodar o app e gravar vídeo do resultado sem tocar na sua máquina. Digite `/in-cloud` antes da tarefa, ou peça ao chat pai para entregar o trabalho a subagentes na nuvem.

Quando o trabalho tem que ficar local, peça um worktree na frente:

```text
/poteto-mode new task. branch off <base> in a fresh worktree, then port the parser change there.
```

Cada tarefa na própria branch e no próprio worktree significa que nenhum agente pisa nos arquivos de outro. Worktrees custam disco e recursos da máquina, então um laptop roda só um punhado de cada vez. O [playbook Opening a PR](../../skills/poteto-mode/playbooks/opening-a-pr.md) já trabalha a partir de um worktree para mudanças de código, então na maior parte você só diz isto quando uma base ou um lugar específico importa.

Worktrees se acumulam. Quando o disco apertar, peça:

```text
/poteto-mode what's eating my disk? prune the worktrees that are safe to prune.
```

O [playbook Worktree cleanup](../../skills/poteto-mode/playbooks/worktree-cleanup.md) classifica cada worktree pelo estado de merge, pelo trabalho não commitado, e por quais chats ainda o tocam. Ele apaga só o que essa evidência libera e pausa para a sua decisão em qualquer coisa que segure trabalho não commitado.

## Deixe rodando

Quando se afastar, diga o que pronto significa e vá:

```text
/poteto-mode im stepping away. keep going until the migration check reports zero old callers. log your decisions.
```

Trabalho que você vai revisar depois passa por [`/figure-it-out`](../../skills/figure-it-out/SKILL.md), que desenha as fases da rodada e mantém um log de decisão de [`/show-me-your-work`](../../skills/show-me-your-work/SKILL.md). [Rode trabalho enquanto dorme](./07-overnight.md) cobre o contrato completo da noite.

**Armadilha:** não enumere skills no prompt ("use /architect, then /arena, then /interrogate..."). O playbook já as sequencia, e uma sequência escrita à mão em geral reordena ou derruba passos que o playbook teria mantido. Nomeie uma skill só quando quiser substituir uma escolha específica.

Leia o próprio [`poteto-mode`](../../skills/poteto-mode/SKILL.md) para as regras completas de roteamento.

Próximo: [Entenda o código](./03-understand.md).
