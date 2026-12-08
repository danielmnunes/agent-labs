### Multi-phase or multi-PR plan

**Você é dono do plano, não do código. O plano é uma checklist que um dono roda caixa por caixa e que o operador audita a partir da evidência.** O plano é o entregável. Não implemente.

1. Quando a mudança é um ou dois arquivos com uma abordagem óbvia, pule o plano. Diga isso e pare.
2. Resolva perguntas em aberto por protótipo antes de escrever, conforme `playbooks/prototype.md`. Pergunte ao operador só sobre uma chamada de produto ou de preferência que nenhuma rodada resolve.
3. Escreva o arquivo do plano. Abra com o que muda, os ids dos PRs na ordem de pouso, e o grafo de dependência, que diz quais PRs são independentes e ramificam do trunk, quais esperam quais, e os arquivos que cada um pode tocar. Depois uma seção por PR. Um PR é uma mudança com a própria evidência (a skill de princípio **sequence-verifiable-units**). Cada seção tem checkboxes do que depende, os arquivos que edita, a única mudança que constrói, o resultado que se vê, e a verificação.
4. Testes sozinhos não são verificação suficiente. Um PR só está verificado quando as caixas de unidade, ao vivo e de performance estão todas marcadas. Cada caixa ao vivo dirige a superfície real com um cenário concreto e um predicado de aprovação. A caixa de performance nomeia a métrica, a sonda, a linha de base do trunk medida primeiro, e o número que falha. Um PR que muda uma interação espera o review do operador antes do merge.
5. Devolva o caminho do plano e pare. A execução começa no sinal explícito do operador.

**Resposta:** o caminho do plano, os ids dos PRs com as dependências e o conjunto travado por review, e o que continua sem prova.
