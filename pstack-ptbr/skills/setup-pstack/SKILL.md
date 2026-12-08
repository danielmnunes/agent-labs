---
name: setup-pstack
description: Configure quais modelos o pstack usa por papel e com qual orçamento de raciocínio. Detecta os modelos disponíveis e escreve uma regra sempre aplicada que substitui os padrões das skills. Use para /setup-pstack, "configure pstack models", "configure os modelos do pstack", "pstack budget", "orçamento do pstack", ou para mudar as escolhas de modelo do pstack.
---

# Configure o pstack

Escreva `~/.cursor/rules/pstack-models.mdc`, uma regra sempre aplicada que define o modelo do pstack por papel.

## Passos

### 1. Detecte os modelos disponíveis

Enumere os slugs de modelo que você pode passar a um subagente de `Task` nesta sessão. Essa é a fonte confiável. Se o Cursor também expõe uma API ou CLI de modelos que lista os modelos a que a pessoa tem direito, prefira-a para completar. Se você não consegue detectar nenhum, peça à pessoa que cole os slugs a que ela tem acesso. Nunca escreva um slug real que você não confirmou estar disponível. Os aliases `inherit-parent` e `auto` são sempre válidos mesmo não sendo slugs detectados.

### 2. Carregue o estado atual

O mapeamento padrão de papel para modelo é a forma da regra mostrada no passo 5 abaixo. Se `~/.cursor/rules/pstack-models.mdc` já existe, leia-o e trate a linha `# budget` e os valores de papel como as escolhas atuais. Senão, parta desses padrões. Uma linha cujo papel não está no passo 5, como `hardest tasks`, `architect runners`, `reflect tooling` ou `why investigators`, vem de um papel aposentado. Derrube-a.

Padrões mais velhos punham outro modelo Gemini, depois `gemini-4-neon-high`, no assento de painel. Então, em qualquer regra, uma entrada `gemini-4-neon-high`, ou uma entrada `gemini-4-*` que não seja `gemini-4-neon-*`, num papel de painel (`arena runners`, `arena cross-judge pool`, `interrogate reviewers`) é um padrão velho. Cada uma vira `gemini-4-neon-xhigh`. Uma entrada Gemini 4 Neon em qualquer outro nível é escolha da pessoa e fica. Diga à pessoa quais entradas você substituiu.

Uma regra sem a linha `# defaults: 3` vem de um setup mais antigo. Esse setup escreveu uma linha para todo papel, então alguns dos valores são padrões velhos, não escolhas. Antes do passo 3, substitua estes valores:

- Uma lista de `arena cross-judge pool` com exatamente uma entrada `claude-fable-*`, uma entrada `claude-opus-*` e uma entrada `gemini-*`, em qualquer ordem, toma a lista do passo 5 desse papel. Fable e Opus são um vendor, então a entrada Fable só poderia julgar onde a entrada Opus também poderia.
- Uma linha `# budget: unlimited` vira `large`, porque nenhum papel roda acima de `xhigh`.
- Se a regra também não tem a linha `# defaults: 2`, um slug velho é um que casa com `grok-*`. Um slug velho em `feature, refactoring`, `bug-fix`, `perf-issue`, `hillclimb` ou `swarm workers` toma o padrão do passo 5 desse papel. Num papel de painel (`arena runners`, `arena cross-judge pool`, `interrogate reviewers`), uma lista de exatamente uma entrada `claude-opus-*` e um slug velho, em qualquer ordem, toma a lista do passo 5 desse papel. Em qualquer outra lista, cada slug velho vira `claude-opus-5-5-high-fast`.

Todo outro valor é escolha da pessoa e fica, inclusive um slug velho em qualquer outro papel e todo valor `inherit-parent` ou `auto`. Diga à pessoa quais valores você substituiu.

### 3. Orçamento, mapa e confirmação

**(a) Peça um orçamento.** Prefira AskQuestion a texto livre. Ofereça estas três opções com estes rótulos exatos, e nomeie o orçamento atual quando a regra registra um. Sem regra, diga que `large` casa com os padrões das skills.

- `large — xhigh reasoning`
- `medium — high reasoning`
- `small — medium reasoning`

