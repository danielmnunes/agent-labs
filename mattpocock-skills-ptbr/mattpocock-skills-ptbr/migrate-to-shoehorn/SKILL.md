---
name: migrate-to-shoehorn
description: "Migre arquivos de teste de asserções de tipo `as` para @total-typescript/shoehorn. Use quando o usuário mencionar shoehorn, quiser substituir `as` em testes ou precisar de dados parciais de teste."
---

# Migrar para Shoehorn

## Por que shoehorn?

`shoehorn` permite passar dados parciais em testes sem irritar o TypeScript. Ele substitui asserções `as` por alternativas type-safe.

**Apenas em código de teste.** Nunca use shoehorn em código de produção.

Problemas com `as` em testes:

- Somos treinados a não usá-lo
- É preciso especificar manualmente o tipo alvo
- Double-as (`as unknown as Type`) para dados intencionalmente errados

## Instalação

```bash
npm i @total-typescript/shoehorn
```

## Padrões de migração

### Objetos grandes com poucas propriedades necessárias

Antes:

```ts
type Request = {
  body: { id: string };
  headers: Record<string, string>;
  cookies: Record<string, string>;
  // ...20 more properties
};

it("gets user by id", () => {
  // Only care about body.id but must fake entire Request
  getUser({
    body: { id: "123" },
    headers: {},
    cookies: {},
    // ...fake all 20 properties
  });
});
```

Depois:

```ts
import { fromPartial } from "@total-typescript/shoehorn";

it("gets user by id", () => {
  getUser(
    fromPartial({
      body: { id: "123" },
    }),
  );
});
```

### `as Type` → `fromPartial()`

Antes:

```ts
getUser({ body: { id: "123" } } as Request);
```

Depois:

```ts
import { fromPartial } from "@total-typescript/shoehorn";

getUser(fromPartial({ body: { id: "123" } }));
```

### `as unknown as Type` → `fromAny()`

Antes:

```ts
getUser({ body: { id: 123 } } as unknown as Request); // wrong type on purpose
```

Depois:

```ts
import { fromAny } from "@total-typescript/shoehorn";

getUser(fromAny({ body: { id: 123 } }));
```

## Quando usar cada um

| Função        | Caso de uso                                          |
| ------------- | ---------------------------------------------------- |
| `fromPartial()` | Passar dados parciais que ainda passam na checagem de tipos |
| `fromAny()`     | Passar dados intencionalmente errados (mantém o autocomplete) |
| `fromExact()`   | Forçar o objeto completo (trocar por fromPartial depois) |

## Fluxo de trabalho

1. **Levantar requisitos** - pergunte ao usuário:
   - Quais arquivos de teste têm asserções `as` causando problemas?
   - Eles lidam com objetos grandes em que apenas algumas propriedades importam?
   - Precisam passar dados intencionalmente errados para testar erros?

2. **Instalar e migrar**:
   - [ ] Instalar: `npm i @total-typescript/shoehorn`
   - [ ] Encontrar arquivos de teste com asserções `as`: `grep -r " as [A-Z]" --include="*.test.ts" --include="*.spec.ts"`
   - [ ] Substituir `as Type` por `fromPartial()`
   - [ ] Substituir `as unknown as Type` por `fromAny()`
   - [ ] Adicionar imports de `@total-typescript/shoehorn`
   - [ ] Rodar a checagem de tipos para verificar
