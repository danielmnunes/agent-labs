---
name: diagnosing-bugs
description: Loop de diagnóstico para bugs difíceis e regressões de performance. Use quando o usuário disser "diagnose"/"debug this", ou relatar algo quebrado/que lança erro/que falha/que está lento.
---

# Diagnosticando bugs

Uma disciplina para bugs difíceis. Pule fases só quando explicitamente justificado.

Ao explorar a codebase, leia `GLOSSARY.md` (se existir) para obter um modelo mental claro dos módulos relevantes, e confira os ADRs da área que você está tocando.

## Redija

Esta skill faz você mostrar comandos, saídas e artefatos capturados. **Redija todo segredo primeiro**: escreva `<REDACTED>` no lugar. Construa loops contra variáveis de ambiente, para que a credencial fique no ambiente em vez de no que você mostra. Artefatos capturados carregam cabeçalhos de auth: cite apenas as linhas que carregam o sinal.

Se a saída redigida não bastar para diagnosticar o bug, diga isso e pergunte ao usuário.

## Fase 1: Construa um loop de feedback

**Esta é a skill.** Todo o resto é mecânico. Se você tem um sinal **apertado** de passa/falha para o bug (um que fica vermelho _neste_ bug), você vai achar a causa; bisseção, teste de hipóteses e instrumentação apenas o consomem. Se você não tem, nenhuma quantidade de olhar para o código vai te salvar.

Gaste esforço desproporcional aqui. **Seja agressivo. Seja criativo. Recuse-se a desistir.**

### Formas de construir um, nesta ordem aproximada

1. **Teste que falha** na costura que alcança o bug: unit, integration, e2e.
2. **Script curl / HTTP** contra um dev server rodando.
3. **Invocação de CLI** com uma entrada de fixture, comparando stdout contra um snapshot sabidamente bom.
4. **Script de navegador headless** (Playwright / Puppeteer) que dirige a UI e verifica DOM/console/network.
5. **Replay de um trace capturado.** Salve uma requisição de rede / payload / log de eventos real em disco; rode-o de novo pelo caminho de código isolado.
6. **Harness descartável.** Suba um subconjunto mínimo do sistema (um serviço, dependências mockadas) que exercita o caminho de código do bug com uma única chamada de função.
7. **Loop de propriedade / fuzz.** Se o bug é "às vezes a saída está errada", rode 1000 entradas aleatórias e procure o modo de falha.
8. **Harness de bisseção.** Se o bug apareceu entre dois estados conhecidos (commit, dataset, versão), automatize "suba no estado X, confira, repita" para poder rodar `git bisect run`.
9. **Loop diferencial.** Rode a mesma entrada na versão antiga vs nova (ou em duas configs) e compare as saídas.
10. **Script bash HITL.** Último recurso. Se um humano precisa clicar, dirija _ele_ com `scripts/hitl-loop.template.sh` para que o loop continue estruturado. A saída capturada volta para você.

Construa o loop de feedback certo, e o bug está 90% corrigido.

### Aperte o loop

Trate o loop como um produto. Uma vez que você tem _um_ loop, **aperte**:

- Consigo torná-lo mais rápido? (Cache de setup, pular init não relacionado, estreitar o escopo do teste.)
- Consigo tornar o sinal mais nítido? (Verifique o sintoma específico, não "não crashou".)
- Consigo torná-lo mais determinístico? (Fixe o tempo, semeie o RNG, isole o filesystem, congele a rede.)

Um loop instável de 30 segundos é quase tão ruim quanto nenhum loop; um determinístico de 2 segundos é apertado, um superpoder de debugging.

### Bugs não determinísticos

O objetivo não é um repro limpo, mas uma **taxa de reprodução maior**. Repita o gatilho 100×, paralelize, adicione estresse, estreite janelas de timing, injete sleeps. Um bug que falha 50% das vezes é debugável; 1% não é, então continue elevando a taxa até ficar debugável.

### Quando você genuinamente não consegue construir um loop

Pare e diga isso explicitamente. Liste o que tentou. Peça ao usuário: (a) acesso ao ambiente que o reproduz, (b) um artefato capturado e redigido (arquivo HAR, dump de log, core dump, gravação de tela com timestamps), ou (c) permissão para adicionar instrumentação temporária em produção. **Não** prossiga para hipóteses sem um loop.

### Critério de conclusão: um loop apertado que fica vermelho

A Fase 1 termina quando o loop está **apertado** e **capaz de ficar vermelho**: você consegue nomear **um comando** (um caminho de script, uma invocação de teste, um curl) que você **já rodou ao menos uma vez** (mostre a invocação e a saída, redigidas), e que é:

- [ ] **Capaz de ficar vermelho**: ele dirige o caminho real de código do bug e verifica o **sintoma exato do usuário**, então pode ficar vermelho neste bug e verde quando corrigido. Não "roda sem erro"; precisa ser capaz de _pegar este bug específico_.
- [ ] **Determinístico**: mesmo veredito a cada execução (bugs instáveis: uma taxa de reprodução alta e fixada, conforme acima).
- [ ] **Rápido**: segundos, não minutos.
- [ ] **Executável por agente**: você consegue rodá-lo sem supervisão; humano no loop só via `scripts/hitl-loop.template.sh`.

