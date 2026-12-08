# Receitas e armadilhas

Prompts que valem copiar, depois os erros que todo mundo comete uma vez. Troque pelos seus caminhos e condições de término. As receitas são de propósito informais. É assim que elas são digitadas na prática, e as skills leem a intenção bem.

![Ela prova um prato pronto enquanto robôs cozinham a partir de uma caixa de receitas, com cartões pregados lendo /how, /tdd e /loop acima do balcão.](./images/recipes.jpg)

## Entenda um subsistema desconhecido

```text
use /how first to understand how this initialization works. then use /why to figure out why it broke recently.
```

Mecânica primeiro, histórico depois. O relatório de cada skill diz quais fontes ela buscou, então você sabe em que a resposta se apoia.

## Reafirme um relato ruidoso antes de tocar código

```text
/poteto-mode read this thread. restate the underlying issue in your own words, in plain english. don't change any code yet.
```

Uma leitura errada aparece na reafirmação, onde custa uma mensagem corrigir. Guarde a sua teoria para você até o agente ter declarado a dele. `/in-your-own-words` pede a reafirmação sozinha, sem playbook.

## Afie um prompt antes de enviar

```text
/sharpen write the onboarding doc for the new billing service.
```

O agente nomeia o que um especialista faria que você não pediu, a matéria-prima de onde começaria, os métodos e as ferramentas, e uma checagem de fora de que o resultado está certo. Ele devolve o seu prompt reescrito para pedir isso e não faz a tarefa. Envie a reescrita quando ela ler certo.

## Prototipe antes de escolher

```text
/poteto-mode prototype a few options for the settings layout. put them behind a switcher and send me screenshots of each.
```

Você escolhe a partir de coisas que rodam, não de descrições. O agente responde as próprias perguntas de layout e de tempo no caminho.

## Transforme um desenho assentado num plano

```text
/poteto-mode turn this design into a plan. small verifiable PRs, each with its own proof.
```

Peça só depois que o desenho assenta. O plano é o entregável, e ele nomeia o playbook que vai executá-lo.

## Peça uma segunda opinião sobre um desenho

```text
ask /arena for a second opinion on this thread and our approach
```

O seu desenho atual vira um candidato entre vários, e a síntese diz se o painel achou algo melhor ou confirmou o que você tinha. Custa pouco ao lado de um desenho caro de reverter.

## Cheque fatias independentes em paralelo

```text
/swarm check every package under packages/ against its check.sh. one worker per package. one report.
```

Cada worker é dono de um pacote. O pai espera cada fatia e devolve um relatório `PASS`, `ISSUES` ou `BLOCKED` em vez de despejos crus de worker.

## Revise uma branch com ceticismo

```text
/interrogate the whole branch, but skeptically. don't change anything yet. no nitpicks unless it's an actual bug or regression in behavior.
```

Os qualificadores fazem trabalho real. "don't change anything yet" mantém só de leitura, e a regra de nitpick pré-filtra o ruído para os achados verificados valerem o seu tempo.

## Corrija um bug por um teste que falha

```text
/poteto-mode repro the duplicate write first. if there's a cheap test path, /tdd it. then fix and rerun.
```

"if there's a cheap test path" importa. Forçar um teste através de mocks frágeis prova menos do que rodar o comando real, e o playbook pode dizer isso.

## Reproduza e corrija um relato com prova

```text
/poteto-mode repro this with /verify-<app>. if it repros on main, fix it and show me a video as proof.
```

"if it repros on main" deixa a rodada parar cedo quando o bug já se foi. O vídeo deixa você checar a correção antes de ler o diff.

## Prove uma propriedade que os testes raramente alcançam

```text
/create-formal-verification-skill the retry queue. a message must never be delivered twice.
```

Você ganha uma propriedade checada em todo caso dentro de um escopo declarado, um contraexemplo nos termos do seu código se o código já a quebra, e uma skill de projeto que o próximo agente roda em qualquer mudança nesse código.

## Vete um número antes de publicá-lo

```text
/benchmark-checklist vet this 40% speedup before it goes in the pr description
```

Você recebe mais rápido, mais lento, sem diferença mensurável, ou inconclusivo, com a contagem de rodadas, a faixa, e o que limita o número.

## Pare de corrigir o mesmo erro

```text
/correct agents keep adding new config flags without registering them in the schema
```

A correção pousa no repositório como arquitetura, um tipo, um lint ou um teste, para o próximo agente não poder cometer o erro.

## Pergunte como, sem começar o trabalho

```text
/poteto-help how do i get poteto-mode to stay on every turn?
```

