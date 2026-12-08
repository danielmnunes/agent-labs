# Padrões de TypeScript

Exemplos de código para cada regra em `SKILL.md`. Os princípios por baixo valem para qualquer linguagem. Veja as skills de princípio **type-system-discipline** e **boundary-discipline**.

## Tipos com marca

Marque primitivos para eles não se misturarem. Valide uma vez na fronteira. O código abaixo confia no tipo.

```ts
type AgentId = string & { readonly __brand: "AgentId" };

function isAgentId(input: string): input is AgentId {
  return isUUID(input);
}

function parseAgentId(input: string): AgentId {
  if (!isAgentId(input)) throw new Error(`Invalid agent id: ${input}`);
  return input;
}

function focusAgent(id: AgentId): void {
  /* input is trusted */
}
```

Case a forma `readonly __brand: 'X'`. Não invente uma convenção nova.

## Uniões discriminadas

Modele variantes com um discriminante literal. Toda variante compartilha o nome do campo e o valor de cada variante é único, então combinações impossíveis não têm representação.

```ts
// Don't. Boolean + optionals lets contradictory states exist.
type DiffState = { loading: boolean; diff?: GitDiff; error?: string };

// Do. Only valid states exist.
type DiffState =
  | { kind: "loading" }
  | { kind: "ready"; diff: GitDiff }
  | { kind: "error"; error: string };
```

Escolha um nome de discriminante (`kind`, `type`, `tag`) e fique nele.

## Modelagem construtiva

Construa o tipo a partir de partes que são todas legais, em vez de restringir um tipo frouxo com checagens em runtime.

Não vazio, via uma tupla variádica:

```ts
type NonEmpty<T> = [T, ...T[]];

// Don't: T[] plus a length check every caller must repeat
function pickWinner(entries: string[]): string {
  if (entries.length === 0) throw new Error("no entries");
  return entries[Math.floor(Math.random() * entries.length)];
}

// Do: an empty value of the type can't exist
function pickWinner(entries: NonEmpty<string>): string {
  return entries[Math.floor(Math.random() * entries.length)];
}
```

Onde chega um `T[]` simples, estreite uma vez com um guard. O fato então viaja no tipo:

```ts
const isNonEmpty = <T>(arr: T[]): arr is NonEmpty<T> => arr.length > 0;
```

Comprimento par, como pares:

```ts
type Pairs<T> = [T, T][];
```

Um intervalo de tempo, como início mais duração:

```ts
// Don't: a comment holds the invariant
type TimeRange = { start: Date; end: Date }; // start <= end

// Do: a negative range can't be written; derive end when needed
type TimeRange = { start: Date; durationMs: number };
```

Mantenha `durationMs` como número simples. Marque-o (conforme Tipos com marca) só se um número cru puder ser passado onde se espera uma duração, não por reflexo. Escolha a representação que torna o estado ruim impossível de construir, e depois exponha a leitura de que você precisa por cima (`pairs.flat()`, um helper `rangeEnd()`).

## O tipo total mais simples

Não fortaleça tudo. Mantenha `T[]` quando toda operação sobre ele é total:

```ts
const sum = (xs: number[]) => xs.reduce((a, b) => a + b, 0); // [] is 0, fine
```

Fortaleça quando o tipo frouxo força uma mentira no ponto de uso. Os sinais são `!`, `arr[0] as T` e um throw de "isso nunca deveria acontecer":

```ts
// Don't: partiality smuggled past the compiler
function newestSession(sessions: Session[]): Session {
  return sessions.at(0)!;
}

// Do: strengthen the input; the assertion disappears
function newestSession(sessions: NonEmpty<Session>): Session {
  return sessions[0];
}
```

Enfraquecer o resultado para `Session | undefined` é a outra assinatura total.

## `unknown` no lugar de `any`

Dado externo é sempre `unknown`. Estreite antes de usar.

```ts
// Don't
function handle(input: any) {
  return input.foo.bar;
}

// Do
function handle(input: unknown) {
  if (typeof input === "object" && input !== null && "foo" in input) {
    // narrowed; compiler verifies access
  }
}
```

Fontes externas incluem payloads de RPC, `JSON.parse`, `postMessage`, IPC, conteúdo de arquivo, variáveis de ambiente e resultados de banco.

## Schemas antes de guards feitos à mão

Antes de escrever um type guard propriedade por propriedade para dado externo, procure a biblioteca de schema em runtime do repositório e os schemas que já existem. Deixe um schema ser dono da validação e derive o tipo TypeScript dele. Não mantenha um schema, uma interface duplicada e um guard que podem divergir.

```ts
import { z } from "zod";

const UserSchema = z.object({
  id: z.string().uuid(),
  role: z.enum(["admin", "member"]),
});

type User = z.infer<typeof UserSchema>;

function parseUser(input: unknown): User {
  return UserSchema.parse(input);
}
```

Use `safeParse` quando a falha é um ramo esperado. Use o helper de inferência equivalente quando o repositório usa outra biblioteca de schema. Não acrescente uma dependência nova de schema por um guard só. Esta regra prefere o sistema de schema em que o codebase já confia.

