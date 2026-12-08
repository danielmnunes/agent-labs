# pstack

eu sou a [poteto](https://x.com/poteto). não sou presidente nem ceo, mas trabalhei com milhões de linhas de código na Meta, na Netflix e na Cursor. também estou no react core team, onde ajudo a construir e manter o react compiler.

há uma sensação crescente de que a ia escreve código slop demais. eu concordo. não quero entregar como um time de vinte artistas de slop. vazão sem qualidade não é um objetivo a que eu aspiro. se você quer ir rápido, vá fundo primeiro.

**pstack é a minha resposta.** estas são as mesmas skills que eu uso todo dia para entregar código de alta qualidade na Cursor. isto transforma o cursor num time de engenharia de verdade. o objetivo não é maximizar LOC. é o contrário. o pstack ajuda você a escrever menos, mas com mais qualidade.

**o pstack dá paralelismo sem medo.** quando você consegue ir fundo num agente e confiar que ele escreve código bom e verificável, você paraleliza de verdade com confiança. suba vários agentes com `poteto-mode` e confie que eles vão aplicar princípios rigorosos de engenharia ao trabalho.

**o cursor dá o melhor de todos os mundos.** cada modelo de fronteira tem forças e fraquezas. use qualquer modelo com o pstack. muitas das minhas skills usam fluxos com vários modelos para aproveitar a força própria de cada um.

faça fork. melhore. deixe do seu jeito. PRs são bem-vindos!

## instalar

```bash
/add-plugin pstack
```

no claude code:

```bash
/plugin marketplace add cursor/plugins
/plugin install pstack@cursor-plugins
```

o claude code deixa o auto-update desligado para marketplaces de terceiros, então o pstack fica na versão que você instalou. para ligar, rode `/plugin`, abra a aba **marketplaces**, selecione `cursor-plugins` e escolha **enable auto-update**. para atualizar uma vez à mão, rode `claude plugin update pstack@cursor-plugins`.

o claude code prefixa comandos e agentes do plugin, então `/poteto-mode` é `/pstack:poteto-mode`. o [adaptador de claude code](./docs/harness/claude-code.md) mapeia cada outro nome do cursor. no claude code, `/pstack:setup-pstack` escreve as suas escolhas de modelo em `~/.claude/rules/pstack-models.md`, e um passo que precisa de uma funcionalidade só do cursor, como bugbot ou automations, é pulado com uma nota de uma linha.

o claude code instala uma cópia gerada do pstack, inclusive este readme e o guia, a partir de [`harness/pstack/`](https://github.com/cursor/plugins/tree/main/harness/pstack) na raiz do repositório. depois de mudar o pstack, rode `node scripts/generate-pstack-harness-trees.mjs` a partir da raiz do repositório e faça commit do resultado. o ci falha enquanto a cópia gerada estiver desatualizada.

## comece

dois passos:

1. rode [`/setup-pstack`](./skills/setup-pstack/SKILL.md), escolha um orçamento de raciocínio e quais modelos você quer.
2. use [`/poteto-mode`](./skills/poteto-mode/SKILL.md) sempre que estiver fazendo algo que exige rigor.

novo aqui? o [guia do pstack](./docs/guide/README.md) te leva por uma primeira tarefa real, do setup e do prompt até a verificação e as rodadas da noite. travou, ou não sabe qual skill cabe? pergunte a [`/poteto-help`](./skills/poteto-help/SKILL.md).

é isso. as outras skills são situacionais, e a skill de modo as usa por você quando precisa. de fábrica, delegados de código (feature, refactoring, bug fix, perf, hillclimb), prosa e julgamento vão para Opus 5.5 em xhigh, e nenhum papel roda acima de xhigh. fora de um painel de review, Fable 5.2 roda só quando você o nomeia ou depois que duas rodadas de Opus 5.5 do mesmo brief falham. o painel default é Fable 5.2 / Opus 5.5 / Gemini 4 Neon. [`/setup-pstack`](./skills/setup-pstack/SKILL.md) muda qualquer um destes.

## uso

use [`/poteto-mode`](./skills/poteto-mode/SKILL.md) no começo de uma tarefa. ele lê o seu pedido, escolhe de um conjunto de playbooks, e roda as outras skills conforme os passos precisam.

escolha `/poteto-mode` no menu `/` antes de digitar a tarefa, para o cursor prender a skill à mensagem.

### use só [`/poteto-mode`](./skills/poteto-mode/SKILL.md)

esta skill é o atalho principal. eu a uso sempre que preciso que o agente faça trabalho rigoroso de engenharia. ela vem com vinte e dois playbooks:

```
/poteto-mode this pr has a subtle bug where the scroll drifts every 750ms even when idle. repro
first, then fix and verify.
```

```
/poteto-mode i'm going to bed. land the stack even if ci flakes. i want everything merged by
morning.
```

<details>
<summary>os vinte e dois playbooks</summary>

| playbook | para |
|---|---|
| [investigation](./skills/poteto-mode/playbooks/investigation.md) | uma pergunta só de leitura. como x funciona, por que y foi construído assim, temos certeza. |
| [bug fix](./skills/poteto-mode/playbooks/bug-fix.md) | reproduza um defeito, ache a causa raiz e corrija com evidência de runtime. |
| [perf](./skills/poteto-mode/playbooks/perf-issue.md) | rastreie uma lentidão medida e melhore contra uma linha de base. |
| [hillclimb](./skills/poteto-mode/playbooks/hillclimb.md) | melhoria sustentada e científica de uma métrica contra um alvo, em loop de hipóteses com medição de antes e depois e um commit por ganho aceito. |
| [runtime forensics](./skills/poteto-mode/playbooks/runtime-forensics.md) | diagnostique um sintoma ao vivo (vazamento, spin de cpu ociosa, glitch) a partir de instrumentação. |
| [trace forensics](./skills/poteto-mode/playbooks/trace-forensics.md) | diagnostique um artefato de profile capturado (cpuprofile, trace, spindump, heap snapshot). |
| [feature](./skills/poteto-mode/playbooks/feature.md) | comportamento novo ou alterado, construído a partir de uma forma de dados nomeada. |
| [refactoring](./skills/poteto-mode/playbooks/refactoring.md) | uma mudança que preserva comportamento, na estrutura ou na forma. |
| [prototype](./skills/poteto-mode/playbooks/prototype.md) | um esboço descartável para baratear uma decisão de desenho ou de comportamento, ou para assentar uma bifurcação empírica observando-a. |
| [visual parity](./skills/poteto-mode/playbooks/visual-parity.md) | equivalência de ui pixel a pixel entre duas implementações. |
| [authoring a skill](./skills/poteto-mode/playbooks/authoring-a-skill.md) | escrever ou editar um SKILL.md. |
| [eval](./skills/poteto-mode/playbooks/eval.md) | teste como uma mudança de skill ou de prompt afeta o comportamento do agente, às cegas. |
| [babysit](./skills/poteto-mode/playbooks/babysit.md) | leve um pr ou uma stack até pronto para merge: conflitos, threads de review, ci. |
| [shipping](./skills/poteto-mode/playbooks/shipping.md) | verifique de forma independente uma stack verde, depois pouse a sequência verificada contígua de baixo para cima, pelo github por default ou pelo origin quando disponível. |
| [autonomous run](./skills/poteto-mode/playbooks/autonomous-run.md) | leve uma tarefa longa até o fim sem parar. |
| [autopilot-full](./skills/poteto-mode/playbooks/autopilot-full.md) | rode prs independentes até merged, com um dono por pr. um swarm verifica cada ponta pronta para código, e toda mudança posterior no patch ganha uma checagem nova. |
| [autopilot-stack](./skills/poteto-mode/playbooks/autopilot-stack.md) | autopilot-full sem o merge. construa e verifique prs para o operador revisar e pousar, empilhando um pr só sobre um pr em que ele se apoia. |
| [session pickup](./skills/poteto-mode/playbooks/session-pickup.md) | retome ou assuma o trabalho em andamento de um agente anterior. |
| [pause safely](./skills/poteto-mode/playbooks/pause-safely.md) | suspenda trabalho em andamento de forma limpa para retomar depois. |
| [multi-phase plan](./skills/poteto-mode/playbooks/multi-phase-plan.md) | trabalho que atravessa fases ou prs empilhados. |
| [worktree cleanup](./skills/poteto-mode/playbooks/worktree-cleanup.md) | recupere disco podando worktrees com merge feito ou abandonados e simuladores ios velhos, com portão de segurança. |
| [opening a pr](./skills/poteto-mode/playbooks/opening-a-pr.md) | abra um pr pronto a partir de commits pequenos e ordenados, com título em conventional commits e corpo em estilo de briefing. invocado no fim de todo outro playbook. |

</details>



quando invocado, ele:

1. casa a sua tarefa a um [playbook](./skills/poteto-mode/playbooks/) e abre uma lista de tarefas cujos primeiros itens são os passos dele, copiados verbatim.
2. encaminha às outras skills conforme os passos disparam.
3. escreve respostas sem slop, enquadradas para quem consome e para quem mantém.

as regras completas e os playbooks vivem em [`skills/poteto-mode/SKILL.md`](./skills/poteto-mode/SKILL.md).

para manter [`/poteto-mode`](./skills/poteto-mode/SKILL.md) ligado entre turnos, escolha-o no menu `/` e pressione Option+Enter (Mac) ou Alt+Enter (Windows) em vez de Enter. isso faz dele um [Custom Mode](https://cursor.com/docs/skills#using-a-skill-as-a-custom-mode), que o cursor oferece na Agents Window e na CLI. ele fica no contexto em todo turno até você sair do modo. Enter simples o prende a uma mensagem só.

[`/poteto-mode`](./skills/poteto-mode/SKILL.md) funciona muito bem com o comando `/loop` do cursor. você pode fazer o cursor trabalhar por muitas horas sem sacrificar o rigor.

## skills

[`/poteto-mode`](./skills/poteto-mode/SKILL.md) roda a maioria destas por você quando um passo precisa (`why`, `architect`, `arena`, `swarm`, `interrogate`, `unslop`, `no-comments`, `technical-writing`, `tdd` e os princípios). a tabela abaixo é para quando você quer uma direto:

```
/how do we cancel runs? do we have an n+1 when we look up every run to cancel?
```

```
/interrogate review this pr.
```

<details>
<summary>todas as skills</summary>

| skill | use quando |
|---|---|
| [`/poteto-mode`](./skills/poteto-mode/SKILL.md) | ponto de entrada default para qualquer tarefa não trivial. |
| [`/poteto-help`](./skills/poteto-help/SKILL.md) | você é novo no pstack, ou não sabe qual skill, playbook ou princípio cabe. descobre o que você está tentando fazer, responde essa parte e entrega um prompt para digitar. só roda quando você digita `/poteto-help`. |
| [`/in-your-own-words`](./skills/in-your-own-words/SKILL.md) | você quer que o agente devolva o seu objetivo e o problema antes de começar. só roda quando você digita `/in-your-own-words`. |
| [`/sharpen`](./skills/sharpen/SKILL.md) | você quer um prompt mais fundo, não maior, antes de enviar: o que um profissional de topo faria que você não pediu, a matéria-prima de onde começaria, os métodos e as ferramentas, e uma checagem de fora de que o resultado está certo. devolve o prompt reescrito, que pede ao agente prototipar qualquer escolha que um experimento possa assentar e deixa escolhas de produto e de preferência com você. não faz a tarefa. só roda quando você digita `/sharpen`. |
| [`/reframe`](./skills/reframe/SKILL.md) | você não consegue nomear o que está construindo, então não consegue pedir isso a um agente com clareza. parte dos seus arquivos e das suas palavras. se eles pudessem descrever mais de um problema, lista os dois ou três que poderia ser, com o sinal que distingue cada um, e escolhe o mais provável. depois dá 8 a 12 termos de especialista ordenados por quanto mudariam o que você constrói, cada um ligado à parte da sua descrição que nomeia e a um projeto real cujo link ele checou. empresta termos de 2 ou 3 campos vizinhos que resolveram o mesmo problema com outros nomes, diz onde cada analogia quebra, e reescreve a sua descrição com as palavras novas. só roda quando você digita `/reframe`. |
| [`/how`](./skills/how/SKILL.md) | você quer um passeio de como um subsistema funciona. |
| [`/why`](./skills/why/SKILL.md) | você quer saber por que algo foi construído assim. responde a partir do registro, não do código: os commits e as discussões de pr que o introduziram e cada mudança posterior, e outras fontes quando essa trilha é fina. cita o que os autores escreveram, marca as próprias inferências, e diz o que o registro não responde. |
| [`/recall`](./skills/recall/SKILL.md) | você está começando ou retomando trabalho e quer o contexto recente sobre um tópico reconstruído do seu histórico de chat e do registro compartilhado, devolvido como um briefing apertado do estado atual. |
| [`/ketchup`](./skills/ketchup/SKILL.md) | você quer o que mudou neste chat desde a sua última mensagem, em palavras simples e visuais pequenos, com cada item esperando por você listado e decidível só a partir da resposta, mesmo quando isso alonga a resposta. |
| [`/ketchup-video`](./skills/ketchup-video/SKILL.md) | você quer a retomada do `/ketchup` num vídeo curto legendado de slides, com as chamadas esperando por você como texto embaixo. |
| [`/blast-radius`](./skills/blast-radius/SKILL.md) | você tem uma mudança de aparência pequena e quer saber o que mais ela pode quebrar, com o único fato que a torna segura provado rodando código, não afirmado. |
| [`/architect`](./skills/architect/SKILL.md) | você está prestes a escrever código que cruza uma fronteira de função e quer o uso de quem chama, os tipos e a forma do módulo assentados primeiro. |
| [`/arena`](./skills/arena/SKILL.md) | você quer N tentativas paralelas da mesma coisa, e depois pegar as melhores partes de cada uma. |
| [`/swarm`](./skills/swarm/SKILL.md) | você quer N workers paralelos em fatias ou corridas diferentes, e depois um relatório agregado. |
| [`/interrogate`](./skills/interrogate/SKILL.md) | você tem um diff e quer que modelos diferentes tentem quebrá-lo, guardando só achados que uma rodada prova. |
| [`/automate-me`](./skills/automate-me/SKILL.md) | você quer a própria skill `-mode`, rascunhada de como você de fato trabalhou. |
| [`/make-bot-ui`](./skills/make-bot-ui/SKILL.md) | você quer uma página ou um painel cujos botões acordam um Grok Bot por um webhook, inclusive a entrega da chave de envio e o Tailscale. |
| [`/setup-pstack`](./skills/setup-pstack/SKILL.md) | você quer escolher quais modelos o pstack usa por papel. detecta os seus modelos e escreve uma regra de config. |
| [`/reflect`](./skills/reflect/SKILL.md) | uma tarefa longa pousou e você quer a receita capturada como uma edição de skill. |
| [`/correct`](./skills/correct/SKILL.md) | você continua corrigindo agentes pelos mesmos erros. minera o histórico em busca de classes de erro, corrige cada uma no nível mais alto que funciona (arquitetura, depois tipos, lint e ci, depois testes, com docs por último), e mantém uma tabela que pareia cada regra com o que a impõe. |
| [`/no-prose`](./skills/no-prose/SKILL.md) | você quer cortar inchaço de markdown voltado a agentes. inventaria docs, regras e skills, substitui alegações imponíveis por código, tipos, lints ou testes, apaga prosa morta, e derruba texto sobrevivente que falha a ablação cega. |
| [`/teach`](./skills/teach/SKILL.md) | você quer de fato entender uma mudança ou um subsistema, não só ter um resumo. roda how + why e tece uma explicação simples, subindo diagrama por diagrama. |
| [`/tdd`](./skills/tdd/SKILL.md) | você está corrigindo um bug e há um caminho de teste local barato. escreva o teste que falha primeiro, depois a correção. |
| [`/benchmark-checklist`](./skills/benchmark-checklist/SKILL.md) | você rodou um benchmark ou mediu um speedup ou uma regressão. veta o número (limitador, ajuste, erros, rodadas repetidas, relevância de ponta a ponta) antes de você reportar ou agir sobre ele. |
| [`/no-comments`](./skills/no-comments/SKILL.md) | tire comentários antes do review. dispara o Comment Sicko, corrige os achados aceitos, oferece codificações para restrições alegadas. |
| [`/typescript-best-practices`](./skills/typescript-best-practices/SKILL.md) | você está lendo ou editando typescript. aterra o princípio type-system-discipline na sintaxe. |
| [`/figure-it-out`](./skills/figure-it-out/SKILL.md) | nenhum playbook empacotado cabe. desenha um playbook rigoroso e auditável para a tarefa. |
| [`/show-me-your-work`](./skills/show-me-your-work/SKILL.md) | você quer uma trilha de decisão revisável. registra decisões num tsv que você pode commitar. |
| [`/create-verification-skill`](./skills/create-verification-skill/SKILL.md) | o seu projeto não tem um jeito scriptado de provar o comportamento do app. gera uma skill de verificação local ao projeto com um mapa de funcionalidades, para qualquer linguagem ou plataforma. |
| [`/maintain-verification-skill`](./skills/maintain-verification-skill/SKILL.md) | o mapa de funcionalidades da sua skill de verificação derivou do app. onda de fonte + uma passada ao vivo, no máximo um PR de correções provadas. |
| [`/create-formal-verification-skill`](./skills/create-formal-verification-skill/SKILL.md) | testes não alcançam o caso que quebra uma corrida, um retry, uma máquina de estados, um parser ou código unsafe. verifica uma propriedade com a ferramenta que cabe e gera uma skill local ao projeto para rechecá-la em toda mudança. |
| [`/maintain-formal-verification-skill`](./skills/maintain-formal-verification-skill/SKILL.md) | código que a sua verificação formal cobre mudou desde a última checagem. atualiza o modelo, o harness ou as propriedades para casar o código, roda de novo, e diz se cada falha é deriva na verificação ou um bug no código. |
| [`/statechart`](./skills/statechart/SKILL.md) | alguém dono do comportamento ou da prova precisa vê-lo, não ler uma spec. checa um modelo tla+ ou uma prova lean 4, desenha em mermaid, marca cada quebra de regra ou lacuna sem prova, e dá o caminho mais curto até cada uma. |
| [`/unslop`](./skills/unslop/SKILL.md) | você está limpando escrita. remove marcas de ia. |
| [`/bro`](./skills/bro/SKILL.md) | você quer a última mensagem reafirmada em linguagem humana simples, sem jargão. |
| [`/technical-writing`](./skills/technical-writing/SKILL.md) | padrão de doc em camadas (Diátaxis + estilo de desenvolvedor do Google + STE + Global English) para docs, RFCs, readmes, descrições de PR e mensagens de commit. |

</details>



### exemplos

na maior parte eu digito [`/poteto-mode`](./skills/poteto-mode/SKILL.md) no começo de uma tarefa e deixo ele encaminhar a um playbook. as outras skills disparam conforme os passos precisam. algumas eu busco direto.


<details>
<summary>todos os exemplos</summary>

```
bug fix:           /poteto-mode this pr has a subtle bug where the scroll drifts every 750ms even
                   when idle. repro first, then fix and verify.
perf:              /poteto-mode a big list takes a second or two to load even though we virtualize.
                   run a cpu trace and tell me why.
feature:           /poteto-mode build a small feature behind a feature flag. verify it really works.
prototype:         /poteto-mode build two prototypes of the markdown renderer so we can compare.
                   spawn an agent for each.
multi-phase:       /poteto-mode open source these skills as a plugin. nothing internal leaks, work
                   in a temp dir, show me the dependency graph first.
overnight run:     /poteto-mode i'm going to bed. land the stack even if ci flakes. i want
                   everything merged by morning.
babysit:           /poteto-mode check on pr 123. anything outstanding?
visual parity:     /poteto-mode the row spacing is too tall when this flag is on. the second image
                   is correct. repro and fix until it matches.
figure it out:     /poteto-mode i'm stepping away. migrate every caller from the synchronous store
                   to the new async one, keeping behavior identical. i want to trust it was done
                   right when i'm back.
how:               /how do we cancel runs? do we have an n+1 when we look up every run to cancel?
why:               /why is this feature flag not on yet?
architect:         design this instrumentation to be high signal with no false positives. /architect
                   this first.
arena:             /arena take my prompt to the arena verbatim. i want to compare their proposals
                   with yours.
swarm:             /swarm check every package under packages/ against its check.sh. one worker per
                   package. one report.
interrogate:       /interrogate review this pr.
tdd:               /tdd implement
unslop:            can we unslop and tighten the new changes?
reflect:           /reflect that took too long. capture what we learned so the next run doesn't
                   repeat it.
correct:           /correct
no-prose:          /no-prose
show-me-your-work: /show-me-your-work keep a decision trail i can review when i'm back.
automate-me:       /automate-me
help:              /poteto-help which skill should i use to review this branch?
```

</details>

## os subagentes `poteto-agent` e Comment Sicko

[`/poteto-mode`](./skills/poteto-mode/SKILL.md) roda no chat que o recebe. esse chat é dono do playbook, da lista de tarefas e de todo disparo de subagente.

o pstack também entrega [`subagent_type: "poteto-agent"`](./agents/poteto-agent.md) como o invólucro dos delegados disparados durante uma rodada. ele lê `poteto-mode` por inteiro, inclusive o índice inline de princípios, antes de fazer qualquer trabalho. substituir `generalPurpose` pula essa leitura e deriva. não dispare `poteto-agent` para rodar o próprio playbook.

[`/poteto-mode`](./skills/poteto-mode/SKILL.md) e [`subagent_type: "poteto-agent"`](./agents/poteto-agent.md) passam pelo mesmo invólucro.

o pstack também entrega o [Comment Sicko](./agents/comment-sicko.md), um revisor de comentários só de leitura, disponível como `subagent_type: "comment-sicko"`. em geral invoque-o por [`/no-comments`](./skills/no-comments/SKILL.md), não direto.

## princípios

vinte e quatro skills curtas, um princípio cada. `poteto-mode` as indexa inline e lê esse índice no começo da tarefa. os arquivos avulsos existem para outras skills referenciarem um princípio pelo nome, e para o índice apontar a regra completa de cada um.

<details>
<summary>os vinte e quatro princípios</summary>

| princípio | grupo | regra |
|---|---|---|
| [laziness-protocol](./skills/principle-laziness-protocol/SKILL.md) | núcleo | Tendência a apagar e à menor mudança que resolve o problema. |
| [foundational-thinking](./skills/principle-foundational-thinking/SKILL.md) | núcleo | Aplique antes de escrever lógica: escolher tipos e estruturas de dados centrais, sequenciar trabalho de andaime contra funcionalidade, perguntar o que atores concorrentes compartilham. Acerte as estruturas de dados para o código abaixo ficar óbvio. |
| [redesign-from-first-principles](./skills/principle-redesign-from-first-principles/SKILL.md) | núcleo | Redesenhe como se o requisito tivesse sido uma premissa fundadora desde o primeiro dia, em vez de aparafusá-lo. |
| [attack-the-premise](./skills/principle-attack-the-premise/SKILL.md) | núcleo | Aplique quando duas ou mais correções que compartilham uma premissa falharam o mesmo portão. Escreva a premissa e teste-a direto antes de escrever outra correção que a assume. |
| [subtract-before-you-add](./skills/principle-subtract-before-you-add/SKILL.md) | núcleo | Remova peso morto, validadores redundantes e referências a stub primeiro, depois construa sobre a base mais simples. |
| [minimize-reader-load](./skills/principle-minimize-reader-load/SKILL.md) | núcleo | Conte camadas entre a pergunta e a resposta, e o estado escondido na cabeça de quem lê. Colapse invólucros de um chamador só e encolha o escopo mutável. |
| [outcome-oriented-execution](./skills/principle-outcome-oriented-execution/SKILL.md) | núcleo | Aplique durante reescritas e migrações planejadas com fronteiras de fase explícitas. Convirja na arquitetura alvo. Não preserve estados intermediários lisos com código de compatibilidade descartável. |
| [experience-first](./skills/principle-experience-first/SKILL.md) | núcleo | Escolha o deleite do usuário acima da conveniência de implementação. Entregue menos funcionalidades polidas em vez de mais funcionalidades brutas. |
| [exhaust-the-design-space](./skills/principle-exhaust-the-design-space/SKILL.md) | núcleo | Construa 2 ou 3 protótipos concorrentes e compare lado a lado antes de se comprometer. |
| [build-the-lever](./skills/principle-build-the-lever/SKILL.md) | núcleo | Aplique a qualquer trabalho não trivial, não só trabalho em volume: edições, migrações, análises, checagens. Construa a ferramenta que faz ou prova o trabalho (codemod, script, gerador, ou uma skill que os seus subagentes seguem) em vez de trabalhar à mão. A ferramenta é o artefato que um revisor pode rodar de novo. |
| [model-the-domain](./skills/principle-model-the-domain/SKILL.md) | arquitetura | Codifique o domínio numa estrutura em vez de condicionais espalhados. |
| [boundary-discipline](./skills/principle-boundary-discipline/SKILL.md) | arquitetura | Concentre guardas nas fronteiras do sistema (CLI, config, rede, APIs externas). Confie nos tipos internos e mantenha a lógica de negócio em funções puras. |
| [type-system-discipline](./skills/principle-type-system-discipline/SKILL.md) | arquitetura | Torne estados ilegais irrepresentáveis, marque primitivos semânticos, faça parse de dado externo nas fronteiras, esgote variantes, derive de schemas autoritativos. |
| [make-operations-idempotent](./skills/principle-make-operations-idempotent/SKILL.md) | arquitetura | Convirja no mesmo estado final independentemente de rodadas parciais anteriores. |
| [migrate-callers-then-delete-legacy-apis](./skills/principle-migrate-callers-then-delete-legacy-apis/SKILL.md) | arquitetura | Migre quem chama e apague a API antiga na mesma onda, em vez de preservar camadas de compatibilidade. |
| [separate-before-serializing-shared-state](./skills/principle-separate-before-serializing-shared-state/SKILL.md) | arquitetura | Elimine o compartilhamento primeiro. Serialize em estrutura só quando um escritor compartilhado único é uma invariante real. |
| [prove-it-works](./skills/principle-prove-it-works/SKILL.md) | verificação | Aplique depois de completar uma tarefa, antes de declarar pronto. Verifique contra o artefato real (rode a funcionalidade, leia o valor de verdade, inspecione o diff), não um substituto, um auto-relato, ou "compila". |
| [fix-root-causes](./skills/principle-fix-root-causes/SKILL.md) | verificação | Rastreie cada sintoma até o primeiro lugar em que o sistema errou e corrija ali. Uma guarda é uma correção só quando o estado que ela trata é legítimo. |
| [sequence-verifiable-units](./skills/principle-sequence-verifiable-units/SKILL.md) | verificação | Aplique a trabalho de vários passos (varreduras, migrações, sequências de edições parecidas) e a como você empilha commits e PRs. Quebre o trabalho em unidades pequenas que cada uma termina num estado verificável, cheque cada uma antes da próxima, e ordene a entrega para a sequência se provar a quem revisa. |
| [test-behavior-not-implementation](./skills/principle-test-behavior-not-implementation/SKILL.md) | verificação | Aplique quando você escreve, muda ou mantém um teste. Afirme o que os usuários do código podem observar, para o teste falhar quando esse comportamento quebra e continuar passando quando só os internos mudam. |
| [explain-the-number](./skills/principle-explain-the-number/SKILL.md) | verificação | Aplique antes de confiar, reportar ou agir sobre um número que você mediu: um speedup, uma regressão, uma vazão, uma latência ou um resultado de eval. Ache o que o limita, e descarte que ele mediu algo diferente do trabalho que você pensa. |
| [guard-the-context-window](./skills/principle-guard-the-context-window/SKILL.md) | delegação | Encaminhe volume a subagentes. Mantenha resumos na thread principal, não payloads crus. |
| [never-block-on-the-human](./skills/principle-never-block-on-the-human/SKILL.md) | delegação | Siga, apresente o resultado, deixe a pessoa corrigir o curso depois. Reserve confirmação para ações irreversíveis. |
| [encode-lessons-in-structure](./skills/principle-encode-lessons-in-structure/SKILL.md) | meta | Codifique a regra como lint, flag de metadado, checagem de runtime ou script, em vez de mais texto. |

</details>

## não vem aqui

algumas coisas que `poteto-mode` referencia mas não empacota:

- `/deslop` e a skill `deslop` vêm no plugin `cursor-team-kit`.
- `control-cli` (para CLIs e TUIs) e `control-ui` (para browser, Electron, web) também vêm no `cursor-team-kit`.
- `/create-skill` é embutido do cursor. o cursor também traz um `/autopilot` embutido que observa um pr. dentro de `poteto-mode`, pedidos de status de pr vão para o [playbook babysit](./skills/poteto-mode/playbooks/babysit.md).

instale `cursor-team-kit` junto do pstack se quiser o conjunto completo.

## por que não há skills de planejamento?

o cursor já tem um plan mode ótimo, que funciona muito bem com o pstack. mas, pessoalmente, eu não acredito em planejamento. a melhor spec é código. se você quiser fazer um plano, [`/poteto-mode`](./skills/poteto-mode/SKILL.md) cobre, mas não é o default.

## deixe do seu jeito

`poteto-mode` é o meu estilo. você pode não querer exatamente isso.

digite [`/automate-me`](./skills/automate-me/SKILL.md). ele minera os seus transcripts recentes, rascunha uma skill `<your-name>-mode` de como você de fato trabalhou, e passa pelo pstack por baixo. você mantém o pstack como base e fica com a própria skill de roteamento ao lado de `poteto-mode`.

os modelos também são configuráveis. digite [`/setup-pstack`](./skills/setup-pstack/SKILL.md). ele detecta os modelos a que você tem acesso e escreve uma regra pequena, sempre aplicada, mapeando cada papel (código, julgamento, os painéis de review) a um modelo. toda skill a lê e cai em defaults sensatos quando a regra falta, então você só substitui o que quer.

quando um default muda, uma regra escrita antes da mudança ainda fixa o default antigo até você rodar `/setup-pstack` de novo. essa rodada substitui os defaults antigos que reconhece e mantém qualquer outro papel cujo modelo difere do default. para soltar um pin que ela não reconhece, apague a linha desse papel ou o arquivo primeiro.

## automations

o pstack também entrega um [pacote de automation benny](./automations/benny/) adormecido. o benny tria relatos de issue no slack, depois reproduz e corrige bugs confirmados com evidência real de ui. os arquivos dele não são registrados como slash skills.

para configurar, aponte o cursor para [`FOR_AGENTS.md`](./automations/benny/FOR_AGENTS.md). o setup copia o pacote para o repositório alvo em `.cursor/automations/benny/`, habilita o pstack ali para skills compartilhadas, e mantém a configuração da pessoa fora do pacote copiado. o benny roda em cursor automations, então é só do cursor.

## licença

MIT