Você recebe uma resposta, um prompt para enviar, e um link para a fonte. Nada roda até você enviar esse prompt.

## Mantenha uma rodada honesta enquanto você está fora

```text
im going to bed, keep going autonomously until every fixture passes. do not stop. keep a decision log i can audit in the morning.
```

O contrato completo está na [página da noite](./07-overnight.md). A forma curta funciona quando a tarefa e a condição de término já estão na conversa.

## Redirecione uma rodada que deriva

Prompts de condução são uma linha:

```text
i said the goal is to repro. i did not ask for a fix yet.
```

```text
apply prove it works. show me the real output, not the build log.
```

```text
/unslop that, no emdashes
```

Você raramente precisa de mais palavras. Você precisa do nome certo, e [a página de princípios](./08-principles.md) é o vocabulário.

## Receba a resposta em palavras simples

```text
/bro
```

Esse é o prompt inteiro. [`/bro`](../../skills/bro/SKILL.md) reafirma a última mensagem como uma pessoa falando com outra, sem jargão, mais curta. Use quando uma resposta é tecnicamente completa e você ainda não sabe o que ela disse.

## Se ponha em dia num chat que ficou rodando

```text
/ketchup
```

[`/ketchup`](../../skills/ketchup/SKILL.md) conta em palavras simples o que mudou desde a sua última mensagem, depois lista cada chamada esperando por você com a escolha, a evidência e o risco. Ele não muda nada enquanto reporta.

Para ver a retomada em vez de ler, rode [`/ketchup-video`](../../skills/ketchup-video/SKILL.md). Ele mostra o que aconteceu num vídeo curto legendado de slides, e lista as chamadas esperando por você como texto embaixo.

## As armadilhas

- **Enumerar skills no prompt.** "use /architect then /arena then /interrogate" reordena passos que o playbook já sequencia. Declare o objetivo e as restrições. Nomeie uma skill só para substituir um default.
- **Uma condição de término vaga.** "make it better" não dá a `/loop` nada para checar. Dê um comando ou um artefato que possa passar ou falhar.
- **Começar pela sua teoria da causa.** O agente busca onde você apontou. Peça para ele reafirmar o problema primeiro, depois conte o palpite.
- **Aceitar o primeiro desenho.** Uma tentativa trava a primeira forma em que o modelo pensou. Peça protótipos ou `/architect` e escolha a partir de evidência.
- **Polir um plano abstrato.** Review adversário de um plano sem código por trás inventa riscos que nunca vão acontecer. Assente as perguntas abertas com protótipos, depois revise o que foi construído.
- **Agentes paralelos num worktree só.** Eles se sobrescrevem, e ninguém consegue dizer qual agente mudou o quê. Rode-os como agentes na nuvem, ou diga "own worktree per attempt".
- **Fazer loop antes de confiar no loop.** Um loop que não consegue verificar o próprio trabalho só torna o trabalho não checado mais rápido. Faça a skill de verificação funcionar primeiro.
- **Confiar num número não vetado.** Um cache quente ou um caminho de código pulado pode fingir um speedup. Rode `/benchmark-checklist` antes de o número ir a qualquer lugar.
- **Corrigir o mesmo erro à mão.** Uma correção no chat ajuda uma rodada. `/correct` conserta o repositório para nenhuma rodada posterior repetir.
- **Usar `/arena` para cobertura.** `/arena` repete um brief de desenho ou de código, depois escolhe uma base e enxerta as melhores partes. `/swarm` parte fatias ou braços de corrida declarados e agrega um relatório.
- **Aceitar todo comentário de review.** Bots e pessoas registram achados reais e ruído numa lista só. `/interrogate` guarda só os achados que uma reexecução prova e lista o que descartou e por quê, e você pode substituir nos dois sentidos.
- **Tratar `auto` como um slug de modelo.** `auto` e `inherit-parent` significam "omita o campo model para o subagente herdar o modelo do chat pai". [O setup](./01-setup.md) cobre os papéis.
- **Reportar sucesso a partir de um build verde.** Um build prova que compila. Peça o comando real, o fluxo, o valor armazenado ou o profile, e espere a evidência na resposta.
- **Escrever um `SKILL.md` à mão.** Encaminhe pelo [playbook Authoring or modifying a skill](../../skills/poteto-mode/playbooks/authoring-a-skill.md) para validação e review acontecerem.

Esse é o guia. Se você pulou para a frente, volte ao [setup](./01-setup.md) e rode uma tarefa real. Os hábitos grudam pelo uso, não pela leitura.

De volta ao [índice do guia](./README.md).