## Sem casts `as`

Todo `as` é uma queda possível em runtime. Faça cast só depois que o sistema de tipos verificou a afirmação.

```ts
import { z } from "zod";

// Don't
const user = data as User;

// Don't
function isUser(data: unknown): data is User {
  return typeof data === "object" && data !== null && "id" in data;
}

// Do
const userSchema = z.object({ id: z.string(), name: z.string() });
type User = z.infer<typeof userSchema>;

function parseUser(data: unknown): User {
  return userSchema.parse(data);
}
```

Quando o tipo vem primeiro, anote o validador com o tipo que ele prova. O compilador então rejeita um validador que prova menos do que o tipo. Tire `name` do objeto abaixo e a atribuição deixa de compilar.

```ts
type User = { id: string; name: string };

const userSchema: z.ZodType<User> = z.object({ id: z.string(), name: z.string() });
```

Ao refatorar um `as` para fora de código existente, identifique por que o TypeScript não consegue inferir:

- Discriminante ausente: acrescente um e mude para uma união discriminada.
- Tipo de origem largo demais (por exemplo `Record<string, unknown>`): estreite-o.
- Fronteira sem tipo: faça parse com o schema dono da forma. Acrescente um schema só onde nenhum existe.
- Genuinamente inexpressível: use um tipo com marca ou `satisfies`.

## Hierarquia de estreitamento

Do melhor ao último recurso:

1. **Switch ou if de união discriminada.** O compilador estreita sozinho.
2. **Operador `in`.** `"key" in obj` estreita para as variantes que contêm essa chave.
3. **`typeof` / `instanceof`.** Para primitivos e instâncias de classe.
4. **Type guard definido pela pessoa.** Quando os anteriores não bastam.
5. **Cast `as`.** Só depois da validação.

```ts
function area(s: Shape): number {
  if ("radius" in s) return Math.PI * s.radius ** 2; // narrowed to circle
  return s.width * s.height; // narrowed to rect
}
```

## Type guards

Um guard precisa verificar de fato a afirmação. Um guard mentiroso é pior que `as`.

```ts
function isCircle(s: Shape): s is Shape & { kind: "circle" } {
  return s.kind === "circle";
}
```

Prefira estreitamento por discriminante quando der.

## Exaustividade

Nos braços default, atribua o discriminante a um local tipado como `never`.

```ts
// Value-returning switch
function area(s: Shape): number {
  switch (s.kind) {
    case "circle":
      return Math.PI * s.radius ** 2;
    case "rect":
      return s.width * s.height;
    default: {
      const _exhaustive: never = s;
      return _exhaustive;
    }
  }
}

// Void switch
function handle(s: Shape): void {
  switch (s.kind) {
    case "circle":
      drawCircle(s);
      break;
    case "rect":
      drawRect(s);
      break;
    default: {
      const _exhaustive: never = s;
      void _exhaustive;
    }
  }
}
```

Estilo com return em switches que devolvem valor, estilo void em switches de statement.

## `satisfies` no lugar de `as`

`satisfies` valida sem alargar tipos literais.

```ts
// Don't. Widens, loses literal types.
const config = { theme: "dark", cols: 3 } as Config;

// Do. Validates AND preserves literal types.
const config = { theme: "dark", cols: 3 } satisfies Config;
// config.theme is "dark" (literal), not string
```

## Validação na fronteira

Valide uma vez onde o dado entra. Confie nos tipos por dentro. Veja a skill de princípio **boundary-discipline**.

- **Formatos de fio** (proto, JSON-RPC): faça parse com `ignoreUnknownFields` para mudanças compatíveis para a frente não quebrarem clientes antigos.
- **JSON persistido:** blob versionado com um try/catch em volta do parse.
- **Não revalide** no fundo das cadeias de chamada.

## Tipos derivados de schema

Quando um `.proto`, uma spec OpenAPI, um schema GraphQL ou uma migration de banco já define uma forma, derive dos tipos gerados em vez de duplicá-los.

```ts
// Don't. Duplicate shape, drifts when the schema changes.
type CheckSummary = {
  totalCount: number;
  checks: { name: string; status: string }[];
};
function renderChecks(s: CheckSummary) {
  /* ... */
}

// Do. Derive from the generated schema type.
import type { ChecksMessage } from "<generated module>";
function renderChecks(s: Pick<ChecksMessage, "totalCount" | "checks">) {
  /* ... */
}
```

Recorra a `Pick`, `Omit`, `Parameters`, `ReturnType`, `Awaited` e `typeof` antes de escrever uma interface nova.

## Argumentos em objeto

```ts
// Don't. Swap two args, still compiles.
openFile(uri, {
  startLineNumber: 10,
  startColumn: 1,
  endLineNumber: 10,
  endColumn: 1,
});

// Do. Order-independent, self-documenting.
openFile({
  uri,
  selection: {
    startLineNumber: 10,
    startColumn: 1,
    endLineNumber: 10,
    endColumn: 1,
  },
});
```

Pule em caminhos quentes: render por frame, tokenizers, parsers, qualquer coisa num loop apertado onde o custo da alocação importa.
