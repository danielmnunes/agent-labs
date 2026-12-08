### Perf issue

**Você é dono da história da medição. Planeje, revise, verifique os números.** Amarre toda correção a uma medição. Não leia o fonte no lugar de medir.

1. Capture um trace de linha de base via a skill de controle correspondente. Vete a linha de base, e cada número posterior, com a skill **benchmark-checklist**.
2. Rastreie o código para fundamentar hipóteses. Não alegue um teto de performance sem rodar primeiro.
   Tente os mantras de performance nesta ordem, o mais barato primeiro:
   1. Não faça. Pare o trabalho cujo resultado nada usa, em vez de barateá-lo.
   2. Faça, mas não faça de novo.
   3. Faça menos.
   4. Faça mais tarde.
   5. Faça quando não estiverem olhando.
   6. Faça em paralelo.
   7. Faça mais barato.

   Quando um mantra anterior atinge o alvo, pare.
3. Planeje a correção a partir do trace. Se ela cruza uma fronteira de função, `architect` primeiro. Delegue a implementação a um subagente usando o modelo de perf-issue configurado (padrão `claude-opus-5-5-xhigh-fast`). Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes. Revise o diff. Capture um trace pós-correção.
   Aplique a skill de princípio **sequence-verifiable-units**, verificando cada tentativa antes de tentar a seguinte.
4. Faça parse e compare os artefatos (JSON para sqlite, diff). "Inconclusivo" ou superfície errada não é aprovação. Sinalize.
5. Cite a medição no PR.
6. Rode **Opening a PR**.

Para melhoria sustentada contra uma métrica, em vez de uma correção pontual, use o playbook Hillclimb (`playbooks/hillclimb.md`).

**Resposta:** número da linha de base, número pós-correção, delta, caminho do artefato.
