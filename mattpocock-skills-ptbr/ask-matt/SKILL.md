---
name: ask-matt
description: Pergunte qual skill ou fluxo se encaixa na sua situação. Um roteador sobre as skills deste repositório.
disable-model-invocation: true
---

# Pergunte ao Matt

Você não lembra de todas as skills, então pergunte.

Antes de afirmar o que uma skill faz ou recomendar pular um passo, leia o SKILL.md daquela skill: os resumos aqui servem apenas para orientação.

Um **fluxo** é um caminho pelas skills. A maioria dos caminhos corre ao longo de um **fluxo principal**, e duas **rampas de entrada** se juntam a ele. Todo o resto é standalone, ou uma camada de vocabulário que roda por baixo.

## O fluxo principal: ideia → entrega

A rota que a maior parte do trabalho percorre. Você tem uma ideia e quer vê-la construída.

1. **`/grill-with-docs`** afia a ideia por entrevista. Comece aqui sempre que estiver **trabalhando em um diretório de trabalho**: ele mantém estado, retendo o que aprende em `GLOSSARY.md` e ADRs. (Sem diretório de trabalho? Use `/grill-me`, coberto em Standalone. Ambos rodam a mesma primitiva `/grilling`; `grill-with-docs` é o que deixa rastro documental, o que o torna o melhor dos dois sempre que há um repositório onde deixar esse rastro.)
2. **Ramificação: você consegue resolver todas as perguntas na conversa?** Se uma pergunta precisa de uma resposta executável (estado, lógica de negócio, uma UI que você precisa ver), desvie por um protótipo, conectado por **`/handoff`** nos dois sentidos (um protótipo vive em seu próprio diretório, que é exatamente para o que serve `/handoff`; veja Fronteiras de fase):
   - **`/handoff`** para fora, e então abra uma sessão nova apontada para aquele arquivo,
   - **`/prototype`** para responder à pergunta com código descartável,
   - **`/handoff`** de volta com o que você aprendeu, e referencie isso na thread original da ideia.
3. **Ramificação: esta construção é multi-sessão?**
   - **Sim** → **`/to-spec`** (transforme a thread em um spec), depois **`/to-tickets`** para dividi-la em tickets tracer-bullet, cada um declarando suas **arestas de bloqueio**. Depois trabalhe os tickets de um dos dois modos:
     - **`/implement`** por ticket, dando **`/clear`** no contexto entre cada um. Em um tracker local isso é um arquivo por ticket em `.scratch/<feature>/issues/`, trabalhados à mão começando pelos bloqueadores; em um tracker real as arestas viram links nativos de bloqueio, então qualquer ticket cujos bloqueadores terminaram pode ser pego. Cada execução precisa apenas do seu ticket e do spec, então o contexto da anterior é descartável.
     - **`/implement-spec`** para o spec inteiro em uma execução. Ele lê os tickets como um **grafo de tarefas**, roda subagentes implementadores em paralelo pela **fronteira** pronta e entrega tudo em um **branch de integração**. Use quando preferir orquestrar a construção em vez de conduzir cada ticket você mesmo.
   - **Não** → **`/implement`** aqui mesmo, na mesma janela de contexto.

   De qualquer modo, o código é construído conduzindo **`/tdd`** (uma fatia red-green por vez) e encerra com **`/code-review`**, um review de dois eixos (Padrões + Spec) do diff. `/implement` roda os dois por ticket; os implementadores do `/implement-spec` conduzem `/tdd` cada um, e ele roda um único `/code-review` sobre o branch de integração. Use **`/tdd`** sozinho quando quiser construir um comportamento concreto guiado por testes sem um spec completo, e **`/code-review`** sozinho sempre que quiser revisar um branch ou PR contra um ponto fixo.

   Quando o trabalho sobe como pull request, **`/pr`** molda o corpo: o menor visual que mostra a mudança, evidência de antes/depois de que funciona, e uma classificação de porta de mão única ou mão dupla. É model-invoked, então o agente recorre a ela sempre que escreve um PR.

4. **`/retro`** fecha o loop. Depois de uma construção, e especialmente de uma que saiu dos trilhos, ele revisita a sessão e sugere mudanças no **ambiente** do agente, não no código: ponteiros de navegação, verificações automatizadas, os padrões de código que `/code-review` aplica, arquivos de direcionamento, ferramental. Erros mecânicos viram checagens determinísticas; decisões de julgamento viram padrões de código. A próxima construção então parte de um ambiente melhor.

### Higiene de contexto