Se você se pegar lendo código para montar uma teoria antes deste comando existir, **pare: saltar direto para uma hipótese é exatamente a falha que esta skill previne.** Sem comando capaz de ficar vermelho, sem Fase 2.

## Fase 2: Reproduza + minimize

Rode o loop. Veja-o ficar vermelho quando o bug aparece.

Confirme:

- [ ] O loop produz o modo de falha que o **usuário** descreveu, não uma falha diferente que por acaso está por perto. Bug errado = correção errada.
- [ ] A falha é reproduzível em múltiplas execuções (ou, para bugs não determinísticos, reproduzível a uma taxa alta o bastante para depurar contra ela).
- [ ] Você capturou o sintoma exato (mensagem de erro, saída errada, timing lento) para que as fases seguintes possam verificar se a correção realmente o endereça.

### Minimize

Uma vez vermelho, encolha o repro para o **menor cenário que ainda fica vermelho**. Corte entradas, chamadores, config, dados e passos **um de cada vez**, rodando o loop de novo após cada corte, e mantenha só o que é load-bearing para a falha.

Por que se importar: um repro mínimo encolhe o espaço de hipóteses na Fase 3 (menos peças móveis restantes para suspeitar) e vira o teste de regressão limpo na Fase 5.

Pronto quando **todo elemento restante é load-bearing**: remover qualquer um deles faz o loop ficar verde.

Não prossiga até ter reproduzido **e** minimizado.

## Fase 3: Levante hipóteses

Gere **3–5 hipóteses ranqueadas** antes de testar qualquer uma. Gerar uma hipótese única ancora na primeira ideia plausível.

Cada hipótese deve ser **falseável**: declare a previsão que ela faz.

> Formato: "Se <X> é a causa, então <mudar Y> fará o bug desaparecer / <mudar Z> o piorará."

Se você não consegue declarar a previsão, a hipótese é um palpite: descarte ou afie.

**Mostre a lista ranqueada ao usuário antes de testar.** Ele muitas vezes tem conhecimento de domínio que reordena na hora ("acabamos de fazer deploy de uma mudança no #3"), ou conhece hipóteses que já descartou. Checkpoint barato, grande economia de tempo. Não bloqueie nisso; siga com seu ranking se o usuário estiver AFK.

## Fase 4: Instrumente

Cada sonda deve mapear para uma previsão específica da Fase 3. **Mude uma variável de cada vez.**

Preferência de ferramentas:

1. **Debugger / inspeção no REPL** se o ambiente suportar. Um breakpoint vale mais que dez logs.
2. **Logs direcionados** nas fronteiras que distinguem hipóteses.
3. Nunca "logar tudo e dar grep".

**Marque todo log de debug** com um prefixo único, ex.: `[DEBUG-a4f2]`. A limpeza no final vira um único grep. Logs sem marca sobrevivem; logs marcados morrem.

**Ramo de perf.** Para regressões de performance, logs geralmente estão errados. Em vez disso: estabeleça uma medição de baseline (harness de timing, `performance.now()`, profiler, plano de consulta), depois faça bisseção. Meça primeiro, corrija depois.

## Fase 5: Correção + teste de regressão

Escreva o teste de regressão **antes da correção**, mas só se houver uma **costura correta** para ele.

Uma costura correta é aquela em que o teste exercita o **padrão real do bug** como ele ocorre no call site. Se a única costura disponível for rasa demais (teste de um único chamador quando o bug precisa de múltiplos chamadores, teste unitário que não replica a cadeia que disparou o bug), um teste de regressão ali dá falsa confiança.

**Se não existir costura correta, isso em si é a descoberta.** Anote. A arquitetura da codebase está impedindo o bug de ser travado. Sinalize isso para a próxima fase.

Se existir uma costura correta:

1. Transforme o repro minimizado em um teste que falha nessa costura.
2. Veja-o falhar. Se você forçou o vermelho mutando código ou uma fixture, faça `diff` contra uma cópia pristina para provar que a mutação pegou antes de confiar nela.
3. Aplique a correção.
4. Veja-o passar.
5. Rode de novo o loop de feedback da Fase 1 contra o cenário original (não minimizado).

## Fase 6: Limpeza

Obrigatório antes de declarar concluído:

- [ ] O repro original não reproduz mais (rode o loop da Fase 1 de novo)
- [ ] O teste de regressão passa (ou a ausência de costura está documentada)
- [ ] Toda instrumentação `[DEBUG-...]` removida (dê `grep` no prefixo)
- [ ] Protótipos descartáveis apagados (ou movidos para um local de debug claramente marcado)
- [ ] A hipótese que se revelou correta está declarada na mensagem do commit / PR, para que o próximo debugger aprenda
