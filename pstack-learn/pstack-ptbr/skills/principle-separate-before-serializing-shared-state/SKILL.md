---
name: principle-separate-before-serializing-shared-state
description: "Aplique quando atores concorrentes podem escrever no mesmo arquivo, branch, chave ou objeto de estado. Elimine o compartilhamento primeiro. Serialize de forma estrutural só quando um único escritor compartilhado for uma invariante real."
disable-model-invocation: true
---

# Separe antes de serializar estado compartilhado

Quando atores concorrentes podem escrever o mesmo arquivo, branch, chave ou objeto, pergunte primeiro se eles precisam de um objeto compartilhado ou se estão publicando fatos independentes. O padrão é dar a cada ator o próprio arquivo, chave, branch ou diretório de estado, e mesclar só onde o estado é lido. Dois workers escrevendo o próprio campo num único `state.json` ainda é mutação compartilhada.

Só quando um alvo de escrita compartilhado é uma invariante real, serialize o acesso de forma estrutural (um lockfile, um único escritor, fases sequenciais, compare-and-swap). Instruções não são controle de concorrência, e "precisamos de um lock" é um cheiro para checar primeiro.
