---
name: principle-sequence-verifiable-units
description: "Aplique a trabalho de vários passos (varreduras, migrações, sequências de edições parecidas) e a como você empilha commits e PRs. Quebre o trabalho em unidades pequenas que terminem cada uma num estado verificável, cheque cada uma antes da seguinte, e ordene a entrega para a sequência se provar a um revisor."
disable-model-invocation: true
---

# Sequencie o trabalho em unidades verificáveis

Ordene o trabalho em unidades pequenas que terminem cada uma num estado que você consegue checar, e não avance até a atual estar verde.

Numa varredura, migração ou sequência de edições parecidas, cada unidade é um colchete: estado sabidamente bom, uma mudança, rode a checagem, siga. Rode a checagem por unidade mesmo quando uma ferramenta faz as edições.

Entregue na ordem que prova o trabalho: o teste que falha primeiro, depois a correção. A subtração antes do redesenho. A linha de base antes do tratamento. Cada commit pousa sozinho.
