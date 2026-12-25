---
name: typescript-best-practices
description: Boas práticas de TypeScript. Use ao ler ou editar qualquer arquivo .ts ou .tsx.
paths: ["**/*.ts", "**/*.tsx"]
disable-model-invocation: true
---

# Boas práticas de TypeScript

Aplique primeiro a skill de princípio **type-system-discipline**.

| Regra | Resumo |
|------|---------|
| Uniões discriminadas | Modele variantes com um discriminante literal `kind` para estados impossíveis não poderem ser representados. Sem sacos de campo opcional. |
| Tipos marcados | Marque primitivos com `& { readonly __brand: "X" }` para não se misturarem. Valide uma vez na fronteira. Uma marca vem de um type guard que verifica (`input is AgentId`), nunca de `as`. |
| Modelagem construtiva | Construa a forma para o valor ilegal não poder ser construído. `[T, ...T[]]` para não vazio, `[T, T][]` para comprimento par, `start` mais `duration` para um intervalo. Não uma guarda de runtime, não um desejo de tipos de refinamento. |
| Tipo total mais simples | Mantenha `T[]` enquanto toda operação sobre ele continua total. Fortaleça para `NonEmpty<T>` só onde o tipo frouxo força `!`, um cast ou um throw de "nunca deveria acontecer". |
| `unknown` acima de `any` | Dado externo é `unknown`. |
| Schemas antes de guardas | Antes de escrever à mão um type guard propriedade por propriedade, use a biblioteca de schema de runtime do repositório e infira o tipo do schema, como `z.infer`. |
| Sem casts `as` | Todo `as` é um crash de runtime esperando. Faça cast só depois da validação. |
| Hierarquia de estreitamento | Switch no discriminante > operador `in` > `typeof`/`instanceof` > type guard definido pela pessoa > `as`. |
| Type guards | Precisam verificar a afirmação. Uma guarda mentirosa é pior que `as` porque o bug se esconde atrás de um nome que diz que é seguro. Nomeie `isX` ou `hasX`. |
| Exaustividade | Inline `const _exhaustive: never = x;` nos braços default para o compilador errar quando uma variante nova é acrescentada. |
| `satisfies` acima de `as` | Valida o valor sem alargar tipos literais. |
| Validação de fronteira | Faça parse onde os dados entram, num tipo de domínio nomeado. `Record<string, unknown>` (como quer que se escreva) para nesse parse. Confie nos tipos por dentro. Veja a skill de princípio **boundary-discipline**. |
| Tipos derivados de schema | Recorra a `Pick`/`Omit`/`Parameters`/`ReturnType`/`Awaited`/`typeof` antes de declarar uma interface nova. |
| Argumentos objeto | Passe objetos, não posicionais, para a ordem dos argumentos se documentar. Pule em caminhos quentes (render por frame, tokenizers, parsers). |
| Testes reais | Não faça mock do que você consegue rodar. Prefira os primitivos reais de teste do framework com checagens de vazamento e disposable, e verifique UI num build em execução. Faça mock só do que você não consegue rodar localmente. |
| Telemetria estruturada | Prefira diagnósticos de logger estruturado com contexto bastante para depurar a partir de um id. Sem `console.log` em código entregue. |

Exemplos: `references/patterns.md`.
