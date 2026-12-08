# Triagem do Bugbot

Use esta referência quando o playbook Babysit (`../playbooks/babysit.md`) trata comentários do Bugbot ou de automação de review. O objetivo não é ignorar o Bugbot por padrão. O objetivo é parar de tratar todo comentário como uma mudança de código obrigatória.

## Rubrica de decisão

Classifique cada thread do Bugbot antes de agir:

- `fix`: O comentário aponta um problema plausível de correção, segurança, privacidade, perda de dados, auth, cobrança, migração, idempotência, corrida ou comportamento já entregue. Corrija no PR dono mais baixo, depois responda com o SHA do commit e resolva a thread.
- `dismiss`: O comentário casa um padrão ruidoso de baixo risco já documentado, e o código ou o contexto atual prova que a preocupação não precisa de mudança de código. Responda com um motivo curto e resolva a thread.
- `ask`: O comentário é novo, de alta severidade, de segurança, privacidade ou dados, ou ambíguo. Pergunte à pessoa em vez de chutar.

Na dúvida, pergunte. Pular um comentário ruidoso de qualidade de código é barato. Pular um bug real de dados ou de segurança não é.

## Formato de padrão aprendido

Acrescente padrões futuros nesta forma:

```markdown
### <short pattern name>

- Confidence: candidate | recurring | strong
- Skip when: <conditions that must be true>
- Do not skip when: <risk boundaries>
- Example signal: <phrases or code context that identify the pattern>
- Source: <PR/comment URL or short historical note>
```

Use `candidate` para um ou dois exemplos. Use `recurring` depois de várias dispensas reais. Use `strong` só quando o padrão é estreito, verificado repetidas vezes e de baixo risco.

## Candidatos recorrentes a pular

### Mudanças visuais intencionais de UI ou de design system

- Confidence: candidate
- Skip when: A descrição do PR, os screenshots, o review de design ou o código vizinho tornam a mudança visual explícita, e o comentário do Bugbot só repete que um default visual compartilhado mudou.
- Do not skip when: O comentário aponta acessibilidade, visibilidade de foco, navegação por teclado, contraste de cor, ou um contrato de API de componente que o PR não mudou de propósito.
- Example signal: Comments about focus outlines, button sizes, spacing, or shared component visual defaults where the owner replies "intentional" or "intended".

### Uso acima na stack, ou local à stack, que o Bugbot não vê

- Confidence: candidate
- Skip when: O Bugbot marca um export, componente, helper ou arquivo como não usado, e a lista de PRs e os diffs da forge ativa, os diffs acima na stack ou o contexto do PR mostram que um PR posterior da stack o usa.
- Do not skip when: O PR atual não faz parte de uma stack, o símbolo é API pública, ou o uso acima na stack não pode ser verificado.
- Example signal: "Exported component is never used" with a human reply like "used upstack".

### Duplicação temporária durante implementação paralela

- Confidence: candidate
- Skip when: O PR duplica de propósito uma quantidade pequena de código para manter um caminho novo paralelo a um caminho antigo que está sendo apagado, substituído ou provado.
- Do not skip when: O código duplicado muda segurança, cobrança, acesso a dados ou comportamento de API, ou uma abstração compartilhada de vida longa reduziria o risco com clareza.
- Example signal: "Significant duplication" or "duplicated validation logic" where the owner explains the old path will be deleted or the duplicate logic is intentionally local.

### Uma invariante existente de framework ou de componente cobre o aviso

- Confidence: candidate
- Skip when: A preocupação já está garantida por um componente compartilhado, um contrato de framework, uma invariante de tipo ou uma fonte única da verdade visível no diff atual ou no código vizinho.
- Do not skip when: A invariante é suposta e não imposta, depende de timing, ou cruza fronteiras de async ou de estado onde os valores podem divergir.
- Example signal: Comments about missing max-height on an inner popover when the shared popover enforces viewport bounds, or nullable values where the local checked value and passed value share the same source.

### Follow-up declarado pelo dono, ou limpeza adiada

- Confidence: candidate
- Skip when: O dono do PR diz explicitamente que o problema é um follow-up conhecido, o comportamento não piora com o PR atual, e o comentário não é sobre uma área de alto risco.
- Do not skip when: O agente age sem input do dono, o problema é comportamento de produto de severidade média ou alta, ou adiar faria merge de uma regressão nova.
- Example signal: "I'll worry about that later" or "we'll delete this eventually".

### Comentários de regra retirados pelo próprio autor, ou falso positivo explícito

- Confidence: recurring
- Skip when: O corpo do comentário ou uma resposta posterior do Bugbot diz explicitamente que o achado foi retirado, está conforme ou é falso positivo, e o agente consegue verificar a regra relevante localmente.
- Do not skip when: A única evidência é uma pessoa dizendo "false positive" num problema de alto risco, sem explicação.
- Example signal: A file-naming rule comment whose body says the file is already compliant.

