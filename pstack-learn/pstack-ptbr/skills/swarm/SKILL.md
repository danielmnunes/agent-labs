---
name: swarm
description: "Espalhe N workers em paralelo, esvazie-os e devolva um relatório. Use para /swarm, \"swarm this\", ou cobertura paralela, corridas, gauntlets e exploração."
disable-model-invocation: true
---

# Swarm

## Começo

Abra uma lista de tarefas com uma entrada por fase antes de lançar qualquer coisa.

1. Enquadrar
2. Espalhar
3. Agregar
4. Relatar

## Fase A: Enquadrar

1. Declare o predicado de pronto e o artefato ou relatório que o swarm precisa devolver.
2. Escolha a forma. Particione em fatias, corra N workers no mesmo brief, ou misture os dois. Para uma corrida ou forma mista, declare `first pass`, `rank all` ou `best-of` antes de disparar.
3. Escolha o modelo do worker na linha `swarm workers` de `~/.cursor/rules/pstack-models.mdc`. Se a regra ou essa linha faltar, use `claude-opus-5-5-high-fast`. Para `auto` ou `inherit-parent`, omita `model` para os workers rodarem no modelo pai. Se a ferramenta Task rejeitar um slug, use o padrão e diga isso. Se rejeitar o padrão, use o slug válido mais próximo da mesma família a partir da mensagem de erro. Para uma corrida de modelos, nomeie o modelo de cada braço de antemão. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**.
4. Dê a cada worker a própria saída gravável quando ele escreve. Quando workers verificam ou medem commits, cada brief nomeia os SHAs exatos. Um brief de medição também nomeia o método (contagem de amostras, o que é uma amostra, a ordem). O worker registra os dois no resultado.

## Fase B: Espalhar

Dispare todos os N workers numa mensagem só, com `subagent_type: generalPurpose`, `environment: "cloud"`, `run_in_background: true`, e o modelo do passo 3, deixado em branco para `auto` ou `inherit-parent`. Use `environment: "local"` só quando o worker precisar de acesso a algo no computador da pessoa.

Quando um worker precisa partir de uma branch enviada que não é a padrão, passe `cloud_base_branch`.

Cada brief se sustenta sozinho. Inclua o objetivo, o escopo, a fatia ou o braço da corrida exatos, como verificar, e o que relatar. Os relatórios usam `PASS`, `ISSUES` ou `BLOCKED` com evidência. Um worker que consegue provar um defeito relata `ISSUES` e lista todo defeito que consegue provar, não só o primeiro.

Se um worker cair, siga com N-1 e anote.

## Fase C: Agregar

Leia os resultados do terminal. Descarte um resultado que não registra os SHAs e o método que o brief nomeia, e redispare esse worker uma vez. Depois de uma segunda falha, registre uma lacuna. Uma lacuna não conta como aprovação. Para cobertura, toda fatia exigida precisa de um resultado. Para uma corrida, aplique a regra de seleção declarada de antemão. Use first pass, rank all ou best-of. Não cole despejos crus dos workers.

## Fase D: Relatar

Devolva um relatório consolidado no chat, com uma tabela de resultados, issues em uma linha, lacunas ou desistências, e a regra da corrida quando usada.
