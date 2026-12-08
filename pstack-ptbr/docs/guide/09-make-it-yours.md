# Deixe do seu jeito

poteto-mode é o estilo de uma pessoa. Os playbooks, o roteamento e os papéis de modelo por baixo funcionam tão bem com o seu. Esta página cobre gerar um modo pessoal, capturar lições de uma sessão, consertar o repositório para agentes pararem de repetir erros, podar prosa voltada a agentes, escrever uma skill focada, e testar uma mudança de skill antes de confiar nela.

Comece menor do que você pensa. Você não precisa de muitas skills no primeiro dia, nem deste plugin inteiro. Faça prompt em palavras simples, observe onde os agentes falham, e acrescente uma skill ou uma checagem quando a mesma falha aparecer duas vezes.

## Gere o próprio modo com `/automate-me`

```text
/automate-me
```

Você não descreve o seu estilo, porque [`/automate-me`](../../skills/automate-me/SKILL.md) o lê do seu histórico. Ele minera os transcripts recentes no workspace ativo em busca de preferências repetidas, em como você gosta de respostas, delegação, verificação, código, prosa e processo, depois pergunta quais padrões são de fato você. Ele rascunha `.cursor/skills/<your-name>-mode/SKILL.md` pelo fluxo embutido `create-skill` do Cursor, passa o rascunho por [`/unslop`](../../skills/unslop/SKILL.md), e abre um PR a partir de um worktree para você revisar como qualquer outra mudança.

Rode de novo sempre que os hábitos derivarem:

```text
/automate-me update my mode skill with everything since its last edit
```

O modo de atualização minera só o histórico desde a última mudança da skill. Ele mantém regras que você não contradisse, revisa as que têm evidência nova, e acrescenta seções só para padrões novos.

## Capture as lições de uma sessão com `/reflect`

Logo depois de uma tarefa que te ensinou alguma coisa, rode:

```text
/reflect that took way too long. capture what we learned so the next run doesn't repeat it.
```

[`/reflect`](../../skills/reflect/SKILL.md) lê o transcript, guarda só lições que mudariam o trabalho de um agente futuro, e separa as propostas em Aceitos, Rejeitados e Backlog. Ele espera a sua aprovação antes de qualquer mudança de skill. Aprove uma proposta só se ela mudaria uma decisão futura. Uma sessão esquisita é um caso, não uma regra.

<a id="fix-the-environment-with-correct"></a>

## Conserte o ambiente com `/correct`

Quando você corrige agentes pelo mesmo erro de novo e de novo, a correção pertence ao repositório, não ao próximo prompt. Ordene as opções por quão bem elas seguram:

1. Torne o erro impossível com arquitetura ou uma estrutura de dados melhor.
2. Bloqueie com tipos, ou com um lint ou uma checagem de CI cujo erro nomeia a correção.
3. Pegue com um teste.
4. Escreva como doc ou regra de agente. Nada falha quando um agente pula uma regra, então isto vem por último.

Review humano não está na lista. Um revisor que precisa pegar o mesmo erro em todo PR é o problema que isto corrige. [`/correct`](../../skills/correct/SKILL.md) faz o trabalho:

```text
/correct agents keep calling the database client directly instead of going through the repository layer
```

Ele lê commits recentes, reverts, comentários de review e comentários que explicam paliativos, depois agrupa os erros em classes. Uma classe conta quando aconteceu duas vezes. Ele corrige as classes mais frequentes, um commit cada, no nível mais alto que funciona, e prova que cada checagem nova falha num erro real do passado. Também mantém uma tabela no arquivo de instrução de agente que pareia cada regra com o que a impõe, para uma regra que nada impõe aparecer como repetição. A resposta lista cada classe com a evidência, o nível escolhido, e por que um nível mais alto não funcionou.

