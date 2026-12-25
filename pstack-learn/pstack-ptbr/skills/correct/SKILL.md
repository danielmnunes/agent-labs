---
name: correct
description: "Encontre os erros que os agentes repetem neste repositório e torne cada um impossível. Tente arquitetura primeiro, depois tipos, depois um lint cujo erro nomeia a correção, depois um teste, e escreva docs por último. Prove que cada checagem falha num erro real do passado. Repita isto cada vez que o operador corrigir você. Use para /correct."
disable-model-invocation: true
---

# Corrigir

O operador continua corrigindo agentes neste repositório pelos mesmos erros. Mude o repositório para o próximo agente não conseguir cometê-los.

Assuma que todo contribuidor é um agente que só vê os arquivos que abriu, copia o exemplo mais próximo e toma o caminho mais curto que compila. Desenhe o repositório para uma mudança que parece certa a partir de um arquivo ser certa para o repositório inteiro.

## Encontre as classes de erro

Primeiro, leia commits recentes, reverts, comentários de review, arquivos de instrução de agente, e comentários que explicam paliativos. Agrupe os erros em classes. Uma classe conta quando aconteceu duas vezes.

## Corrija cada classe no nível mais alto que funciona

1. **Elimine com arquitetura.** Dê a cada pedaço de estado um dono e a cada tarefa um jeito suportado. Esconda internos para o import errado falhar. Substitua listas sincronizadas à mão por uma fonte da verdade. Apague jeitos velhos e código morto que um agente copiaria.
2. **Imponha com tipos para o estado ruim não poder ser escrito.** Se código ruim ainda compila, acrescente um lint ou uma checagem de CI cujo erro nomeia o arquivo, o tipo ou a função a usar no lugar. Se o padrão já é comum, falhe só quando uma mudança acrescenta mais.
3. **Teste o comportamento.** Corrija ou apague qualquer teste que ainda passa quando o comportamento que ele checa quebra, ou que falha quando só o interno muda.
4. **Escreva docs ou regras de agente por último, só para chamadas de julgamento.** Nada falha quando um agente as pula.

## Corrija e prove

Depois corrija as classes mais frequentes agora, um commit cada. Prove que cada checagem nova falha num erro real do passado. Rode o mesmo comando localmente e no CI. Exceções ficam na linha ofensora, com um motivo, uma data de expiração e a aprovação de uma pessoa.

## Mantenha a tabela de regras

Por último, mantenha uma tabela no arquivo de instrução do agente que pareia cada regra com o que a impõe. Quando o operador corrigir você, corrija o erro e acrescente a regra. Se a regra já estava lá e nada a impõe, isso é repetição, então corrija no nível mais alto na mesma mudança. Derrube uma regra quando o erro dela não puder mais acontecer.

**Resposta:** cada classe com sua evidência, o nível que você escolheu, e por que um nível mais alto não funcionou.
