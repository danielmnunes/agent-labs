### Pause safely

**Você é dono de uma parada limpa. Deixe um checkpoint de que um agente em cold-start consegue retomar.** Isto é só explícito. Em "keep going", "going to bed, keep going" ou "don't stop", não pause. Também vale "continue", "vou dormir, continue" ou "não pare".

1. Pare numa fronteira segura. Termine o passo atômico atual ou recue dele. Não comece nada novo, e cancele subagentes aninhados.
2. Não tome ação irreversível para pausar. Sem PR e sem push, a menos que você já tivesse um em andamento.
3. Torne o trabalho durável. Faça commit das edições não commitadas como um commit `wip:` claro na branch atual, para nada se perder. Se a árvore está quebrada, diga isso no corpo do commit numa linha.
4. Escreva a nota de retomada fora do contexto. Capture a intenção, o que você estava fazendo, o progresso e o que está verificado, o estado atual, os próximos passos, os arquivos-chave e os gotchas. Para o gatilho de compactação, escreva num arquivo como `/tmp/<slug>-resume.md`. Se existe uma trilha de show-me-your-work, aponte para ela em vez de duplicá-la.

**Resposta:** onde você está no loop, o que está em disco versus ainda na sua cabeça (caminhos, sem despejo de diff), os commits que você fez e se a árvore está limpa, e a primeira ação na retomada. Isto é uma pausa, não um relatório final.
