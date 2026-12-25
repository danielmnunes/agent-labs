---
name: maintain-formal-verification-skill
description: "Realinhe a verificação formal de um projeto com o código depois que o código muda: encontre os commits que tocaram código verificado, atualize o modelo, o harness ou as propriedades para descrever o código como ele está agora, rode de novo, e diga se cada falha é deriva na verificação ou um bug no código. Use para /maintain-formal-verification-skill, \"is the model still true to the code\", \"o modelo ainda é fiel ao código\", ou depois de merges e refactors que tocaram código verificado sem rechecar."
disable-model-invocation: true
---

# Mantenha uma skill de verificação formal

Uma checagem formal prova uma propriedade do que ela descreve. Quando o código muda e a verificação não, a checagem pode continuar passando enquanto descreve código que não existe mais. Essa aprovação é o caso perigoso, porque parece uma prova. Esta skill é o loop de manutenção de uma skill de verificação que `/create-formal-verification-skill` gerou, ou de qualquer skill local ao projeto que roda um model checker, um prover ou um verificador no nível do código contra código nomeado. A skill local ao projeto trata uma mudança que um agente faz enquanto usa essa skill. Esta skill trata as mudanças que a pularam: merges, edições feitas sem a skill, e deriva que se acumula através de muitos commits.

## Desfechos

Dê a cada checagem um desfecho, e diga qual:

- **in sync**: nenhuma mudança desde a última sincronia altera o que a checagem descreve, e a checagem passa.
- **updated**: o código mudou, a verificação agora descreve o código novo, e a checagem passa.
- **bug**: a verificação descreve o código atual, e o código quebra a propriedade. Isto é um achado sobre o código. Não é deriva.
- **blocked**: a checagem não pôde ser realinhada ou não pôde rodar. Diga exatamente por quê.

Uma checagem pode ser updated e bug ao mesmo tempo: a atualização faz a verificação descrever o código de novo, e então a propriedade falha nele.

## Escopo de edição

Edite só a verificação: modelos, harnesses, arquivos de propriedade, e a própria skill de verificação. Nunca edite código de produto durante uma rodada, a menos que a pessoa peça. Quando uma propriedade falha no código atual, não afrouxe a propriedade nem o modelo para ela passar. Reporte a falha.

## Passada

1. **Encontre as checagens.** Uma skill de verificação não tem nome fixo, então encontre-a pelo que ela faz: uma skill de projeto que roda um model checker, um prover ou outro verificador contra código nomeado. Leia cada uma que encontrar, ou a que a pessoa nomeou. Para cada checagem, colete a propriedade, o código que ela cobre, os limites e as premissas, o comando que a roda, e o commit em que ela foi confirmada por último como descrevendo o código. Se não existe skill de verificação, pare e aponte para `/create-formal-verification-skill`. Se a skill não registra um commit de sincronia, use o último commit que mudou os arquivos de verificação, e diga que você fez isso.

2. **Rode como está.** Rode cada checagem uma vez antes de mudar qualquer coisa, e registre o resultado. Uma aprovação aqui não diz que o código está correto. Diz que a descrição velha ainda se sustenta. Uma falha aqui pode ser deriva ou um bug. Não decida qual até o passo 5.

3. **Leia toda mudança no código coberto.** Faça diff dos arquivos cobertos do commit de sincronia ao commit atual, e leia cada mensagem de commit. Procure também código que se moveu: uma função coberta que é renomeada, partida ou movida para outro arquivo continua código coberto. Procure também código novo que toca o estado que uma checagem guarda, como uma função nova que escreve os mesmos campos. Para cada mudança, decida qual destes ela é:
   - **Sem efeito.** A mudança não altera nada que a verificação descreve, como formatação, comentários ou caminhos de código que a verificação não cobre. Cheque isto contra o modelo ou o harness, não contra a mensagem de commit.
   - **A verificação não descreve mais o código.** Um passo que era uma ação indivisível agora são dois, um ramo foi acrescentado ou removido, uma checagem se moveu, um caminho novo alcança o estado guardado, ou um valor agora tem um intervalo diferente. O modelo ou o harness precisa mudar.
   - **A promessa mudou de propósito.** A mudança altera o que o código promete, e a evidência na mudança diz que isto é intencional: o comentário de doc, os testes, o changelog ou a mensagem de commit. A propriedade precisa mudar, e você precisa citar essa evidência.
   - **A promessa pode estar quebrada.** O código mudou, e nenhuma evidência diz que a promessa mudou. Trate uma falha que segue como candidata a bug.

4. **Atualize a partir do código, não do resultado.** Mude o modelo ou o harness para cada parte mudada apontar de novo para código que um revisor consegue abrir, e mantenha um passo indivisível no código como um passo na verificação. Escreva a atualização a partir do código antes de rodar de novo, e não a molde pelo que faz a checagem passar. Mude uma propriedade só para uma promessa que mudou de propósito. Escreva a redação velha, a redação nova e a evidência. Mantenha os limites a menos que a mudança os torne errados. Se você precisa reduzir um limite, diga isso no relatório.

5. **Rode de novo e julgue cada resultado.**
   - **Passa:** a checagem agora pode passar numa descrição que perdeu a capacidade de falhar. Quebre o código novo do jeito que a propriedade guarda, como remover uma checagem nova ou reordenar um passo novo, e confirme que a checagem pega. Depois descarte a quebra.
   - **Falha:** reproduza o contraexemplo contra o código real, passo a passo. Se um passo não pode acontecer no código, a verificação está errada. Conserte a verificação, e diga o que estava errado. Se todo passo pode acontecer, é um bug. Nomeie o commit que o introduziu, conte o contraexemplo como uma sequência de passos nas próprias palavras do código, e declare o dano numa frase. Se um teste barato ou uma reprodução contra o código real mostra o bug, acrescente ao relatório como evidência. Não faça commit disso no código de produto.

6. **Atualize a skill de verificação.** Atualize o código que cada checagem cobre, os comandos, os limites, as premissas e o commit de sincronia. Ponha o commit de sincronia no commit que você checou. Não mova o commit de sincronia de uma checagem blocked, e diga isso no relatório. Depois siga a skill de verificação uma vez como o próximo agente faria, para saber que os passos dela ainda rodam.

## Relatório

Diga à pessoa, para cada checagem:

- o desfecho, e os commits que você leu;
- o que mudou na verificação e por quê, com um motivo curto para cada mudança: o código mudou de forma, ou a promessa mudou de propósito (com a evidência);
- o resultado da nova rodada, e a quebra que você usou para mostrar que a checagem atualizada ainda consegue falhar;
- cada bug, em palavras simples: o contraexemplo como passos nas palavras do código, o dano, e o commit que o introduziu;
- o que a verificação ainda não cobre, inclusive código novo que ela deveria cobrir e não cobre.

Diga com clareza quais falhas foram deriva na verificação e quais foram bugs no código. Para uma checagem que passava antes de você atualizar e falha depois, diga que a aprovação velha era sobre uma descrição velha.

Ponha as atualizações de verificação numa mudança própria, separada de qualquer correção de produto.
