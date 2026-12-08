---
name: benchmark-checklist
description: "Vete uma medição de performance (limitador, ajuste, limites, erros, repetibilidade, relevância, e se o trabalho aconteceu) antes de reportar ou agir sobre ela. Use quando você roda um benchmark ou reporta um ganho ou uma regressão que mediu."
disable-model-invocation: true
---

# Checklist de benchmark

Use isto quando você produz um número de performance: o antes e depois de um PR, uma alegação de regressão, um harness de hillclimb, ou uma escolha de biblioteca ou de config. Responda cada pergunta com evidência de uma rodada, não com um palpite sobre o código.

Para uma estimativa rápida que a pessoa pediu, uma rodada basta. Ainda cheque as perguntas 4 e 7, e diga que é uma rodada. Pule o resto a menos que essa rodada pareça errada. Uma escolha entre opções nunca é uma estimativa.

## Antes de rodar qualquer coisa

- Escreva a alegação que você espera fazer, nas palavras que entregaria ("a exportação fica 30% mais rápida no p50 no dataset de 60 mil linhas"). As perguntas testam essa frase.
- Leia o script de medição. Note o que ele cronometra, conta e ignora.
- Cheque a carga média com `uptime` e a contagem de núcleos com `nproc`. Se a máquina está ocupada, descubra o que está rodando. Se você não consegue parar, intercale os lados para os dois verem o mesmo ruído, e diga isso no relatório.

## As perguntas

1. **Por que não o dobro?** Nomeie o limitador. Faça profile numa rodada que você não reporta, porque profilers e tracers deixam o trabalho mais lento. Use CPU por processo (`top`, `pidstat`), um profiler de runtime (`node --cpu-prof`, `py-spy`, `perf`), espera de I/O, e contagens de syscall (`strace -c` no Linux), depois mapeie o ponto quente ao fonte. Olhe o gerador de carga também: se ele satura primeiro, você mediu o gerador de carga. Se uma mudança não moveu o número, o limitador explica por quê, então encontre-o antes de chamar a mudança de inútil.
2. **Estava ajustado?** Rode cada lado do jeito que produção roda: builds de release, flags e env de produção, batching e configurações de transação, pools de conexão, caches tão quentes ou frios quanto produção vê, e as mesmas versões e dados. Se um lado roda nos padrões, você comparou configurações, não implementações. Um limitador que é uma configuração (um commit por linha, um build de debug, um índice faltando) significa que esse lado não está ajustado. Ajuste e meça de novo antes de escolher um vencedor. Se você não consegue ajustar, não escolha um vencedor dessa rodada. Quando a pessoa está escolhendo o que adotar, estreitar a alegação ao código como ele entrega hoje não conserta isto, porque ela adota a opção, não as configurações de hoje.
3. **Quebrou limites?** Faça a conta. Compare bytes por segundo com a banda de disco e de rede, operações por segundo vezes o custo por operação com os seus núcleos, e o tempo economizado com o tempo que o pedaço mudado levava. Remover um pedaço que toma 10% da rodada pode deixar a rodada no máximo cerca de 11% mais rápida. Um resultado além de um limite mediu outra coisa que não o trabalho, como um cache, um no-op ou um bug.
4. **Errou?** Conte falhas e respostas que não são sucesso, e cheque que as saídas estão corretas, não só presentes. Rejeições costumam ser rápidas, e timeouts e retentativas são lentos. Se o script não conta erros, acrescente a contagem.
5. **Reproduz?** Rode cada lado pelo menos 5 vezes, alternando (A, B, A, B, e assim por diante) para aquecimento, inicialização preguiçosa, caches e deriva não favorecerem nenhum. Reporte a mediana e a faixa. Uma diferença menor que a variação entre rodadas não é diferença mensurável. Quando a chamada é apertada, use um teste de soma de postos ou as estatísticas do próprio harness.
6. **Importa?** Ao lado de qualquer micro resultado, meça o caminho de ponta a ponta que uma pessoa espera, com tamanhos de dado e concorrência realistas, e reporte o micro resultado como uma fatia do todo. Um helper que toma 1% de um request pode deixar o request no máximo 1% mais rápido, por mais rápido que o helper fique.
7. **Aconteceu mesmo?** Confirme que o trabalho rodou dentro da região cronometrada: o request chegou ao servidor, as linhas foram escritas, os bytes foram lidos, e o código usou o resultado. Código preguiçoso (generators que ninguém itera, promises que ninguém espera, resultados que o JIT pode descartar) e timeouts produzem números para trabalho que nunca aconteceu.

## Relatório

- Comece pelo veredito: mais rápido, mais lento, sem diferença mensurável, ou inconclusivo.
- Dê o número com a unidade, a contagem de rodadas, a faixa e o limitador. Por exemplo, "p50 41 ms → 33 ms, mediana de 7 rodadas por lado, faixa de 32 a 35 ms depois, limitado pelo parse de JSON num núcleo."
- Chame o veredito de inconclusivo quando você alega uma diferença mas não consegue nomear o limitador, quando um lado rodou sem ajuste, ou quando você não conseguiu checar as perguntas 4 e 7. Nomeie a lacuna.
- Mantenha o corpo de um PR num número primário. Ponha as rodadas, a faixa e a evidência do limitador num artefato ou arquivo de notas com link.

## Outro material de performance

- Vete a linha de base do playbook **Perf issue** antes de o playbook planejar a partir dela, e todo número depois disso.
- Vete o harness do playbook **Hillclimb** antes de ele ser congelado. O harness congelado então imprime contagens de erro e de trabalho, então cada manter-ou-reverter checa as perguntas 4 e 7 de graça.
