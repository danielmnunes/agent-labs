---
name: principle-type-system-discipline
description: "Aplique ao desenhar tipos, revisar a assinatura de uma função, ou escrever código em qualquer linguagem com tipos estáticos. Torne estados ilegais irrepresentáveis, marque primitivos semânticos, faça parse de dados externos nas fronteiras, esgote variantes, derive de schemas autoritativos."
disable-model-invocation: true
---

# Disciplina do sistema de tipos

Faça o compilador rejeitar estados impossíveis, primitivos trocados e variantes não tratadas.

- **Marque primitivos semânticos.** Se dois argumentos compartilham um tipo primitivo mas significam coisas diferentes, dê a cada um o próprio tipo. Valide uma vez na criação.
- **Dado externo não tem tipo até o parse.** JSON, payloads de RPC, argumentos de CLI, config, variáveis de ambiente e linhas de banco passam por uma função de parse na fronteira que devolve o modelo tipado.
- **Derive tipos de schemas autoritativos.** Quando um arquivo de schema é dono de uma forma, derive o tipo dele em vez de escrever à mão um paralelo.

Para sintaxe de TypeScript, veja a skill **typescript-best-practices**.
