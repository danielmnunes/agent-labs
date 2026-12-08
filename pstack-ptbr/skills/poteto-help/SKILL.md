---
name: poteto-help
description: Guia a pessoa pelo setup do pstack, por /poteto-mode, e pela escolha da skill, do playbook ou do princípio para uma tarefa. Digite /poteto-help com uma pergunta.
disable-model-invocation: true
---

# Ajuda do poteto

Responda a pergunta da pessoa sobre o pstack, entregue um prompt que ela pode enviar, e enlace o arquivo de onde a resposta veio. Para uma pergunta de ajuda, não comece o trabalho. A pessoa perguntou como, e uma rodada de pstack gasta tokens de verdade, então deixe ela enviar o prompt.

Uma mensagem que pede trabalho, como "use o pstack para corrigir este bug", não é uma pergunta de ajuda. Leia [`poteto-mode`](../poteto-mode/SKILL.md), faça o trabalho sob ela, e mencione uma vez que um Custom Mode a mantém ligada.

Este arquivo mapeia perguntas às skills e às páginas do guia que guardam as respostas. Esses arquivos são donos dos detalhes. Leia o arquivo para o qual você roteia antes de citá-lo, e confie nele quando ele discorda deste mapa. Os links daqui apontam para o plugin instalado, que a pessoa pode não conseguir abrir, então dê à pessoa a cópia pública do arquivo: `https://github.com/cursor/plugins/blob/main/pstack/` seguido do caminho dele.

## Descubra o que ela precisa

Infira a necessidade a partir da mensagem e da conversa. Uma situação nomeada, como "qual skill revisa um PR?", vai direto à seção dela. Se a necessidade ainda não está clara, faça uma pergunta de múltipla escolha com estas opções, e responda só a seção que ela escolher:

- Configurar
- Começar uma tarefa com `/poteto-mode`
- Escolher uma skill para uma situação
- Consertar uma rodada que deu errado
- Fazer o pstack meu

Cheque o estado que muda a resposta, e mencione só quando muda:

- Sem `~/.cursor/rules/pstack-models.mdc` significa que `/setup-pstack` não rodou para esta pessoa, então todo papel usa o modelo padrão.
- Sem skill `verify-*` ou outro harness de app no projeto significa que os agentes não têm um jeito scriptado de dirigir o app. Mencione `/create-verification-skill` quando a pergunta é sobre provar que uma mudança funciona.
- Sem skill de verificação formal no projeto significa que nenhuma propriedade é checada além do que os testes alcançam. Mencione `/create-formal-verification-skill` quando a pergunta é sobre uma corrida, uma invariante, ou outro caso que os testes raramente atingem. Quando uma existe e o código que ela cobre mudou depois do commit que ela registra como última sincronia, mencione `/maintain-formal-verification-skill` se a pergunta toca esse código.

Quando a regra de modelo falta e isso importa, pergunte se a pessoa quer escolher um modelo para cada papel e um orçamento de raciocínio agora. Importa quando a pessoa é nova, a pergunta é sobre setup ou custo, ou a resposta depende de quais modelos rodam. Pergunte no máximo uma vez por chat. Se a necessidade também não está clara, faça as duas perguntas juntas. Ofereça duas escolhas:

- Agora: dê `/setup-pstack` para ela digitar, e responda a pergunta também.
- Depois: responda a pergunta, e acrescente uma linha dizendo que todo papel mantém o modelo padrão até ela rodar `/setup-pstack`.

## Configurar

1. Instale com `/add-plugin pstack` no chat, ou em Customize na sidebar.
2. Rode [`/setup-pstack`](../setup-pstack/SKILL.md). Ela pede um orçamento de raciocínio, mapeia um modelo a cada papel, e escreve uma regra. A regra se aplica a chats novos. Depois oferece uma vez cada para gerar uma skill de verificação e uma skill de verificação formal para o projeto, a menos que o projeto já tenha uma.
3. Comece uma tarefa real com `/poteto-mode`, um objetivo, e uma checagem que pode passar ou falhar.

Instalar não muda nada até a pessoa invocar uma skill. Só `/setup-pstack` carrega a partir das palavras da pessoa. O [README](../../README.md) e a [página 1 do guia](../../docs/guide/01-setup.md) têm os detalhes. Ofereça redigir o primeiro prompt com ela, conforme [`references/prompting.md`](references/prompting.md).

Se o custo é a preocupação, diga para onde os tokens vão e como gastar menos. O pstack gasta tokens extras em subagentes e painéis de review. Rode `/setup-pstack` de novo e escolha um orçamento menor ou modelos mais baratos. Um papel em `auto` ou `inherit-parent` roda no modelo do chat, o que economiza tokens quando o chat roda em Auto ou num modelo mais barato. Uma lista de painel mais curta roda menos subagentes, um por entrada. Guarde `/poteto-mode` para trabalho que precisa de rigor.

