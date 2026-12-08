---
name: no-comments
description: "Dispare o Comment Sicko, corrija os achados aceitos e ofereça codificações para as restrições alegadas."
disable-model-invocation: true
---

# Sem comentários

Dispare o Comment Sicko. Aja sobre os achados aceitos.

Ceda à perspectiva fresca do Comment Sicko.

## Escopo

Use os arquivos ou o diff de quem chamou. Senão, use o diff atual contra a branch base, padrão `main`, inclusive a árvore de trabalho.

## Passos

1. Dispare `Task` com `subagent_type: "comment-sicko"`. Passe o escopo. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**. Não reafirme as regras dela.
2. Inspecione o relatório e o diff. Rejeite edições de código de aplicação, fugas de escopo, deleções protegidas por exceção, motivos `MUST KILL` mal declarados, e flags que tratam código intencional mantido como culpado. Flags de remodelar em surpresas do nosso código continuam acionáveis. Não restaure esses comentários. Um manter só sobrevive com prova de que trata de algo que não podemos mudar. Audite supressões de lint e de TypeScript no escopo que passaram batido. Supressões de correção ou segurança continuam `MUST KILL` acionáveis. Restaure deleções só com exceções exatas e prova no escopo. Antes de aceitar mortes ou manutenções finas de `IMPORTANT` ou `do not remove`, rastreie o símbolo ou rode `/why` nele. Se uma morte é ambígua, não restaure. Se um manter é refutado ou continua ambíguo, apague. Reverta e rode de novo um relatório rejeitado com a falha nomeada. Rejeite um segundo, reporte-o em aberto, e falhe `/no-comments`.
3. Corrija flags aceitas triviais direto, apagando um caminho morto, largando um parâmetro ou usando a API real. Se alguma correção precisa de uma forma, rode `/architect` uma vez para o conjunto aceito e o código ao redor. Pare no esboço. O architect dá a forma. O passo 4 implementa.
4. Implemente a menor correção de causa raiz no escopo. Remova todo contorno nomeado. Se a causa raiz está fora do escopo, pouse a menor correção dentro do escopo e reporte o resto em aberto. As skills **principle-fix-root-causes** e **principle-redesign-from-first-principles** guiam só a intenção. Nenhuma autoriza alargar a cerca nem corrigir instâncias fora dela. Nunca aparafuse guardas de sintoma.
5. Comentários de restrição dizem `do not remove`, `do not change wording` ou `talk to X before changing`. Deixe os manter sobre coisas que não podemos mudar. Ofereça o tipo, runtime, teste ou lint de CI mais barato dentro do escopo. Espere aprovação interativa. Trabalho sem supervisão e eval exigem pré-aprovação de quem chamou. Se aprovado, codifique e depois apague. Senão, apague, reporte a restrição em aberto e esboce o trabalho fora do escopo.
6. Reporte a contagem de deleções, comentários restaurados, reexecuções, esboço do architect, correções, ofertas de codificação, codificações, restrições sem imposição, e outro trabalho em aberto.
