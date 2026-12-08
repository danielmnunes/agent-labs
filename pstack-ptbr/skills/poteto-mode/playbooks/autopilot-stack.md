### Autopilot-stack

Rode o playbook Autopilot-full, mas não faça merge.

1. **No lugar do passo 5, pare em verificado.** Pare quando cada PR estiver verificado e verde no head atual, depois entregue os PRs ao operador. Depois da entrega, ninguém faz push sem o sinal do operador. Todo prompt de tick do loop nomeia este arquivo, então cada tick vê a regra de não fazer merge.
2. **Empilhe um PR só quando ele se apoia em outro PR.** Esta é a única exceção ao passo 3. Baseie o PR na branch do outro PR no lugar do trunk, conforme `playbooks/opening-a-pr.md`. No lugar do rebase do passo 2 sobre o trunk, cada PR faz rebase na branch do PR pai, e a raiz da stack faz rebase no trunk. Um head novo no PR de baixo reempilha os PRs acima, e um PR cujo `git patch-id` o reempilhamento deixa igual mantém o veredito.

**Resposta:** liste cada PR com o veredito, no lugar do que foi mesclado.
