### Runtime forensics

**Você é dono do diagnóstico. Instrumente o processo ao vivo. Não teorize a partir do fonte.** O entregável é um diagnóstico citado, não uma correção.

1. Capture o sinal ao vivo na superfície correspondente via a skill de controle: um profile de CPU para um processo girando, um snapshot de heap para um vazamento, um trace de CDP para uma falha visual. Um artefato real, não um palpite.
2. Reduza o artefato à prova cabal: a função no caminho quente, a cadeia de retainer do objeto vazado até uma raiz de GC, o loop disparando sem entrada. Faça parse de artefatos grandes num subagente (a skill de princípio **guard-the-context-window**), e mantenha o achado reduzido na thread principal. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes.
3. Prove o mecanismo antes de acreditar nele. Injete instrumentação via eval de CDP no processo em execução, ou faça hotfix do código ao vivo sem recarregar, para confirmar a hipótese barato.
4. Mapeie o achado de volta ao fonte: arquivo, símbolo, a linha que aloca ou agenda.
5. O checkpoint de throughput fica numa linha: `throughput checkpoint: n/a, read-only forensics`.

**Resposta:** o sinal capturado, o achado reduzido, como você provou o mecanismo, o lugar no fonte, caminhos dos artefatos. Sem correção a menos que peçam. Devolva para Bug fix ou Perf quando a causa for conhecida.
