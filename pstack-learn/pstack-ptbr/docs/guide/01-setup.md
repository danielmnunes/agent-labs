# Instale o pstack

Nesta página você instala o plugin, escolhe quais modelos o pstack usa, e roda a primeira tarefa. O setup é um comando mais uma conversa curta.

## Instale o plugin

Num chat do Cursor, rode:

```text
/add-plugin pstack
```

O Cursor confirma que o plugin está instalado.

No Claude Code, rode `/plugin marketplace add cursor/plugins`, depois `/plugin install pstack@cursor-plugins`. O Claude Code prefixa os comandos do plugin, então cada comando deste guia leva um prefixo `pstack:` ali, como `/pstack:setup-pstack`, que escreve a regra de modelo em `~/.claude/rules/pstack-models.md`. O [adaptador de Claude Code](../harness/claude-code.md) cobre as outras diferenças.

## Escolha os modelos

Rode:

```text
/setup-pstack
```

[`/setup-pstack`](../../skills/setup-pstack/SKILL.md) detecta os modelos a que você tem acesso, pede um orçamento de raciocínio, mostra cada papel (delegados de código, julgamento, os painéis de review) e pergunta o que você quer. Responda as perguntas. Ele escreve `~/.cursor/rules/pstack-models.mdc`, uma regra pequena que toda skill do pstack lê.

Os defaults são os mesmos do orçamento `large`. Código, prosa e julgamento rodam em Opus 5.5 com raciocínio `xhigh`, e os painéis de review e os workers de swarm rodam em `high`. Nenhum papel roda acima de `xhigh`. Fora de um painel de review, Fable 5.2 roda só quando você o nomeia para uma tarefa, ou depois que duas rodadas de Opus 5.5 do mesmo brief falham a checagem. `medium` baixa cada papel um nível e `small` baixa dois, e os dois gastam menos tokens.

Você só substitui o que importa para você. Um papel sem linha na regra mantém o default da skill. Para restaurar um default, apague a linha desse papel. Uma nova rodada de `/setup-pstack` mantém qualquer papel cujo modelo difere do default. Quando um default muda, uma regra escrita antes da mudança ainda fixa o default antigo até você rodar `/setup-pstack` de novo. Essa rodada substitui os defaults antigos que reconhece, diz quais, e mantém as suas outras escolhas. Para soltar um pin que ela não reconhece, apague a linha desse papel ou o arquivo primeiro.

Você pode estar se perguntando o que acontece se usar Auto. Defina um papel como `inherit-parent` ou `auto` e o pstack omite o campo `model` do subagente, então o subagente herda o modelo do chat pai. Os dois valores significam a mesma coisa, e nenhum dos dois é um slug de modelo. Para um papel de painel o valor é uma lista, e um subagente roda por entrada, então o tamanho da lista define o tamanho do painel. O setup também configura `swarm workers`, o modelo default de todo worker de `/swarm`, a menos que uma corrida nomeie um modelo para cada braço.

## Aceite as ofertas de verificação, ou não

No fim do setup, `/setup-pstack` procura um jeito de provar o comportamento do app no seu projeto, ou uma skill `verify-*` ou um harness que já exista. Se não acha nenhum dos dois, oferece uma vez gerar um com [`/create-verification-skill`](../../skills/create-verification-skill/SKILL.md).

Diga sim e ele escreve `.cursor/skills/verify-<app>/`, uma skill local ao projeto que ensina os agentes a dirigir o app do jeito que um usuário faz. Ele prova que a skill funciona uma vez antes de entregá-la. Diga não e o setup segue. Você pode rodar `/create-verification-skill` você mesmo quando quiser. [Verifique e entregue](./06-verify-and-ship.md#create-a-project-verification-skill) cobre isso a fundo.

Se você é novo no pstack, diga sim. Um agente que consegue checar o próprio trabalho continua até a checagem passar. Um agente que não consegue devolve cada resultado para você checar à mão. De tudo neste guia, a skill de verificação é o que mais se paga.

Depois o setup oferece uma vez gerar uma skill de verificação formal com [`/create-formal-verification-skill`](../../skills/create-formal-verification-skill/SKILL.md), a menos que o projeto já tenha uma. Testes checam os casos que alguém pensou em escrever. Uma skill de verificação formal checa uma propriedade chave do seu código, como "um job nunca roda duas vezes ao mesmo tempo", em todo caso dentro de um escopo declarado. Diga sim quando o código tem concorrência, retries, uma máquina de estados ou um parser, onde um bug é caro e os testes raramente alcançam o caso que quebra. Senão diga não, e rode depois se isso mudar. [Verifique e entregue](./06-verify-and-ship.md#prove-a-property-with-a-formal-verification-skill) cobre isso.

Depois do setup, comece um chat novo. A regra de modelo vale para sessões novas.

## Segure o custo

O pstack gasta tokens extras em subagentes e painéis de review. Esse é o preço do rigor. Para gastar menos:

- Rode `/setup-pstack` de novo e escolha um orçamento de raciocínio menor ou modelos mais baratos. Um modelo forte no chat principal com modelos mais baratos e rápidos nos papéis de código é uma boa divisão.
- Defina um papel como `auto` ou `inherit-parent` para ele rodar no próprio modelo do chat.
- Encurte a lista de um painel. Cada entrada roda um subagente.
- Guarde `/poteto-mode` para trabalho que precisa de rigor. Uma edição pequena e óbvia não precisa.

<a id="run-your-first-task"></a>

## Rode a primeira tarefa

Escolha algo real mas pequeno, e descreva do jeito que descreveria a um colega:

```text
/poteto-mode add a --json flag to this command. text output stays byte-identical. verify both.
```

Olhe a lista de tarefas. Os primeiros itens são os passos do playbook casado, copiados para dentro. Para este prompt, o playbook Feature.

Daqui você pode digitar acompanhamentos normais. Para manter `/poteto-mode` ligado o chat inteiro, escolha-o no menu `/` com Option+Enter (Mac) ou Alt+Enter (Windows) em vez de Enter. Isso faz dele um [Custom Mode](https://cursor.com/docs/skills#using-a-skill-as-a-custom-mode), que fica no contexto em todo turno até você sair. Custom Modes existem na Agents Window e na CLI. Enter simples prende a skill a uma mensagem, e ela esmaece conforme o chat segue.

Próximo: [Encaminhe o trabalho por `/poteto-mode`](./02-poteto-mode.md).
