---
name: domain-modeling
description: Construa e afie o modelo de domínio de um projeto. Use ao discutir terminologia da codebase, ao escrever ou editar um GLOSSARY.md, ou ao registrar ou editar um ADR.
---

# Modelagem de domínio

Construa e afie ativamente o modelo de domínio do projeto enquanto você projeta. Esta é a disciplina *ativa*: questionar termos, inventar cenários de casos de borda, e registrar o glossário e as decisões no momento em que cristalizam. (Apenas *ler* `GLOSSARY.md` para vocabulário não é esta skill: isso é um hábito de uma linha que qualquer skill pode fazer. Esta skill é para quando você está mudando o modelo, não só consumindo-o.)

## Estrutura de arquivos

A maioria dos repositórios tem um único [bounded context](https://martinfowler.com/bliki/BoundedContext.html), no sentido de DDD:

```
/
├── GLOSSARY.md
├── docs/
│   └── adr/
│       ├── 0001-event-sourced-orders.md
│       └── 0002-postgres-for-write-model.md
└── src/
```

Se existir um `GLOSSARY-MAP.md` na raiz, o repositório tem múltiplos contextos. O mapa aponta onde cada um vive:

```
/
├── GLOSSARY-MAP.md
├── docs/
│   └── adr/                          ← system-wide decisions
├── src/
│   ├── ordering/
│   │   ├── GLOSSARY.md
│   │   └── docs/adr/                 ← context-specific decisions
│   └── billing/
│       ├── GLOSSARY.md
│       └── docs/adr/
```

Crie arquivos preguiçosamente: só quando tiver algo para escrever. Se não existir `GLOSSARY.md`, crie um quando o primeiro termo for resolvido. Se não existir `docs/adr/`, crie quando o primeiro ADR for necessário.

## Durante a sessão

### Confronte com o glossário

Quando o usuário usar um termo que conflita com a linguagem existente em `GLOSSARY.md`, aponte imediatamente. "Seu glossário define 'cancellation' como X, mas você parece querer dizer Y. Qual é?"

### Afie linguagem difusa

Quando o usuário usar termos vagos ou sobrecarregados, proponha um termo canônico preciso. "Você está dizendo 'account': quer dizer o Customer ou o User? São coisas diferentes."

### Qualifique substantivos genéricos

Quando um substantivo genérico (action, event, status, type) significaria duas coisas em um mesmo contexto, **qualifique-o** com o conceito que é dono dele: **Message Action**, não **Action**. Entre contextos diferentes, deixe-o sem qualificação: o contexto já o **qualifica**.

### Discuta cenários concretos

Quando relações de domínio estiverem em discussão, faça teste de estresse com cenários específicos. Invente cenários que sondem casos de borda e forcem o usuário a ser preciso sobre as fronteiras entre conceitos.

### Referencie cruzado com o código

Quando o usuário declarar como algo funciona, verifique se o código concorda. Se encontrar uma contradição, traga à tona: "Seu código cancela Orders inteiros, mas você acabou de dizer que cancelamento parcial é possível. Qual está certo?"

### Atualize GLOSSARY.md na hora

Quando um termo for resolvido, atualize `GLOSSARY.md` ali mesmo. Não acumule para depois: capture na hora em que acontecem. Use o formato em [GLOSSARY-FORMAT.md](./GLOSSARY-FORMAT.md).

`GLOSSARY.md` deve ser totalmente desprovido de detalhes de implementação. Não trate `GLOSSARY.md` como spec, rascunho ou repositório de decisões de implementação. É um glossário e nada mais.

### Ofereça ADRs com parcimônia

Só ofereça criar um ADR quando as três condições forem verdadeiras:

1. **Difícil de reverter**: o custo de mudar de ideia depois é significativo
2. **Surpreendente sem contexto**: um leitor futuro vai se perguntar "por que fizeram assim?"
3. **Resultado de um trade-off real**: havia alternativas genuínas e você escolheu uma por motivos específicos

Se qualquer uma das três faltar, pule o ADR. Use o formato em [ADR-FORMAT.md](./ADR-FORMAT.md).