Rode sem argumento e ele acha as classes a partir do histórico sozinho. `/reflect` e `/correct` dividem o trabalho. `/reflect` melhora skills a partir de uma sessão. `/correct` muda o repositório para uma classe de erro não poder voltar. Pareie com `/architect` quando a correção é uma fronteira nova. [Rode vários projetos em paralelo](./07-overnight.md#run-many-projects-in-parallel) tem um prompt que faz os dois através de um repositório inteiro.

## Pode a prosa voltada a agentes com `/no-prose`

```text
/no-prose
```

[`/no-prose`](../../skills/no-prose/SKILL.md) audita markdown não estruturado voltado a agentes no escopo (`AGENTS.md`, `CLAUDE.md`, `.cursor/rules/**`, `.cursor/skills/**` e docs de arquitetura), codifica alegações imponíveis por máquina como código, tipos, lints ou testes, e apaga alegações que o código ou checagens existentes já impõem. Se prosa sobrevive, ele roda uma ablação cega de 3 braços seguindo o [playbook Eval](../../skills/poteto-mode/playbooks/eval.md) e apaga qualquer texto que não atinge a barra de poda pré-registrada.

`/correct` e `/no-prose` dividem o trabalho. `/correct` parte de erros recorrentes de agente e codifica correções. `/no-prose` audita docs, regras e skills existentes de cima para baixo e apaga prosa que falha a ablação cega.

## Escreva uma skill focada

Quando você já sabe o fluxo que quer capturar:

```text
/poteto-mode write a skill for verifying database migrations in this repo
```

Escrever uma skill casa o [playbook Authoring or modifying a skill](../../skills/poteto-mode/playbooks/authoring-a-skill.md), que passa pelo `create-skill` embutido do Cursor, valida o frontmatter e os links, e entrega o resultado pelo playbook Opening a PR. Prosa voltada a agentes tem uma barra mais alta do que prosa humana, porque uma frase inútil vira uma instrução que algum agente futuro segue. Deixe o playbook segurar essa barra em vez de escrever um `SKILL.md` à mão.

Dois casos especiais têm geradores próprios. Uma skill que precisa dirigir o app e provar comportamento é uma skill de verificação, então use [`/create-verification-skill`](../../skills/create-verification-skill/SKILL.md) e [`/maintain-verification-skill`](../../skills/maintain-verification-skill/SKILL.md) no lugar. Uma skill que checa uma propriedade do código com um model checker, uma prova ou outro verificador é uma skill de verificação formal, então use [`/create-formal-verification-skill`](../../skills/create-formal-verification-skill/SKILL.md) e [`/maintain-formal-verification-skill`](../../skills/maintain-formal-verification-skill/SKILL.md). [Verifique e entregue](./06-verify-and-ship.md#prove-a-property-with-a-formal-verification-skill) cobre os dois tipos.

## Escreva docs num padrão com `/technical-writing`

Skills não são a única prosa que você entrega. Para docs, RFCs, readmes, descrições de PR e mensagens de commit:

```text
/technical-writing review the readme changes
```

[`/technical-writing`](../../skills/technical-writing/SKILL.md) aplica um padrão em camadas. O objetivo é prosa que um engenheiro cansado entende na primeira leitura. Ele escolhe o modo do documento primeiro (tutorial, how-to, referência ou explicação), depois trabalha frase por frase: quem faz o quê, um pensamento por frase, nada legível de dois jeitos. Use para revisar o que você ou um agente acabou de escrever, ou nomeie na frente quando pedir um doc.

## Teste uma mudança de skill às cegas

Uma edição de skill afeta toda sessão futura, então teste-a como o experimento que ela é. O mesmo vale para adotar a skill de outra pessoa. Confira que ela torna o agente melhor no seu trabalho antes de ficar com ela.

```text
/poteto-mode run the eval playbook on this skill change. same task for both variants, candidates stay blind.
```

Quando uma skill continua errando e você sabe o que ela deveria fazer, mude e teste numa tarefa só:

```text
/poteto-mode update the review skill so it flags missing migrations, and eval the change.
```

Pedir o eval na frente mantém a edição honesta. Uma correção escrita a partir de uma sessão ruim tende a superajustar essa sessão, e ao longo de muitas edições a skill deriva. O eval pega a deriva antes de ela sair.

O [playbook Eval](../../skills/poteto-mode/playbooks/eval.md) é construído em torno de um modo de falha, o efeito do observador. Um agente que sabe que está sendo avaliado se comporta diferente. Então os agentes candidatos recebem uma tarefa de aparência orgânica em diretórios sanitizados, nunca as palavras "eval" ou "candidate", e nunca a existência uns dos outros. Um juiz pontua todas as saídas sob rótulos neutros, e seguir a cadeia é avaliado a partir de quais arquivos cada candidato de fato leu, não do que ele alega.

Leia toda saída você mesmo antes de aceitar o veredito. Se discordar do juiz, suspeite da rubrica antes de suspeitar do seu julgamento.

## Construa uma UI de bot com `/make-bot-ui`

Uma skill situacional é para quem usa Grok Bot. [`/make-bot-ui`](../../skills/make-bot-ui/SKILL.md) constrói uma página pequena cujos botões acordam um bot por uma rotina de webhook. Por exemplo, você poderia passar uma fila de review e ter cada gesto pedir ao bot para agir naquele item. Um servidor na sua máquina guarda a chave de envio do webhook, então a chave nunca chega ao browser nem ao chat. A skill também cobre expor a página no Tailscale.

**Armadilha:** não edite uma skill no meio da tarefa porque ela está se comportando mal. Conserte-a no próprio PR e mantenha a tarefa andando. Uma edição de skill que sai emaranhada no trabalho de funcionalidade fica invisível ao review e impossível de avaliar.

Próximo: [Receitas e armadilhas](./10-recipes-and-pitfalls.md).
