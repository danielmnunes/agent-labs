# Formato de ADR

ADRs vivem em `docs/adr/` e usam numeração sequencial: `0001-slug.md`, `0002-slug.md`, etc.

Crie o diretório `docs/adr/` preguiçosamente: só quando o primeiro ADR for necessário.

## Template

```md
# {Short title of the decision}

{1-3 sentences: what's the context, what did we decide, and why.}
```

É isso. Um ADR pode ser um único parágrafo. O valor está em registrar *que* uma decisão foi tomada e *por quê*, não em preencher seções.

## Seções opcionais

Inclua-as apenas quando agregarem valor genuíno. A maioria dos ADRs não vai precisar.

- **Considered Options**: só quando as alternativas rejeitadas valem ser lembradas
- **Consequences**: só quando efeitos downstream não óbvios precisarem ser apontados

## Quando uma decisão muda

O código diz _o que_ o app faz, e continua sendo a fonte de verdade para isso. Um ADR acrescenta o _porquê_. Quando o código avança além de um ADR, escreva um novo ADR para a nova decisão, liste a abordagem antiga nas Considered Options dele ("fizemos isto, e o descartamos, porque...") e apague o ADR antigo. O Git guarda. Apague também qualquer ADR que não passe do critério abaixo.

## Numeração

Varra `docs/adr/` pelo maior número existente e incremente um.

## Quando oferecer um ADR

Todas as três condições precisam ser verdadeiras:

1. **Difícil de reverter**: o custo de mudar de ideia depois é significativo
2. **Surpreendente sem contexto**: um leitor futuro vai olhar o código e se perguntar "por que diabos fizeram assim?"
3. **Resultado de um trade-off real**: havia alternativas genuínas e você escolheu uma por motivos específicos

Se uma decisão é fácil de reverter, pule: você simplesmente vai revertê-la. Se não é surpreendente, ninguém vai se perguntar por quê. Se não havia alternativa real, não há nada a registrar além de "fizemos a coisa óbvia."

### O que se qualifica

- **Forma arquitetural.** "Estamos usando um monorepo." "O write model é event-sourced, o read model é projetado no Postgres."
- **Padrões de integração entre contextos.** "Ordering e Billing se comunicam via eventos de domínio, não HTTP síncrono."
- **Escolhas de tecnologia que carregam lock-in.** Banco de dados, message bus, provedor de auth, alvo de deploy. Não toda biblioteca: só as que levariam um trimestre para trocar.
- **Decisões de fronteira e escopo.** "Dados de Customer são de propriedade do contexto Customer; outros contextos os referenciam só por ID." Os "não" explícitos valem tanto quanto os "sim".
- **Desvios deliberados do caminho óbvio.** "Estamos usando SQL manual em vez de ORM porque X." Qualquer coisa em que um leitor razoável assumiria o contrário. Esses impedem o próximo engenheiro de "consertar" algo que era deliberado.
- **Restrições não visíveis no código.** "Não podemos usar AWS por requisitos de compliance." "Tempos de resposta devem ficar abaixo de 200ms por causa do contrato com a API parceira."
- **Alternativas rejeitadas quando a rejeição não é óbvia.** Se você considerou GraphQL e escolheu REST por motivos sutis, registre; senão alguém vai sugerir GraphQL de novo em seis meses.
