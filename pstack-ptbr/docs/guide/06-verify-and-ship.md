# Verifique o resultado e abra um PR

"Compila" não é evidência. O [princípio Prove It Works](../../skills/principle-prove-it-works/SKILL.md) faz o agente checar o artefato real antes de reportar sucesso, e o seu trabalho é tornar "o artefato real" checável. Esta página cobre declarar uma condição de término, vetar um número medido, gerar uma skill de verificação para o app, verificar formalmente uma propriedade que os testes raramente alcançam, abrir o PR e levá-lo até merged.

Verificação é o passo mais lento na maior parte do trabalho de agente, porque é o passo que em geral espera um humano. Torne o agente capaz de fazê-la, e você deixa de ser o gargalo. Pule-a, e rodar mais agentes só lhe dá mais trabalho não checado para revisar.

![Um avião protótipo voa um percurso de teste real enquanto ela cronometra com um relógio e robôs filmam e fazem checklist da rodada. O terminal lê verify: pass, evidence: captured.](./images/verification.jpg)

## Diga a condição de término na frente

Ponha o que pronto significa no primeiro prompt, nas palavras que couberem:

```text
/poteto-mode add json output to this command. text output stays byte-identical, the json parses, both run against the sample project. show me the evidence.
```

Agora o agente tem três checagens que pode rodar, não um humor para satisfazer. Quando a resposta voltar, ela deve carregar os comandos exatos e as saídas. Se uma checagem não pôde rodar, uma boa resposta diz "inconclusive". Uma resposta confiante sem evidência é um sinal de alerta.

Case a checagem à mudança:

- Uma mudança de CLI roda o comando real.
- Uma mudança de UI percorre o fluxo alterado no app em execução. Quando precisa casar uma referência pixel a pixel, o [playbook Visual parity](../../skills/poteto-mode/playbooks/visual-parity.md) faz diff de screenshots contra uma linha de base congelada em vez de julgar a olho.
- Um parser ou uma migração reproduz uma entrada salva.
- Uma mudança de perf compara profiles de antes e de depois.
- Uma mudança de armazenamento lê de volta o valor escrito.

Peça a prova como um artefato que você mesmo pode inspecionar: o teste que falha e depois o que passa, um vídeo de antes e depois, o trace, o screenshot. Se a correção já fez merge, peça a mesma checagem de novo em main. Um artefato ganha de uma explicação plausível, porque você pode contestá-lo sem reproduzir a rodada inteira.

Para um diff pequeno em que você não confia por completo, [`/blast-radius`](../../skills/blast-radius/SKILL.md) acha o que ele poderia quebrar em outro lugar. Ele acha o único fato que torna a mudança segura e prova esse fato rodando código, não argumentando por ele.

<a id="vet-a-measured-number-with-benchmark-checklist"></a>

## Vete um número medido com `/benchmark-checklist`

Um número de antes e depois é a evidência mais fácil de errar por acidente. Um cache quente, um build de debug de um lado, ou trabalho que nunca rodou dentro da região cronometrada podem cada um produzir um speedup convincente. Antes de reportar ou agir sobre um número, digite:

```text
/benchmark-checklist vet the export speedup before it goes in the pr
```

[`/benchmark-checklist`](../../skills/benchmark-checklist/SKILL.md) faz sete perguntas e quer evidência de uma rodada para cada uma:

1. O que limita o número, e por que não é o dobro?
2. Cada lado rodou ajustado do jeito que produção roda?
3. O resultado quebra um limite físico, como banda de disco ou número de cores?
4. Alguma coisa deu erro ou devolveu saída errada?
5. Reproduz ao longo de rodadas alternadas, com mediana e faixa?
6. Importa de ponta a ponta, no caminho em que um usuário espera?
7. O trabalho de fato aconteceu dentro da região cronometrada?

O veredito volta como mais rápido, mais lento, sem diferença mensurável, ou inconclusivo, com a contagem de rodadas, a faixa e o limitador. Ele diz inconclusivo quando não consegue nomear o limitador ou um lado rodou sem ajuste. `/poteto-mode` já roda o checklist dentro dos playbooks Perf issue e Hillclimb, então você o digita você mesmo quando mediu alguma coisa fora deles, ou quando o número de outra pessoa parece bom demais. É a forma de trabalho do [princípio Explain the Number](../../skills/principle-explain-the-number/SKILL.md).

<a id="create-a-project-verification-skill"></a>

## Crie uma skill de verificação do projeto

O bullet de UI acima esconde um requisito real. O agente precisa de um jeito scriptado de dirigir o app. Se o projeto tem um, ótimo. Se não tem, rode:

```text
/create-verification-skill
```

[`/create-verification-skill`](../../skills/create-verification-skill/SKILL.md) entrevista o repositório, não você. Ele descobre o que um usuário toca, como o app sobe localmente, o que pode dirigi-lo (um harness existente primeiro, senão browser e CDP, um PTY, ou HTTP simples), que evidência prova o comportamento, e se duas instâncias podem rodar lado a lado. Ele só pergunta a você o que o código não consegue responder.

