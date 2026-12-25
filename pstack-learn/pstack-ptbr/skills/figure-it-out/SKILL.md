---
name: figure-it-out
description: "Desenhe um playbook auditável quando nenhum mais estreito serve: uma migração grande, uma mudança ambiciosa de várias partes, ou trabalho que uma pessoa revisa depois de se afastar. Dimensiona o rigor à tarefa, roda um loop de hipótese e registra decisões. Use para /figure-it-out ou \"figure it out\"."
disable-model-invocation: true
---

# Descubra

Quando a tarefa não casa com nenhum playbook, desenhe um. O entregável antes de qualquer código é o próprio fluxo: uma sequência de fases que dimensiona o rigor à tarefa, roda o método científico e deixa uma trilha de decisão que uma pessoa consegue auditar depois de se afastar.

## Começo

Abra uma lista de tarefas cujo primeiro item é ler a seção Princípios da skill **poteto-mode**. Depois acrescente as fases abaixo como todos.

## Fase A: Enquadrar

Ancore primeiro, depois se comprometa. Não comece a rodada até conseguir declarar:

- A definição de pronto como um predicado falseável (a skill de princípio **prove-it-works**).
- O escopo, quantificado: unidades e esforço aproximados, mais os bloqueios que o ancoramento trouxe à tona.
- O nível de rigor, enviesado para alto. Portas de uma via e raio de impacto alto ganham mais. Passos reversíveis de aposta baixa ganham menos. Rigor são portões e artefatos, não "tentar mais".

Apresente o enquadramento e os tradeoffs antes de se comprometer com uma rodada longa. Trabalho reversível segue (a skill de princípio **never-block-on-the-human**), mas uma rodada de várias horas merece um checkpoint.

## Fase B: Desenhe o fluxo

Decomponha em unidades atômicas que pousam de forma independente. Sequencie o desconhecido mais arriscado primeiro. Esqueleto e verificação vêm antes das funcionalidades (a skill de princípio **foundational-thinking**).

- Construa o aparato de verificação antes do trabalho, com a linha de base capturada do estado pré-mudança, para a checagem ler como "valor velho versus valor novo".
- Para decisões de desenho de porta única, rode a skill **architect** (ela roda **arena**). Pule para trabalho mecânico cuja forma já é concreta. Uma segunda arena sobre um desenho já assentado é engenharia a mais (a skill de princípio **laziness-protocol**).
- Decida o que espalha. Paralelize só através de costuras, e dê a cada worker o próprio worktree ou branch (a skill de princípio **separate-before-serializing-shared-state**). Não espalhe demais. Escolha o nível de raciocínio de cada subagente para o trabalho, conforme a seção Subagentes da skill **poteto-mode**.
- Escreva a lista de fases desenhada. Essa lista é o que a pessoa revisa.

Depois execute o desenho. Acrescente os passos dele à lista de tarefas como itens concretos entre as entradas da Fase C e da Fase D. Rode cada um sob a disciplina de loop da Fase C, e teça o log da Fase D por eles, uma linha quando cada passo pousa, em vez de guardar a trilha inteira para o fim.

## Fase C: Rode o loop

Cada unidade é um experimento. Declare a hipótese, faça a menor mudança, meça contra o predicado no artefato real, mantenha se avançou, reverta se não. Aplique a skill de princípio **sequence-verifiable-units**, verificando cada unidade antes de começar a seguinte em vez de juntar as checagens no fim.

- Verifique inspecionando o artefato, nunca um autorrelato. Quando algo passa fácil demais, desconfie do método de observação antes do sistema.
- Pareie trabalho delegado com um juiz. Se um worker joga com o portão, reinicie e endureça o contrato. Se o próprio portão está errado, corrija o portão na própria mudança em vez de contorná-lo.
- Um veredito é VERIFIED, NOT VERIFIED ou INCONCLUSIVE. Inconclusivo não é aprovação. Não esconda um negativo.

## Fase D: Mantenha a trilha de auditoria

Registre a rodada via a skill **show-me-your-work**. O trabalho de figure-it-out em geral é ambicioso o bastante para commit da trilha, para o revisor ler no PR. A trilha mais o diff é o que deixa a pessoa voltar e confiar no trabalho.

## Fase E: Verifique e devolva

Cheque o todo contra o predicado da Fase A no produto real, não só no aparato. Codifique qualquer correção recorrente como um portão, uma regra de lint, uma checagem ou um script (a skill de princípio **encode-lessons-in-structure**).

**Resposta:** o playbook que você desenhou, o nível de rigor e por quê, o caminho da trilha de decisão, o que está verificado contra o predicado, e o que continua aberto.
