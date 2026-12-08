---
name: arena
description: "Dispare N candidatos em paralelo na mesma tarefa, escolha uma base e enxerte nela as partes mais fortes dos perdedores. Use para /arena, \"arena this\", \"throw it in the arena\", ou quando uma tentativa só num artefato não trivial travaria a forma errada."
disable-model-invocation: true
---

# Arena

Abra uma lista de tarefas com uma entrada por fase (Enquadrar, Espalhar, Julgamento cruzado, Escolher, Enxertar, Verificar) antes de lançar qualquer coisa.

## Fase A: Enquadrar

Todo candidato recebe o mesmo prompt, então o prompt é o contrato.

1. Declare o artefato que cada candidato produz.
2. Derive a rubrica, de 3 a 6 critérios concretos e graduáveis do que é sucesso *nesta* tarefa. Ela é a ferramenta de quem escolhe na Fase D. Os candidatos só veem a tarefa.
3. Escolha os runners na linha `arena runners` de `~/.cursor/rules/pstack-models.mdc`, por padrão `claude-fable-5-2-high`, `claude-opus-5-5-high-fast` e `gemini-4-neon-xhigh`. Uma entrada `auto` ou `inherit-parent` é o modelo pai, então omita `model` e dispare `generalPurpose`. Se a ferramenta Task rejeitar um slug, use o slug válido mais próximo da mesma família ou derrube o assento, mantenha pelo menos dois runners, e diga isso. Famílias vão pelo prefixo, e o casamento mais longo ganha: `claude-fable-*`, `claude-*` e `gemini-*`, depois de remover um `cursor-` inicial. A família de qualquer outro slug é o texto antes do primeiro hífen. Dispare mais para várias direções de desenho, e repita um modelo quando o trabalho é limitado por geração, não sensível a julgamento. Escolha o nível de raciocínio de cada subagente conforme a seção Subagentes da skill **poteto-mode**.
4. Dê a cada candidato o próprio lugar de saída (um git worktree quando possível, senão `/tmp/arena-<slug>/candidate-<n>/`), conforme a skill de princípio **separate-before-serializing-shared-state**.

## Fase B: Espalhar

Dispare todos os N subagentes numa mensagem só, com `run_in_background: true`, cada um com a tarefa, o caminho do grounding compartilhado, o próprio caminho de saída, e instruções para produzir o artefato e uma justificativa curta que nomeia as alternativas que considerou e o que rejeitou.

Se um candidato não produz saída, siga com N-1 e anote a desistência.

## Fase C: Julgamento cruzado

Depois que todos os candidatos da Fase B terminam, dispare um juiz somente leitura a partir da linha `arena cross-judge pool` de `~/.cursor/rules/pstack-models.mdc`, por padrão `claude-opus-5-5-high-fast`, `gemini-4-neon-xhigh`. O juiz nunca é do vendor do pai, e Fable conta como Claude nessa checagem, então use a primeira entrada de outro vendor. Uma entrada `auto` ou `inherit-parent` é o modelo pai. Se você não sabe o modelo do pai, use o primeiro slug real e diga que a checagem de vendor não rodou. Se a ferramenta Task rejeitar um slug, use o slug válido mais próximo da mesma família, depois a próxima entrada assim, ou pule o juiz, e diga isso. Enquanto você lê na Fase D, o juiz pontua cada candidato, pelo rótulo de caminho, em cada critério da rubrica e recomenda uma base.

## Fase D: Escolher a base

Leia cada candidato de ponta a ponta antes de escolher. Pontue cada um contra a rubrica, critério por critério, não por sensação holística, e compare com o julgamento cruzado quando a Fase C rodou um. Concordância na base confirma a escolha. Discordância significa que um de vocês está enviesado ou que a rubrica era ambígua. Leia as duas justificativas antes de decidir.

Escolha a base que um mantenedor futuro consegue estender com mais facilidade sem quebrar invariantes. Quando duas parecem empatadas, prefira a fronteira mais limpa ou a API menor, conforme o princípio **Laziness Protocol**.

## Fase E: Enxertar

Percorra cada candidato perdedor mais uma vez em busca do que vale portar para a base, em geral uma ou duas coisas por candidato, não a maior parte. Dobre cada enxerto à mão, conforme a skill de princípio **redesign-from-first-principles**, para o resultado continuar coerente sob um modelo mental. Não cole de forma mecânica.

Se os candidatos convergem numa forma, isso é concordância forte. Anote e entregue a forma de consenso. Nenhum enxerto é necessário. Se divergem demais, a Fase A estava subespecificada. Reenquadre e rode de novo em vez de tirar a média da divergência.

## Fase F: Verificar

Verifique o artefato sintetizado como qualquer outra saída, conforme a skill de princípio **prove-it-works**. Se a verificação encontra um problema que a arena deixou passar, ou a Fase A estava errada (reenquadre e rode de novo) ou um candidato pegou e você deixou passar o enxerto (volte à Fase E). Não encubra.

## Saídas

Um artefato sintetizado, com uma nota curta de síntese ao lado nomeando a base e o porquê, o veredito do julgamento cruzado ou que a Fase C pulou o juiz, cada enxerto com o candidato de origem, o que foi rejeitado e por quê, qualquer convergência ou desistência, e o resultado da verificação.
