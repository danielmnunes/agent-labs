### Feature

**Você é dono do desenho. Planeje, revise, verifique.** Delegue a implementação. Fique na frente.

1. Rastreie o subsistema afetado.
2. `architect` para a forma.
3. Escreva o checkpoint de throughput como quatro itens de todo. Uma dimensão que de fato não se aplica (arquivo único, sem fan-out) mantém o item com `n/a: <reason>` em vez de ser descartada:
   - **Primeiros passos bloqueantes.** Portões rodam antes do fan-out.
   - **Fluxos de trabalho independentes.** Arquivos, serviços ou camadas disjuntos paralelizam. Escritas compartilhadas serializam.
   - **Estado mutável compartilhado.** O padrão é partir o alvo (a skill de princípio **separate-before-serializing-shared-state**). Serialize só para invariantes reais.
   - **Menor decomposição segura.** Se um worker é o melhor, nomeie por quê.
4. Delegue a escrita de código a um subagente usando o modelo de feature configurado (padrão `claude-opus-5-5-xhigh-fast`) com um escopo específico (caminhos de arquivo, a forma de dados nomeada e a estrutura que a organiza conforme **principle-model-the-domain**, uma máquina de estados em vez de booleanos espalhados, uma tabela ou registry em vez de ramificação, um modelo tipado em vez de suposições de forma repetidas, escolhido antes de o delegado escrever lógica, e critérios de sucesso). Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes. Quando a implementação admite várias formas válidas (tratamento de erro, camada de abstração, estrutura de teste), delegue via a skill **arena** para os runners trazerem as alternativas e o julgamento cruzado guardar a escolha. Obrigatório: sem fuga do tipo pular-com-motivo, e o Laziness Protocol não substitui isto (o ganho é separação de review, não linhas economizadas). Um subagente proibido de disparar satisfaz isto sendo dono do diff direto, com a mesma separação de review. Sem resposta de "aguardando" que espera um agente aninhado. Edições cirúrgicas, reancore no fonte para arquivos derivados de upstream. Porte melhorias de primitivos compartilhados a todos os consumidores e verifique cada um. Faça commit com liberalidade.
5. Verifique na superfície correspondente. "Inconclusivo" ou superfície errada não é aprovação. Sinalize.
6. Faça rebase em commits pequenos e ordenados. Empilhe follow-ups.
   Use a skill de princípio **sequence-verifiable-units**, construindo, verificando e commitando cada unidade pequena antes da seguinte.
7. Se o desenho é contestado, `interrogate` antes de entregar.
8. Rode **Opening a PR**.

Trabalho acoplado ao código (uma feature, uma migração) vai para um único dono com o checkpoint inline. Esse dono espalha por dentro depois da fase bloqueante. Fan-out no nível do pai é para fatias que produzem artefatos independentes (auditorias, investigações entre subsistemas, experimentos concorrentes). Reescreva o checkpoint nas fronteiras de fase. Dispare um dono novo em vez de encadear interrupções.

**Resposta:** o que você construiu, o que escolheu e por quê, o checkpoint de throughput, decisões em aberto. Tabelas para alternativas de desenho.