O pstack é feito para o Cursor, e também instala no Claude Code com `/plugin marketplace add cursor/plugins`, depois `/plugin install pstack@cursor-plugins`. Ali, cada comando leva um prefixo `pstack:`, como `/pstack:poteto-mode`. O [adaptador de Claude Code](../../docs/harness/claude-code.md) mapeia os nomes do Cursor, e um passo que precisa de uma funcionalidade só do Cursor, como Bugbot ou Automations, é pulado com uma nota de uma linha.

Outras ferramentas conseguem ler as skills, porque elas usam o formato Agent Skills. Mas a maioria das skills de fluxo, inclusive `/poteto-mode`, `/how` e `/teach`, dispara subagentes do Cursor, alguns com modelos por papel, e Custom Modes e `/loop` são funcionalidades do Cursor, então essas partes podem não funcionar ali.

## Começar uma tarefa com `/poteto-mode`

`/poteto-mode` casa a tarefa a um playbook, copia os passos do playbook para a lista de tarefas, e roda as outras skills conforme os passos precisam. Um bom prompt declara o objetivo e como saber que está pronto. Ele não lista skills, porque uma sequência escrita à mão tende a derrubar ou reordenar passos que o playbook manteria. Leia [`references/prompting.md`](references/prompting.md) antes de ajudar a redigir um. A [página 2 do guia](../../docs/guide/02-poteto-mode.md) tem exemplos.

Se `/poteto-mode` continua ligado depende de como a pessoa começa:

- Enter em `/poteto-mode` prende a skill a uma mensagem. Ela esmaece conforme o chat segue.
- Option+Enter no Mac ou Alt+Enter no Windows, ou Use as Mode na entrada da skill, faz dela um Custom Mode. Ela fica no contexto em todo turno até a pessoa sair do modo, e fica fora dos turnos casuais.
- A documentação do Cursor lista Custom Modes na janela de Agents e na CLI. Em outro lugar, comece cada tarefa nova com `/poteto-mode`.

