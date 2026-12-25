# Formato de GLOSSARY.md

## Estrutura

```md
# {Context Name}

{One or two sentence description of what this context is and why it exists.}

## Language

**Order**:
{A one or two sentence description of the term}
_Avoid_: Purchase, transaction

**Invoice**:
A request for payment for an **Order**, sent to its **Customer** after delivery.
_Avoid_: Bill, payment request

**Customer**:
A person or organization that places an **Order**.
_Avoid_: Client, buyer, account
```

## Regras

- **Tenha opinião.** Quando existirem várias palavras para o mesmo conceito, escolha a melhor e liste as outras em `_Avoid_`.
- **Mantenha definições enxutas.** Uma ou duas frases no máximo. Defina o que É, não o que faz.
- **Negrite outros termos do glossário dentro de uma definição.** Quando uma definição menciona outro termo, escreva como `**Order**`, e deixe a frase em volta dizer como os dois se relacionam.
- **Inclua apenas termos específicos do contexto deste projeto.** Conceitos gerais de programação (timeouts, tipos de erro, padrões utilitários) não pertencem, mesmo que o projeto os use extensivamente. Antes de adicionar um termo, pergunte: é um conceito único deste contexto, ou um conceito geral de programação? Só o primeiro pertence.
- **Agrupe termos sob subcabeçalhos** quando agrupamentos naturais emergirem. Se todos os termos pertencem a uma única área coesa, uma lista plana basta.

## Repositórios de contexto único vs múltiplos contextos

**Contexto único (maioria dos repositórios):** Um `GLOSSARY.md` na raiz do repositório.

**Múltiplos contextos:** Um `GLOSSARY-MAP.md` na raiz do repositório lista os contextos, onde vivem e como se relacionam entre si:

```md
# Glossary Map

## Contexts

- [Ordering](./src/ordering/GLOSSARY.md): receives and tracks customer orders
- [Billing](./src/billing/GLOSSARY.md): generates invoices and processes payments
- [Fulfillment](./src/fulfillment/GLOSSARY.md): manages warehouse picking and shipping

## Relationships

- **Ordering → Fulfillment**: Ordering emits `OrderPlaced` events; Fulfillment consumes them to start picking
- **Fulfillment → Billing**: Fulfillment emits `ShipmentDispatched` events; Billing consumes them to generate invoices
- **Ordering ↔ Billing**: Shared types for `CustomerId` and `Money`
```

A skill infere qual estrutura se aplica:

- Se `GLOSSARY-MAP.md` existir, leia-o para encontrar os contextos
- Se só existir um `GLOSSARY.md` na raiz, contexto único
- Se nenhum dos dois existir, crie um `GLOSSARY.md` na raiz preguiçosamente quando o primeiro termo for resolvido

Quando múltiplos contextos existirem, infira a qual o tópico atual se relaciona. Se não estiver claro, pergunte.
