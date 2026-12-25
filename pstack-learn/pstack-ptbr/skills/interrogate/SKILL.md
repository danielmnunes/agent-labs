---
name: interrogate
description: "Use para \"interrogate\", \"adversarial review\", \"multi-model review\", \"challenge this\", \"stress test this code\", \"find blind spots\", \"tear this apart\", \"interrogue\", \"revisão adversarial\", \"desafie isto\", \"teste este código até quebrar\", \"ache pontos cegos\" ou \"desmonte isto\". Adversários tentam quebrar uma mudança ou um desenho, e só sobrevivem achados provados por uma rodada."
disable-model-invocation: true
---

# Interrogar

Adversários tentam quebrar uma mudança ou um desenho. Um achado só sobrevive quando uma rodada o prova. Reporte os achados. Não aplique correções.

## Enquadre

O escopo é o que a pessoa nomeia. Senão, é o diff da branch a partir do merge-base com a branch base, passando pela árvore de trabalho. Declare a intenção com a skill **in-your-own-words**, a partir da mensagem da pessoa, dos commits e da descrição do PR. Pergunte à pessoa quando a intenção não estiver clara.

## Espalhe

Rode os passos 3 e 4 da Fase A e a Fase B da skill **arena**, com quatro mudanças. Leia a linha `interrogate reviewers` no lugar de `arena runners`. Copie as mudanças não commitadas do escopo para cada worktree. Dispare cada adversário como `generalPurpose`. No lugar da tarefa e da justificativa da arena, dê a cada adversário o escopo, a intenção e este brief:

> Quebre esta mudança. Prove cada achado com uma rodada contra o código real, como um teste que falha, um script de reprodução ou a saída de um comando que mostra o comportamento errado. Para um desenho ou um plano, rode um protótipo ou sonde a árvore atual. Mantenha as reproduções no seu próprio worktree. Reporte cada achado com um título, o comando exato, a saída que ele imprimiu e a saída que a intenção exige. Deixe de fora tudo o que você não rodou. Isso cobre estilo, nomes, estrutura e riscos que só importam com uma mudança futura. Nenhum achado é um resultado válido.

## Verifique

Verifique cada achado conforme a Fase F da arena, rodando de novo o comando dele. Mantenha um achado quando a saída mostra a falha e a falha quebra a intenção. Descarte o resto. Una achados que compartilham uma causa raiz.

Pule as Fases C, D e E da arena. Adversários encontram falhas diferentes, então o veredito guarda todo achado verificado, não a lista de um só adversário.

## Saída

- **Intenção**: a reafirmação.
- **Achados**: para cada achado verificado, o comando, a saída, como quebra a intenção, e os adversários que o encontraram. Diga "nenhum achado verificado" quando nenhum sobrevive.
- **Descartados**: para cada adversário, a contagem de achados descartados e por quê.