Mantenha os passos 1–3 em **uma única janela de contexto ininterrupta** (não compacte nem limpe antes de `/to-tickets`) para que o grilling, o spec e os tickets se construam sobre o mesmo raciocínio. Cada `/implement` então começa do zero, trabalhando a partir do ticket e do seu spec. Rode `/retro` na sessão sobre a qual ele está olhando, antes de limpar; depois de limpar, aponte-o para o log daquela sessão.

O limite para isso é a **[smart zone](https://www.aihero.dev/ai-coding-dictionary/smart-zone)**: a janela (cerca de 150k tokens em modelos state-of-the-art) dentro da qual o modelo ainda raciocina com nitidez. Se uma sessão se aproximar dela antes de `/to-tickets`, não siga em frente degradado; rode `/compact` na fronteira de fase mais próxima e continue (veja Fronteiras de fase).

## Rampas de entrada

Uma situação de partida que gera trabalho e então se junta ao fluxo principal.

- **Bugs e pedidos se acumulando** → **`/triage`**. Ele move issues pelos papéis de triagem e produz issues prontas para agente, que **`/implement`** pega depois.

  A triagem é só para issues que **você não criou**: relatos de bug, pedidos de funcionalidade que chegam, qualquer coisa que chegue crua. Tickets que `/to-tickets` produziu já estão prontos para agente, então **não os trie**.

- **Algo está quebrado** → **`/diagnosing-bugs`**. Para os difíceis: o bug que resiste a um primeiro olhar, o flake intermitente, a regressão que entrou entre dois estados sabidamente bons. Ele se recusa a teorizar até ter um **loop de feedback** apertado (um comando que já fica vermelho *neste* bug), então corrige com um teste de regressão. Uma vez aplicada a correção, rode **`/retro`** na mesma sessão para perguntar o que teria evitado o bug; quando a descoberta real é que não há uma boa costura para travá-lo, isso é trabalho para **`/improve-codebase-architecture`**.

- **Um esforço enorme e nebuloso: um projeto greenfield ou uma construção de funcionalidade gigante, grande demais para uma sessão** → **`/wayfinder`**, o fluxo mais exigente cognitivamente daqui. Quando o caminho daqui até o destino ainda não está visível, ele traça um **mapa compartilhado** de **tickets de decisão** no issue tracker e resolve um de cada vez, produzindo **decisões, não entregáveis**, até a névoa recuar e o caminho ficar claro. Onde **`/grill-with-docs`** afia uma ideia que cabe em uma sessão, wayfinder é para a ideia que não cabe, e é mais lento e denso, então guarde-o exatamente para isso, nunca para uma funcionalidade bem delimitada.

  Quando o mapa clareia, **ele faz handoff, não constrói**: junte-se ao fluxo principal em **`/to-spec`**, que colapsa as decisões linkadas do mapa em um plano construível, depois `/to-tickets` e `/implement` como de costume. Colocar o mapa direto em `/implement` pula esse colapso e joga fora o detalhe linkado, então vá direto para `/implement` só quando o esforço tiver se revelado genuinamente pequeno.

## Saúde da codebase

Não é trabalho de funcionalidade, é só manutenção.

- **`/improve-codebase-architecture`** roda sempre que você tem um momento livre para manter a codebase boa de operar por agentes. Ele traz à tona **oportunidades de aprofundamento**; escolher uma _gera uma ideia_ que você pode levar ao fluxo principal em `/grill-with-docs`. É o levantamento que encontra os candidatos; **`/codebase-design`** (abaixo) é a bancada onde você projeta o escolhido.

## Vocabulário por baixo

Duas referências model-invoked que rodam *por baixo* das outras skills, cada uma fonte única de verdade para o seu vocabulário. Recorra a elas diretamente quando as **palavras**, e não o processo, forem o problema; ou deixe as skills acima puxá-las.

- **`/domain-modeling`**: afie a linguagem de *domínio* do projeto: questione um termo vago, resolva uma palavra sobrecarregada ("account" fazendo três trabalhos), registre uma decisão difícil de reverter como ADR. É a disciplina ativa que `/grill-with-docs` conduz para manter `GLOSSARY.md` um glossário limpo.
- **`/codebase-design`** é o vocabulário de módulos profundos (module, interface, depth, seam, adapter, leverage, locality) para projetar a *forma* de um módulo: muito comportamento atrás de uma interface pequena em uma seam limpa. `/tdd` e `/improve-codebase-architecture` falam essa língua.

## Fronteiras de fase

Uma **fase** é um pedaço de trabalho dentro de uma sessão: o grilling, a implementação, o QA. Na **fronteira** entre duas delas você tem cinco opções, e escolher entre elas é a decisão mais nebulosa de todo este mapa:

- **Continuar**: ficar onde está. Não custa nada, não perde nada.
- **`/clear`**: esvaziar a janela, quando nada aqui importa para o que vem a seguir.
- **`/handoff`** escreve um arquivo markdown portátil. Estreito: só para um **novo harness**, um **novo diretório**, um **colega**, ou para bifurcar uma tarefa paralela **no meio da fase**. O que ele compra é portabilidade.
- **Subagente**: mandar uma tarefa bem delimitada para a própria janela e receber um relatório de volta.
- **`/compact`** comprime este contexto e semeia uma sessão nova com ele. O **padrão**, na base da árvore em vez de no primeiro alcance.

Leia [PHASE-BOUNDARIES.md](PHASE-BOUNDARIES.md) para a árvore ordenada: as cinco perguntas, o raciocínio por trás de cada ramo, e por que o custo da fonte primária faz de **Continuar** a opção a descartar primeiro. Tome a decisão **na** fronteira; no meio da fase, continue ou reparta o resto em subagentes.

## Standalone

Totalmente fora do fluxo principal.

- **`/grill-me`**: a mesma entrevista implacável de `/grill-with-docs`, mas **stateless**: não salva nada localmente nem constrói um `GLOSSARY.md`. Recorra a ela quando **não estiver trabalhando em um diretório de trabalho** (afiando um plano, um design, um texto, qualquer coisa sem um repositório embaixo). Se você está em um diretório de trabalho, use `/grill-with-docs`: ela roda a mesma entrevista e deixa rastro documental, então é estritamente melhor.
- **`/grilling`** é a primitiva de entrevista em si: rodadas, a fronteira, fatos são trabalho do agente e decisões são suas. `/grill-me` e `/grill-with-docs` são as duas formas nomeadas de entrar nela, e `/triage`, `/wayfinder` e `/improve-codebase-architecture` a rodam internamente. Recorra a ela diretamente só quando quiser a entrevista sem nenhum invólucro em volta.
- **`/prototype`** é um programinha descartável que responde a uma pergunta de design: este modelo de estado parece certo, ou como esta UI deveria parecer. Descartável é uma restrição sobre como o código é escrito, não uma promessa de destruí-lo: a resposta se incorpora ao código real, e o protótipo em si é mantido como **fonte primária** em um branch `prototype/<name>` saído da main, apontado a partir da issue de implementação. É o desvio do passo 2 do fluxo principal, mas recorra a ele sempre que uma pergunta de design for difícil de resolver no papel.
- **`/research`**: delegue a leitura braçal a um **agente em background**: ele investiga uma pergunta contra **fontes primárias**, e então deixa um arquivo Markdown com citações no repositório. Continue trabalhando enquanto ele lê. O arquivo que ele produz é algo para levar *para dentro* do fluxo principal em `/grill-with-docs`, já que a pesquisa alimenta o raciocínio em vez de substituí-lo.
- **`/to-questionnaire`** entra quando o que te bloqueia não está na sua cabeça nem na codebase, mas na de **outra pessoa**, e escreve para ela um questionário a preencher. É o inverso de `/grill-me`: em vez de entrevistar você sobre o assunto, ele entrevista você sobre o **envio** (para quem vai, o que você precisa de volta) e mira as perguntas na lacuna. O que volta é material para `/grill-with-docs` ou `/to-spec`.
- **`/wizard`** é para os passos que só um **humano** consegue dar: provisionar infraestrutura, configurar credenciais ou segredos de CI, clicar por um dashboard de terceiros desconhecido, rodar uma migração ou cutover pontual. Ele gera um script bash interativo que abre cada URL, captura cada valor e escreve em `.env` e nos secrets do GitHub, para que o procedimento pare de ser algo que você reexplica a um agente toda vez. Model-invoked, então o agente recorre a ele no momento em que bate em um muro que só você consegue ultrapassar. Se o agente pudesse simplesmente fazer sozinho, ele deveria; isto é para quando um humano está genuinamente no loop.
- **`/wait-what`** é o corretivo para uma mensagem que não chegou bem. Use-a no meio da conversa, dentro de qualquer outra skill, e o agente reapresenta o que acabou de dizer com o contexto que faltava, em português claro, usando o vocabulário do `GLOSSARY.md`. Ela funciona depois do fato; `/grill-with-docs` é a cura antecipada, porque uma linguagem comum acordada cedo é o que impede o jargão de chegar.
- **`/teach`**: aprenda um conceito ao longo de várias sessões, usando o diretório atual como espaço de trabalho com estado.
- **`/writing-for-agents`** é a referência para escrever documentos que agentes consomem: skills, AGENTS.md, docs apontados.

## Pré-requisito

**`/setup-matt-pocock-skills`**: rode antes do seu primeiro fluxo de engenharia para configurar o issue tracker, os labels de triagem e o layout de docs que as outras skills assumem. Issue trackers customizados também funcionam.