Ele escreve `.cursor/skills/verify-<app>/`, instruções voltadas ao agente com seções exatas Launch, Doctor, Drive, Evidence e Cleanup, uma seção Helpers para qualquer script que entregue, mais um mapa de funcionalidades em `features/` que indexa o que o app faz e qual resultado prova que cada funcionalidade funciona. A skill entrega um [exemplo trabalhado de mapa](../../skills/create-verification-skill/references/feature-map-example/) com um índice README e um arquivo por funcionalidade usando os quatro H2 obrigatórios. Antes de entregar, o gerador prova a skill uma vez de ponta a ponta: lançar, checagem de doctor, dirigir uma funcionalidade, capturar evidência, limpar, depois confirmar que a evidência sobreviveu à limpeza. Se essa prova falha, não use a saída.

Dali em diante, "verifique no app" é um passo que qualquer agente pode executar, neste repositório, sem conversa de setup. Nomeie no prompt quando quiser a prova numa forma específica:

```text
/poteto-mode build the bulk-archive action. use /verify-<app> to verify your changes and show me a video and screenshots as proof.
```

```text
/poteto-mode repro this with /verify-<app>. if it repros on main, fix it and show me a video as proof.
```

Quando a skill de verificação funciona, um [`/swarm`](../../skills/swarm/SKILL.md) pode partir uma passada completa por entrada do mapa de funcionalidades e agregar os resultados. Um swarm de verificadores também confirma um ganho de perf numa amostra grande o bastante, ou faz fuzz do app em busca de regressões antes de um PR sair.

Trate a skill de verificação como infraestrutura, não como algo de uma vez. Faça commit dela, para cada pessoa e cada agente do time dirigirem o app do mesmo jeito. Depois [construa a alavanca](../../skills/principle-build-the-lever/SKILL.md). Quando agentes continuam escrevendo scripts descartáveis para clicar pelo app, peça uma CLI de controle pequena que a skill chame no lugar. Agentes gastam menos tokens, e toda rodada fica repetível. Uma CLI que agentes usam bem tem estes traços:

- Poucos comandos componíveis, cada um fazendo trabalho real, em vez de muitos finos.
- Uma opção `--dry-run` em qualquer coisa destrutiva.
- Subcomandos que revelam funcionalidades aos poucos em vez de todas de uma vez.
- Mensagens de erro que dizem o que fazer no lugar.
- Texto rico de `--help`.
- Saída legível por máquina, como JSON.

Enquanto estiver nisso, torne o setup de dev repetível também: dados semeados, usuários de teste, e um comando que sobe o ambiente do mesmo jeito toda vez.

## Mantenha a skill de verificação honesta

Apps mudam, e mapas de funcionalidade ficam desatualizados. Rode isto pelo menos uma vez por dia, de preferência a partir de uma automation agendada para ninguém ter que lembrar:

```text
/maintain-verification-skill
```

[`/maintain-verification-skill`](../../skills/maintain-verification-skill/SKILL.md) audita a skill gerada: um leitor de fonte só de leitura por funcionalidade em paralelo, depois uma passada ao vivo que dirige toda funcionalidade mapeada. Termina em exatamente um de três desfechos. `clean` significa cobertura completa e nada para entregar. `changed` significa um PR de correções provadas, confinado ao próprio diretório da skill de verificação. `blocked` nomeia o bloqueio. Ela nunca edita código de produto. Se a passada ao vivo pega uma regressão de produto, ela reporta a regressão em vez de escondê-la com uma edição de doc.

<a id="prove-a-property-with-a-formal-verification-skill"></a>

## Prove uma propriedade com uma skill de verificação formal

Uma skill de verificação prova os caminhos que você dirige. Alguns bugs vivem em caminhos que ninguém dirige: dois retries que se sobrepõem, um lock que expira no meio de uma escrita, uma mudança de estado que chega fora de ordem. Testes raramente alcançam esses casos. Para código em que um bug desses é caro, rode:

```text
/create-formal-verification-skill
```

[`/create-formal-verification-skill`](../../skills/create-formal-verification-skill/SKILL.md) escolhe o alvo a partir do código: uma promessa que o código faz, onde uma quebra prejudica usuários e os testes raramente alcançam o caso que a quebra. Ele escolhe o alvo mais forte, não o mais fácil de verificar. Nomeie uma área ou um bug para começar ali:

```text
/create-formal-verification-skill the job lease and retry logic. a job must never run twice at once.
```

A pergunta escolhe a ferramenta. Se eventos podem acontecer numa ordem ruim, cabe um model checker sobre um modelo pequeno do desenho, e TLA+ é o default disso em qualquer linguagem. Se o código se comporta para toda entrada, cabe um verificador que roda sobre o código. Se nenhum verificador roda na sua linguagem, o agente diz isso e testa o código real com entradas geradas, não um modelo escrito à mão da função. Uma propriedade que precisa valer em todo tamanho pode precisar de uma prova. O agente diz qual ferramenta escolheu e por quê.

