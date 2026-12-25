# Docs de Domínio

Como as skills de engenharia devem consumir a documentação de domínio deste repositório ao explorar a codebase.

## Antes de explorar, leia estes

- **`GLOSSARY.md`** na raiz do repositório, ou
- **`GLOSSARY-MAP.md`** na raiz do repositório, se existir: ele aponta para um `GLOSSARY.md` por contexto. Leia cada um relevante ao tema.
- **`docs/adr/`**: leia ADRs que tocam a área em que você está prestes a trabalhar. Em repositórios multi-contexto, verifique também `src/<context>/docs/adr/` em busca de decisões específicas de contexto.

Se algum destes arquivos não existir, **prossiga silenciosamente**. Não sinalize sua ausência; não sugira criá-los antecipadamente. A skill `/domain-modeling` (alcançada via `/grill-with-docs` e `/improve-codebase-architecture`) os cria preguiçosamente quando termos ou decisões realmente forem resolvidos.

## Estrutura de arquivos

Repositório single-context (a maioria dos repositórios):

```
/
├── GLOSSARY.md
├── docs/adr/
│   ├── 0001-event-sourced-orders.md
│   └── 0002-postgres-for-write-model.md
└── src/
```

Repositório multi-context (presença de `GLOSSARY-MAP.md` na raiz):

```
/
├── GLOSSARY-MAP.md
├── docs/adr/                          ← system-wide decisions
└── src/
    ├── ordering/
    │   ├── GLOSSARY.md
    │   └── docs/adr/                  ← context-specific decisions
    └── billing/
        ├── GLOSSARY.md
        └── docs/adr/
```

## Use o vocabulário do glossário

Quando sua saída nomear um conceito de domínio (em um título de issue, uma proposta de refactor, uma hipótese, um nome de teste), use o termo como definido em `GLOSSARY.md`. Não desvie para sinônimos que o glossário explicitamente evita.

Se o conceito de que você precisa ainda não estiver no glossário, isso é um sinal: ou você está inventando uma linguagem que o projeto não usa (reconsidere) ou há uma lacuna real (note-a para `/domain-modeling`).

## Sinalize conflitos com ADR

Se sua saída contradisser um ADR existente, apresente isso explicitamente em vez de sobrescrever silenciosamente:

> _Contradiz ADR-0007 (orders orientados a eventos), mas vale reabrir porque..._