**(b) Aplique.** Construa a tabela de trabalho a partir dos padrões das skills, e numa nova rodada mantenha qualquer papel que você mudou por família, lista ou alias (`inherit-parent`, `auto`). As famílias são as que a Fase A da skill **arena** define, então Fable é a própria família. Cada papel tem um esforço alvo, que é o esforço do padrão dele movido pelo orçamento. `large` mantém, `medium` desce um degrau, e `small` desce dois degraus, na escada `xhigh` > `high` > `medium` > `low`. Nenhum papel roda acima de `xhigh`, e um alvo no fundo da escada fica ali. A maioria dos padrões está em `xhigh`, e cada rótulo de orçamento nomeia onde esses pousam. Ponha o token de esforço de todo slug real no papel, inclusive entradas de painel, no alvo do papel. O token de esforço é o último token, ou o anterior a um `fast` final. Se o resultado não é um slug detectado, use o slug detectado da mesma família com o maior esforço em ou abaixo do alvo, senão marque o papel como precisando de uma escolha. `inherit-parent` e `auto` não mudam. Então `medium` transforma `claude-opus-5-5-xhigh-fast` em `claude-opus-5-5-high-fast` e `claude-opus-5-5-high-fast` em `claude-opus-5-5-medium-fast`, e `small` transforma-os em `claude-opus-5-5-medium-fast` e `claude-opus-5-5-low-fast`. Opus 5.5 sempre roda o slug `-fast`, então todo valor de Opus 5.5 termina em `-fast`. Fable 5.2 e Gemini não têm slug fast, então nunca escreva um. Slugs de Gemini 4 Neon vão de `low` a `xhigh` sem slug `max` ou `fast`, então o assento dele roda em `gemini-4-neon-xhigh`, o slug de topo. Uma entrada Gemini 4 Neon num papel de painel toma o próprio alvo, `xhigh` movido pelo orçamento, então `large` mantém `gemini-4-neon-xhigh`, `medium` escreve `gemini-4-neon-high`, e `small` escreve `gemini-4-neon-medium`.

**(c) Mostre os papéis e confirme.** Mostre todo papel com o modelo, marcando qualquer slug real fora do conjunto detectado como precisando de uma escolha. Liste também cada linha que o passo 2 derrubou. Pergunte se aceita como está ou muda papéis específicos, oferecendo os modelos detectados em `xhigh` ou abaixo mais `inherit-parent` e `auto` (os dois significam: este papel roda no modelo do chat pai, que é como quem usa Auto continua no Auto) como opções. Prefira AskQuestion a texto livre. Para papéis de painel (arena runners, interrogate reviewers) o valor é uma lista, e um subagente roda por entrada, inclusive entradas de alias, então o comprimento da lista define a contagem. `arena cross-judge pool` também é uma lista, mas a Arena roda um juiz. Ela tenta só valores de um vendor diferente do pai, na ordem da lista, então ordene por preferência. Fable e os outros modelos Claude são um vendor. Um valor `inherit-parent` ou `auto` nunca julga. `swarm workers` é o modelo padrão de todo worker a menos que uma corrida ou comparação atribua outro modelo por braço.

### 4. Valide

Todo slug real escrito precisa estar no conjunto detectado e em `xhigh` ou abaixo. `inherit-parent` e `auto` sempre passam. Se um slug real escolhido não está disponível, pare e pergunte de novo.

### 5. Escreva a regra

Escreva `~/.cursor/rules/pstack-models.mdc` com `alwaysApply: true`, a linha `# defaults: 3`, uma linha `# budget` com o rótulo escolhido e o esforço que esse rótulo nomeia, e uma linha por papel, usando os mesmos rótulos que o poteto-mode usa. Sobrescreva o arquivo inteiro para novas rodadas continuarem idempotentes. Forma:

```
---
description: pstack per-role model choices (overrides skill defaults)
alwaysApply: true
---
# pstack model configuration. One line per role. Delete a line to fall back to the skill default.
# `inherit-parent` or `auto` as a value: the role runs on the parent chat model (omit Task `model` and spawn `generalPurpose`). Alias entries in a panel list still count toward its fan-out.
# defaults: 3
# budget: large (xhigh)
feature, refactoring: claude-opus-5-5-xhigh-fast
bug-fix: claude-opus-5-5-xhigh-fast
perf-issue: claude-opus-5-5-xhigh-fast
hillclimb: claude-opus-5-5-xhigh-fast
judgment and prose: claude-opus-5-5-xhigh-fast
arena runners: claude-fable-5-2-high, claude-opus-5-5-high-fast, gemini-4-neon-xhigh
arena cross-judge pool: claude-opus-5-5-high-fast, gemini-4-neon-xhigh
swarm workers: claude-opus-5-5-high-fast
interrogate reviewers: claude-fable-5-2-high, claude-opus-5-5-high-fast, gemini-4-neon-xhigh
```

### 6. Confirme

Diga à pessoa que a regra foi escrita e que ela se aplica a sessões novas. Rodar esta skill de novo a atualiza.

### 7. Ofereça uma skill de verificação (opcional)

Cheque se o projeto tem um jeito de dirigir o app real para prova (uma skill `verify-*`, ou um harness existente). Se não, ofereça uma vez: "quer uma skill de verificação local ao projeto, para os agentes dirigirem o app como uma pessoa faz e provarem que as mudanças funcionam? Posso gerar uma com /create-verification-skill." No sim, invoque `/create-verification-skill` (resolve onde o pstack estiver instalado: workspace, usuário ou plugin). No não, siga sem insistir.

### 8. Ofereça uma skill de verificação formal (opcional)

Cheque se o projeto já tem uma skill de verificação formal (uma skill de projeto que roda um model checker, uma prova ou outro verificador contra o código). Se não, ofereça uma vez: "quer uma skill de verificação formal, para os agentes provarem que uma propriedade-chave do seu código vale em todo caso no escopo, não só nos casos que os testes alcançam? Posso gerar uma com /create-formal-verification-skill." No sim, invoque `/create-formal-verification-skill` (resolve onde o pstack estiver instalado: workspace, usuário ou plugin). No não, siga sem insistir.
