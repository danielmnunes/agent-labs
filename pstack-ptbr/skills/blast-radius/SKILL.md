---
name: blast-radius
description: "Descubra o que uma mudança pode quebrar em outro lugar antes de entregar, além do diff, e prove o único fato que a torna segura rodando código real em vez de redigir. Use para \"blast radius of X\", \"raio de impacto de X\", \"what could this break\", \"o que isto pode quebrar\", ou ao revisar um diff pequeno em que você não confia."
disable-model-invocation: true
---

# Raio de impacto

Descubra o que uma mudança quebra em outro lugar, antes de entregar. Use para "blast radius of X", "raio de impacto de X", "what could this break", "o que isto pode quebrar", ou ao revisar um diff pequeno em que você ainda não confia.

Companheira de `how` e `why`. `how` diz o que o código faz. `why` diz por que ele tem essa forma. O raio de impacto diz o que ele quebra em outro lugar.

Listar os chamadores não é o trabalho. O agente consegue fazer grep deles num segundo. O trabalho é a quebra que o grep não mostra.

## Não confie no próprio texto

Um texto de raio de impacto que soa certo não vale nada. Ele lê como convincente esteja certo ou não. Então não devolva o texto. Encontre o um ou dois fatos de que a coisa toda depende e prove-os rodando código.

### Quão certo você está

Para cada fato de que a segurança da mudança depende, leve-o o mais baixo nesta lista que for barato, e diga onde parou.

1. Você disse. Sozinho, não vale nada.
2. Você apontou a linha. Um `file:line` real, ou o próprio fonte da biblioteca.
3. Você mostrou que o caso ruim não pode acontecer. Você caminhou a falha passo a passo e ela não chega.
4. Você rodou. Um script ou teste que chama o código real e falha alto se você estiver errado.
5. Você reproduziu no app em execução.

O passo 4 em geral é um script pequeno que importa a mesma biblioteca que o app entrega e chama a função exata que preocupa você.

## Passos

1. Leia a mudança. O diff, os símbolos que ela acrescenta, muda e apaga, e o que ela agora faz diferente, inclusive a parte que o diff não soletra. Puxe o PR e os commits.
2. Encontre o único fato que a torna segura. A maioria das mudanças que parecem arriscadas é segura por um único fato, como "esta chamada só descarta entradas de cache já mortas e não faz mais nada". Encontre esse fato. Se ele se sustenta, a maioria dos casos arriscados se limpa de uma vez. Gaste o tempo aqui, não numa lista longa de talvez.
3. Olhe onde o grep para. Leia o fonte da biblioteca que você chama, e cheque a versão pinada e qualquer patch local. Descubra quando as coisas rodam: microtasks, unmount e teardown, Solid versus React. Siga o que uma busca de símbolo perde: o JSON que uma API devolve, uma coluna de banco, um formato de fio, outra linguagem lendo os mesmos bytes, uma feature flag, código três saltos adiante.
4. Seja honesto sobre cada risco. Dê a ele uma chance real de acontecer e um custo real se acontecer. Mantenha os riscos que você confirmou. Liste à parte os que você checou e limpou. Cite um `file:line` real. Uma busca que não encontra nada ainda é uma resposta, e nunca invente um chamador ou uma API.
5. Prove o único fato. Escreva um script ou teste que rode o código real, rode, e cole o que aconteceu.
6. Para uma mudança grande ou larga, rode como uma `arena`. Faça a mesma pergunta a mais de um modelo e una as respostas. Modelos diferentes pegam bugs reais diferentes.

## O que devolver

- **O que faz.** O que mudou, inclusive a parte que não é óbvia.
- **O único fato que a torna segura.** Declare-o, diga até qual passo você chegou, e mostre a prova. Se não conseguiu provar, escreva sem prova.
- **Riscos.** Cada um nomeia como quebra, o `file:line`, quão provável e quão ruim, e como checar. Cole a prova dos que importam.
- **Limpos.** O que você checou e por que está bem.
- **Antes do merge.** O teste ou a reprodução mais barata que pega o bug real, inclusive o script que você escreveu.

Escreva através de `unslop`, cite código real, e tire qualquer coisa privada antes de ir a algum lugar público.

**Resposta:** o texto acima, com o único fato de segurança ou provado ou marcado sem prova.