Ele verifica uma propriedade e mostra essa propriedade falhando numa variante quebrada do código, porque uma checagem que você nunca viu falhar não prova nada. Quando o código atual já quebra a propriedade, você recebe o contraexemplo como uma sequência curta de passos nos termos do seu código. A propriedade fica como declarada, então o achado continua um achado. Código de produto não muda a menos que você peça.

Ele escreve uma skill local ao projeto que diz ao próximo agente se uma mudança toca o código verificado, como rodar a checagem com um comando, e como distinguir um bug real de um erro de modelagem. Antes de entregar, o gerador segue essa skill uma vez numa mudança de rascunho que quebra a propriedade, e a checagem precisa pegá-la. A entrega diz o que foi verificado, com qual ferramenta e quais limites, o que a checagem achou, e o que ela não cobre. Uma passagem cobre o modelo ou o limite, não o sistema inteiro.

A skill também registra qual código cada checagem cobre e o commit em que a checagem casou pela última vez. Merges e refactors que pulam a skill podem deixar a checagem passando sobre uma descrição de código que já se foi. Depois deles, rode [`/maintain-formal-verification-skill`](../../skills/maintain-formal-verification-skill/SKILL.md). Ela atualiza a verificação a partir do código, roda de novo, mostra que cada checagem atualizada ainda pode falhar, e diz se cada falha é deriva na verificação ou um bug no código.

## Mostre o comportamento como statechart

Um contraexemplo em termos de modelo convence você. O PM ou o designer dono do comportamento precisa vê-lo nos termos dele. Rode:

```text
/statechart what the user sees when they edit a note offline
```

[`/statechart`](../../skills/statechart/SKILL.md) desenha um statechart Mermaid do que o usuário vê, gerado a partir de um modelo TLA+, para a figura e o modelo checado não poderem divergir. As regras de quem lê ("you never see Synced while you're offline") viram invariantes. O gráfico marca cada estado que quebra uma regra, e o relatório dá o caminho mais curto até ele nas palavras de quem lê. Antes da entrega, o agente reproduz cada caminho de bug no código real, para um erro de modelagem não chegar a quem lê como um bug. Ele também compila uma prova Lean 4 num flowchart de dependência de lemas e numa árvore de prova, marcando lacunas sem prova, passos que falham, código nativo e axiomas customizados.

## Abra o PR

```text
/poteto-mode open the pr. small ordered commits, evidence in the description.
```

O [playbook Opening a PR](../../skills/poteto-mode/playbooks/opening-a-pr.md) trabalha a partir de um worktree, rebaseia o trabalho em commits pequenos que podem pousar, limpa o diff, escreve um briefing de um minuto como corpo, e abre o PR pronto. Follow-ups empilhados ganham de uma branch que cresce.

## Leve o PR até pronto para merge com Babysit

Um PR aberto começa a juntar bloqueios na hora. Checagens falham, reviewers comentam, o trunk se move. Entregue essa agitação ao [playbook Babysit](../../skills/poteto-mode/playbooks/babysit.md):

```text
/poteto-mode babysit this pr. get it green.
```

Babysit observa o PR, com um watcher empacotado no GitHub ou na CLI do Origin quando ela está disponível, e toma os bloqueios em ordem: conflitos, depois threads de review, depois CI. Ele nunca faz rebase nem force-push. Um conflito ou uma base velha volta para você com a branch que precisa do rebase. A triagem de comentários é cética, porque pessoas e bots registram achados reais e ruído na mesma lista. Um achado real ganha uma correção, e ruído é dispensado com a refutação postada na thread. Quando tudo o que você quer é status, peça menor e o Babysit responde sem começar o loop:

```text
/poteto-mode check on pr 123. anything outstanding?
```

Babysit para em pronto para merge. Ele nunca faz merge, mesmo com tudo verde, porque merge é uma decisão diferente.

## Pouse a stack com Shipping

Verde não é o mesmo que seguro. Quando estiver pronto para pousar, diga:

```text
/poteto-mode land the stack.
```

O [playbook Shipping](../../skills/poteto-mode/playbooks/shipping.md) verifica cada PR de forma independente antes de armar qualquer coisa. Um agente novo por PR prova o comportamento ao vivo, e o agente que julga uma mudança nunca é o que a escreveu. Depois o Shipping pousa só a sequência verificada contígua a partir de baixo, um PR por vez pelo GitHub por default ou pelo Origin quando a CLI dele está disponível, e reporta o primeiro PR que quebra a cadeia. Um PR verificado sentado acima de um não verificado espera, porque fazer merge dele puxaria a lacuna para baixo.

Próximo: [Rode trabalho enquanto dorme](./07-overnight.md).
