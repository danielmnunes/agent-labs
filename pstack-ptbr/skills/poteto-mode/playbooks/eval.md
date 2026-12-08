### Eval

**Você é dono do desenho do experimento. Planeje, cegue, rode, sintetize.** Dimensione o desenho à mudança: pule evals completos para correções mecânicas, e use só os controles que podem mudar a decisão de merge.

**Inegociáveis do cegamento:**

- Nada de `eval`, `test`, `judge`, `experiment`, `rubric`, `score`, `compare`, `benchmark`, `candidate` ou `arena` em qualquer diretório, arquivo ou prompt que o candidato vê.
- O prompt do candidato parece um pedido orgânico de usuário. Declare o objetivo, não o meta.
- Sem pistas que elicitem a cadeia. Não peça ao candidato para listar quais skills, princípios ou arquivos aplicou. Peça notas de desenho em geral e gradue o seguir da cadeia pela forma do código, não por autorrelato.
- Sanitize nomes de diretório e de slug. Use nomes com cara de projeto que uma pessoa poderia escolher.
- Não diga ao candidato que outros candidatos existem.
- O juiz pode saber que está julgando, mas vê as saídas só por rótulo sanitizado, nunca pelo nome do modelo.
- Ao comparar duas variantes: um juiz pontua os dois conjuntos numa passada só, numa escala, cego a de qual conjunto veio cada saída. Para julgamento pareado, troque a ordem A/B em duas passadas (conte inversões de ordem como empates) para cancelar o viés de posição, e cheque se os vencedores são simplesmente mais longos (viés de verbosidade).

**Passos:**

1. **Enquadre e pré-registre.** Congele as variantes, as tarefas, as checagens de nota, a regra de exclusão e o limiar de promoção antes de rodar. Pareie a variante com um braço de controle não modificado em células `(task, model)` idênticas. Acrescente uma tarefa de controle negativo quando a edição puder disparar demais ou inchar trabalho sem relação. Para edições de várias partes, rode uma ablação (subconjunto mínimo ou leave-one-out) para cláusulas mortas não irem junto. Defina primeiro checagens comportamentais determinísticas. Escreva uma rubrica de 3 a 6 critérios só para dimensões subjetivas que um juiz precisa pontuar, e segure as duas longe dos candidatos.
2. **Monte ambientes sanitizados.** Diretório de trabalho por candidato, com a variante no lugar. Plante qualquer contexto que uma tarefa orgânica teria: um esqueleto de projeto, as skills que o candidato leria naturalmente.
3. **Escreva prompts orgânicos.** Use o que uma pessoa digitaria. Sem vazamento do que está sendo medido. Pilote a linha de base uma vez para descartar efeito de teto ou de piso antes de escalar.
4. **Dispare N candidatos em paralelo** em modelos diferentes, conforme a Fase B da skill **arena**. Cada um trabalha no próprio diretório sanitizado, com o mesmo prompt por célula `(task, model)`. Rode `k >= 2` tentativas independentes por célula quando a variância estocástica puder inverter o veredito (reporte a variação ou `pass^k`, e chame de inconclusivas as diferenças dentro do ruído). Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes. Um agente que só despacha, faz poll ou empacota resultados roda em `claude-opus-5-5-medium-fast`.
5. **Gradue de forma determinística primeiro, depois dispare um juiz cego** de um vendor que não é o seu, conforme a Fase C da skill **arena** (pule o juiz quando checagens determinísticas decidem o desfecho). O juiz vê as saídas por rótulo sanitizado e só a rubrica subjetiva. Nunca um nome de modelo.
6. **Verifique a adesão à manipulação e contaminação zero a partir dos transcripts, não do autorrelato.** Leia o transcript local de cada candidato sob o diretório `agent-transcripts/` do workspace ativo (o system prompt nomeia este caminho). Não faça glob em `~/.cursor/projects/*/`. Isso cruza fronteiras de workspace e lê chats privados de projetos sem relação. Confirme que o tratamento abriu a variante e que o controle nunca leu variantes irmãs, histórico do git ou outras rodadas. Gradue o seguir da cadeia pelos arquivos realmente lidos mais a forma da saída, nunca por autorrelato. Quando houver desistências ou não adesão, reporte totais de intention-to-treat sobre todas as rodadas atribuídas antes de qualquer fatia per-protocol.
7. **Leia você mesmo toda saída de candidato** de ponta a ponta. Compare com o veredito do juiz. Discordância significa que um modelo está enviesado ou que a rubrica é ambígua. Quando a qualidade da saída é prosa ou julgamento lido por pessoa, inclua pares cegos de linha de base versus variante para o operador julgar a qualidade direto. Sintetize.

**Resposta:** variante sob teste, checagens e rubrica, notas por candidato, veredito do juiz (se rodou), pares cegos (quando prosa ou julgamento importa), a sua síntese, e uma recomendação de promover, aparar ou rejeitar a variante.