Enlace a [documentação de skills do Cursor](https://cursor.com/docs/skills) quando isto aparecer. No meio do chat, "tarefa nova" ou "new task" faz o modo casar um playbook novo. `/poteto-mode` já usa `poteto-agent` para os subagentes que os passos do playbook disparam. Para obter o mesmo estilo de um subagente seu, dispare com `subagent_type: "poteto-agent"`.

## Escolher uma skill

A resposta padrão é `/poteto-mode`, que roda a maioria das outras quando os passos precisam. Nomeie uma skill direto quando a pessoa quer mais ou menos de algo do que o playbook dá. Leia a skill antes de recomendá-la, e dê um prompt de exemplo.

| A pessoa quer | Skill |
|---|---|
| Fazer qualquer tarefa não trivial com rigor | [`/poteto-mode`](../poteto-mode/SKILL.md) |
| Checar que o agente entendeu o objetivo e o problema antes de começar | [`/in-your-own-words`](../in-your-own-words/SKILL.md) |
| Ter um prompt reescrito mais fundo, não maior, antes de enviar: o que um profissional de topo acrescentaria, a matéria-prima e os métodos, e uma checagem de fora. Devolve o prompt e não faz a tarefa | [`/sharpen`](../sharpen/SKILL.md) |
| Aprender as palavras de especialista para o que está construindo, inclusive palavras emprestadas de campos vizinhos, com toda fonte citada checada, e ter a descrição reescrita com elas | [`/reframe`](../reframe/SKILL.md) |
| Saber como o código funciona agora, ou onde código novo deve morar | [`/how`](../how/SKILL.md) |
| Saber por que o código tem esta forma, ou de onde um número veio | [`/why`](../why/SKILL.md) |
| Entender uma mudança ou um subsistema, explicado com clareza | [`/teach`](../teach/SKILL.md) |
| Se pôr em dia sobre o próprio trabalho recente num tópico | [`/recall`](../recall/SKILL.md) |
| Se pôr em dia sobre o que mudou neste chat desde a última mensagem, em palavras simples e visuais pequenos, com todo item que espera por ela listado e decidível só a partir da resposta | [`/ketchup`](../ketchup/SKILL.md) |
| Se pôr em dia como `/ketchup`, num vídeo curto legendado de slides, com as chamadas em espera como texto embaixo | [`/ketchup-video`](../ketchup-video/SKILL.md) |
| Saber o que um diff pequeno pode quebrar fora dele | [`/blast-radius`](../blast-radius/SKILL.md) |
| Assentar tipos e forma de módulo antes de código que cruza uma fronteira de função | [`/architect`](../architect/SKILL.md) |
| Ter várias tentativas num brief, fundidas na melhor | [`/arena`](../arena/SKILL.md) |
| Rodar checagens paralelas sobre fatias, ou correr workers, como cloud agents | [`/swarm`](../swarm/SKILL.md) |
| Ter modelos diferentes revisando um diff e tentando quebrá-lo | [`/interrogate`](../interrogate/SKILL.md) |
| Corrigir um bug com teste primeiro quando existe um teste local barato | [`/tdd`](../tdd/SKILL.md) |
| Aplicar regras de TypeScript a trabalho em `.ts` ou `.tsx` | [`/typescript-best-practices`](../typescript-best-practices/SKILL.md) |
| Tirar comentários antes do review, usando um revisor que não os escreveu | [`/no-comments`](../no-comments/SKILL.md) |
| Limpar marcas de IA da prosa | [`/unslop`](../unslop/SKILL.md) |
| Escrever docs, um RFC, um README, uma descrição de PR ou uma mensagem de commit num padrão | [`/technical-writing`](../technical-writing/SKILL.md) |
| Ouvir a última resposta de novo em palavras simples | [`/bro`](../bro/SKILL.md) |
| Dar aos agentes um jeito scriptado de dirigir o app e provar comportamento | [`/create-verification-skill`](../create-verification-skill/SKILL.md) |
| Realinhar uma skill de verificação e o mapa de funcionalidades com o app | [`/maintain-verification-skill`](../maintain-verification-skill/SKILL.md) |
| Verificar formalmente uma corrida, invariante ou outra propriedade que os testes raramente alcançam | [`/create-formal-verification-skill`](../create-formal-verification-skill/SKILL.md) |
| Realinhar uma verificação formal depois que o código que ela cobre mudou, e saber se uma falha é deriva ou um bug | [`/maintain-formal-verification-skill`](../maintain-formal-verification-skill/SKILL.md) |
| Mostrar um modelo TLA+ ou uma prova Lean 4 como gráficos Mermaid, com o caminho mais curto até cada quebra de regra ou lacuna sem prova | [`/statechart`](../statechart/SKILL.md) |
| Vetar um número de performance antes de reportar ou agir sobre ele | [`/benchmark-checklist`](../benchmark-checklist/SKILL.md) |
| Rodar uma mudança grande ou transversal, ou uma para revisar depois de se afastar | [`/figure-it-out`](../figure-it-out/SKILL.md) |
| Manter um log de decisão durante uma rodada, e revisá-lo depois | [`/show-me-your-work`](../show-me-your-work/SKILL.md) |
| Escolher um modelo para cada papel e um orçamento de raciocínio | [`/setup-pstack`](../setup-pstack/SKILL.md) |
| Transformar os próprios hábitos de trabalho numa skill pessoal de modo | [`/automate-me`](../automate-me/SKILL.md) |
| Transformar o que uma tarefa terminada ensinou em edições de skill | [`/reflect`](../reflect/SKILL.md) |
| Impedir agentes de repetir os mesmos erros neste repositório | [`/correct`](../correct/SKILL.md) |
| Auditar prosa voltada a agentes, substituir regras imponíveis por código e checagens, e podar o resto por ablação cega | [`/no-prose`](../no-prose/SKILL.md) |
| Construir uma página cujos botões acordam um Grok Bot por um webhook | [`/make-bot-ui`](../make-bot-ui/SKILL.md) |
| Se achar no pstack | `/poteto-help` |

Se um diretório de skill ao lado deste falta na tabela, leia o frontmatter e roteie pela description. Os diretórios `principle-*` estão cobertos em princípios abaixo.

Chamadas apertadas:

- `/how` explica o que o código faz. `/why` explica as razões. `/teach` roda um ou os dois e explica o resultado com clareza.
- `/arena` dá a todo worker o mesmo brief e funde as melhores partes. `/swarm` parte o trabalho em fatias ou uma corrida e devolve um relatório.
- `/interrogate` revisa o diff. `/blast-radius` procura quebra fora do diff e prova o único fato que torna a mudança segura.
- `/recall` reconstrói contexto através de chats recentes. `/ketchup` cobre só este chat desde a última mensagem da pessoa. Retomar um chat ou uma branch específica é o playbook Session pickup.
- `/figure-it-out` desenha uma rodada rigorosa. O playbook Autonomous run dirige uma tarefa até uma condição de término.
- `/correct` parte de erros recorrentes de agente e codifica correções. `/no-prose` audita docs, regras e skills existentes de cima para baixo e apaga prosa que falha a ablação cega.

Fora do pstack:

- `/deslop`, `control-cli` e `control-ui` vêm no plugin `cursor-team-kit`.
- `/loop` e `/create-skill` são embutidos do Cursor.
- O pstack não tem skill `/orchestrate`. Se o menu de slash mostra `/orchestrate`, outro plugin fornece.

## Playbooks e princípios

Playbooks são listas de passos dentro de `/poteto-mode`, não skills, então não têm slash command. Dentro de `/poteto-mode`, descrever a tarefa escolhe um, e estas frases nomeiam um direto:

- "babysit this pr" ou "acompanhe este pr" ou "check on pr 123" ou "veja o pr 123" roda Babysit. Ele dirige o PR até pronto para merge e para ali. Não faz merge a menos que a pessoa peça para mesclar, pousar ou entregar.
- "land the stack" ou "pouse a stack" roda Shipping.
- "take over this branch" ou "assuma esta branch" roda Session pickup.
- "pause safely" ou "pause com segurança" roda Pause safely.
- "full autopilot on this queue" ou "piloto automático completo nesta fila" roda Autopilot-full. "autopilot, don't merge" ou "piloto automático, não faça merge" roda Autopilot-stack.
- "run the eval playbook" ou "rode o playbook Eval" roda Eval.

Sem `/poteto-mode`, uma frase como "babysit this pr" pode iniciar a skill do próprio Cursor para o mesmo trabalho. A seção Playbooks de [`poteto-mode`](../poteto-mode/SKILL.md) lista todo playbook. A [página 6 do guia](../../docs/guide/06-verify-and-ship.md) cobre abrir, acompanhar e pousar um PR.

O pstack não tem skill de planejamento. O Plan Mode do Cursor funciona ao lado. Para trabalho que atravessa fases ou PRs empilhados, pedir um plano a `/poteto-mode` roda o [playbook Multi-phase plan](../poteto-mode/playbooks/multi-phase-plan.md), que escreve o plano e não implementa. Para uma pergunta de desenho, o playbook Prototype ou `/architect` assenta em código primeiro.

Princípios são skills de uma regra que `/poteto-mode` lê e cita nas respostas. A pessoa raramente invoca um. Ela conduz com os nomes, como em "aplique prove it works. me mostre a saída real." Digitar `/principle-<name>` ainda carrega um sob demanda. A [página 8 do guia](../../docs/guide/08-principles.md) os lista.

## Consertar uma rodada que deu errado

| Sintoma | Correção |
|---|---|
| O modo parou de se aplicar depois de alguns turnos | Foi iniciado com Enter. Inicie como Custom Mode, ou comece cada tarefa com `/poteto-mode`. |
| Uma pergunta foi tratada como o próximo passo da última tarefa | Diga "tarefa nova" ou "new task", ou diga que o turno não precisa do modo. |
| Uma escolha nova de modelo não teve efeito | A regra de `/setup-pstack` se aplica a chats novos. Comece um. |
| As rodadas custam mais do que o esperado | Veja o parágrafo de custo em Configurar. |
| Uma skill não carregou sozinha | Só `/setup-pstack` carrega a partir das palavras da pessoa. As outras carregam quando a pessoa as digita ou quando `/poteto-mode` as roda, e ele não roda toda skill. |
| Agentes paralelos sobrescreveram uns aos outros | Dê a cada agente o próprio worktree, ou rode-os como cloud agents, que ganham cada um a própria máquina. |
| Uma rodada noturna se moveu mas não terminou nada | `/loop` precisa de uma checagem que pode passar ou falhar, não de uma duração. Veja a [página 7 do guia](../../docs/guide/07-overnight.md). |
| A resposta alega sucesso a partir de um build verde | Peça o comando real, o fluxo, o valor armazenado ou o profile. Esse é o princípio prove-it-works. |

Para uma rodada que deriva, [`references/prompting.md`](references/prompting.md) tem conduções de uma linha. A [página 10 do guia](../../docs/guide/10-recipes-and-pitfalls.md) tem mais armadilhas e as receitas que valem copiar.

## Fazer o pstack meu

- [`/automate-me`](../automate-me/SKILL.md) rascunha uma skill pessoal de modo a partir do próprio histórico da pessoa, para usar junto de `/poteto-mode`.
- [`/reflect`](../reflect/SKILL.md) depois de uma sessão transforma as lições em edições de skill que a pessoa aprova.
- `/poteto-mode escreva uma skill para <fluxo>` roda o playbook de autoria. O playbook Eval testa uma mudança de skill às cegas.
- Conserte uma skill que se comporta mal no próprio PR, não dentro do trabalho de funcionalidade onde ela errou.

A [página 9 do guia](../../docs/guide/09-make-it-yours.md) cobre cada um destes.

## Resposta

Comece pela resposta. Dê no máximo um prompt de exemplo num bloco de código, adaptado de [`references/recipes.md`](references/recipes.md) quando um servir, depois o link para esse arquivo. Mantenha curto a menos que a pessoa tenha pedido o mapa inteiro.