## Pergunte por padrão

Não pule estas categorias sozinho, mesmo se um PR anterior dispensou algo parecido:

- Achados de segurança, privacidade, auth, cobrança, retenção de dados, dados de treino e fronteira de permissão.
- Achados de alta severidade.
- Achados de migração, schema, idempotência, concorrência e comportamento entre sistemas.
- Comentários em que a correção sugerida é pequena e reduz o risco com clareza, sem mudar a intenção do produto.

Dados históricos mostraram que pessoas às vezes dispensam comentários de segurança ou de fluxo de dados. Trate esses como julgamento do dono, não como regra de pular para o time inteiro.

## Aprendizados candidatos de babysits recentes

Anexe aqui aprendizados candidatos novos durante ou depois de um babysit, quando parecem úteis para o time mas ainda não estão maduros. Prefira promover candidatos recorrentes para a seção acima depois que vários PRs confirmarem o padrão.

### Reimplementações manuais de comportamento nativo do browser

- Confidence: candidate
- Skip when: Praticamente nunca. Quando um diff troca comportamento nativo do browser por um equivalente manual (sticky nativo → clones posicionados em JS, alvo de scroll nativo → eventos de wheel ou touch encaminhados, oclusão de ordem de pintura → masks ou clip-path), os achados de bug de lógica do Bugbot contra esse código têm sido consistentemente legítimos.
- Do not skip when: O achado trata de lacunas de encaminhamento de evento (wheel deltaMode, pans de touch, encadeamento de scroll nas bordas, tap slop), divergência de hit-testing de mask ou clip, ou corridas de timing entre observer e estado do React nesse código. O default é `fix`.
- Example signal: "masks do not affect hit-testing", "overlay blocks wheel scroll", "ignores deltaMode", "runs in the IntersectionObserver callback before React applies state".
- Source: one sticky-occlusion PR: six Bugbot passes, roughly eighteen findings, every one fixed rather than dismissed.

### Alegações de deriva de teste de contrato são baratas de verificar — rode o teste primeiro

- Confidence: candidate
- Skip when: Nunca pule a verificação em si. Ela custa um comando. Quando um PR entrega um teste de contrato que fixa prosa de protocolo ou de documentação (regexes sobre um SKILL.md, snapshot do texto do doc), e o Bugbot alega "the test no longer matches the doc" (ou o inverso), rode esse teste na ponta do PR antes de classificar. Uma rodada vermelha confirma a alegação na prática. Uma rodada verde é uma refutação concreta para a resposta de dispensa.
- Do not skip when: n/a — isto é um atalho de verificação, não um padrão de dispensa. Heurísticas de dispensa enxuta em passadas repetidas errariam aqui: testes que fixam prosa derivam exatamente PORQUE rodadas anteriores de correção editam a prosa.
- Example signal: "Contract test omits the pre-fix wait" on a PR whose earlier fix commits reworded the pinned passage; the test run on the tip failed on exactly the cited assertion.
- Source: one prose-pinning PR with eight Bugbot passes; the claim was real on pass 7 despite every earlier pass being fixed-and-resolved.

### Achado velho de security review já corrigido mais adiante no mesmo PR

- Confidence: candidate
- Skip when: Um security review agêntico (ou parecido) alega uma chamada de authz ou validação ausente, e a ponta atual do PR inclui com clareza esse portão exato (com testes), em geral acrescentado num commit posterior de endurecimento, depois que o review rodou.
- Do not skip when: O helper citado é no-op para o principal em discussão, a checagem roda depois do efeito colateral que ela guarda, ou falta cobertura para o principal alegado.
- Example signal: A HIGH "missing authorization check" finding while the exact guard is already called before the side effect on the tip.
- Source: one webhook-endpoint PR whose hardening commit postdated the review run.

### Alargar uma condição de erro estreita de propósito mascararia o erro real

- Confidence: candidate
- Skip when: O achado pede para alargar uma condição de erro estreita (um `errno` específico, um código de erro ou uma classe de status) para um catch-all, e essa estreiteza codifica uma distinção real. A forma canônica é um fallback de dependência gated em `ENOENT`: "o binário não está instalado" é uma situação diferente de "o comando rodou e falhou". Tentar de novo em qualquer saída diferente de zero reexecutaria uma falha legítima (não encontrado, auth expirada, rede) contra o fallback e depois reportaria o erro do fallback, escondendo o verdadeiro.
- Do not skip when: A condição estreita perde um caso da MESMA categoria (outro errno de "binário inutilizável" como `EACCES`, outra falha de transporte), o caminho não tratado perde dados ou deixa estado parcial, ou o retry é idempotente E o erro original ainda é mostrado.
- Example signal: "only retries when X fails with ENOENT … never tries the fallback even when a working Y exists", pointing at code whose fallback exists for a missing dependency rather than a failed operation.
- Source: one CLI-rename PR whose fallback existed for a missing binary rather than a failed command.
