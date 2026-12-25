# Formato de Learning Record

Learning records vivem em `./learning-records/` e usam numeração sequencial: `0001-slug.md`, `0002-slug.md`, etc. Crie o diretório preguiçosamente: só quando o primeiro registro for escrito.

São o equivalente de ensino dos ADRs: capturam lições não óbvias, insights-chave e conhecimento prévio declarado que vão direcionar sessões futuras. São usados para calcular a zona de desenvolvimento proximal.

## Template

```md
# {Short title of what was learned or established}

{1-3 sentences: what was learned (or what prior knowledge was established), and why it matters for future sessions.}
```

Esse é o formato inteiro. Um learning record pode ser um único parágrafo. O valor está em registrar _que_ isso agora é sabido e _por que_ muda o que ensinar a seguir, não em preencher seções.

## Seções opcionais

Inclua-as apenas quando agregarem valor genuíno. A maioria dos registros não vai precisar.

- **Status** no frontmatter (`active | superseded by LR-NNNN`): útil quando um entendimento anterior se revela errado e é substituído.
- **Evidence**: como o usuário demonstrou o entendimento (uma pergunta respondida, um exercício completado, experiência prévia citada). Útil quando a alegação pode ser revisitada.
- **Implications**: o que isso destrava ou descarta para sessões futuras. Vale registrar quando não óbvio.

## Numeração

Varra `./learning-records/` pelo maior número existente e incremente um.

## Quando escrever um learning record

Escreva um quando qualquer destes for verdadeiro:

1. **O usuário demonstrou entendimento genuíno de algo não trivial**: não só exposição, mas evidência de que consegue usar o conceito corretamente. Isso estabelece um novo piso para o que ensinar a seguir.
2. **O usuário revelou conhecimento prévio**: "eu já sei X." Registre para que sessões futuras não reensine. Registre também a _profundidade_ alegada.
3. **Um equívoco foi corrigido**: o usuário antes acreditava em algo errado e agora vê por quê. Esses são de alto valor: preveem tropeços futuros em tópicos relacionados.
4. **A missão mudou em resposta ao aprendizado**: o usuário descobriu que se importa com algo diferente do que pensava. Faça link cruzado com [[MISSION.md]] e atualize-o.

### O que _não_ se qualifica

- Material que foi apenas coberto. Cobertura não é aprendizado. Espere evidência.
- Logs de atividade sessão a sessão. Learning records não são um diário: são insights de nível de decisão.

## Substituição

Quando um registro posterior contradiz um anterior (o entendimento do usuário se aprofundou ou foi corrigido), marque o registro antigo com `Status: superseded by LR-NNNN` em vez de apagá-lo. A história de como o entendimento evoluiu é ela mesma um sinal útil.
