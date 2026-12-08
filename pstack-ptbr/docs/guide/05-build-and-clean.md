# Construa a mudança e limpe o diff

Os playbooks de build compartilham uma disciplina. Diga o que você observou, e deixe o playbook exigir a evidência. Esta página mostra o que pôr no prompt para cada tarefa comum de build, depois o hábito de limpeza que mantém os diffs revisáveis.

## Prompt de cada playbook de build com o que você sabe

Um prompt de bug declara o sintoma e pede uma reprodução primeiro:

```text
/poteto-mode this command emits two records after a retry. repro first, then fix and verify.
```

Um prompt de feature declara o comportamento e o que não pode mudar:

```text
/poteto-mode add a --json flag. text output stays byte-identical. verify both forms.
```

Um prompt de refactoring fixa o comportamento antes de a estrutura se mover:

```text
/poteto-mode move parsing into one module, zero behavior change. record the current output first and prove it's unchanged after.
```

Um prompt de perf declara a medição, não uma impressão:

```text
/poteto-mode startup takes 1.8s on this fixture. trace it, fix the measured cause, show me before and after.
```

Cada um destes encaminha ao seu playbook ([Bug fix](../../skills/poteto-mode/playbooks/bug-fix.md), [Feature](../../skills/poteto-mode/playbooks/feature.md), [Refactoring](../../skills/poteto-mode/playbooks/refactoring.md), [Perf issue](../../skills/poteto-mode/playbooks/perf-issue.md)), e o playbook fornece os passos que você não digitou: reproduzir antes de corrigir, nomear a forma dos dados antes de implementar, fixar o comportamento antes de reestruturar, fazer profile antes de otimizar.

Para melhoria sustentada de um número, há o [playbook Hillclimb](../../skills/poteto-mode/playbooks/hillclimb.md). Dê a métrica, um alvo e um piso de tentativas, e ele faz loop de uma hipótese por vez com um harness de medição congelado. Ele guarda os ganhos e reverte todo o resto.

Os dois playbooks de perf rodam [`/benchmark-checklist`](../../skills/benchmark-checklist/SKILL.md) nos números. Perf issue veta a linha de base e todo número depois dela, e Hillclimb veta o harness antes de congelá-lo. [Verifique e entregue](./06-verify-and-ship.md#vet-a-measured-number-with-benchmark-checklist) mostra quando digitá-lo você mesmo.

Às vezes você quer a causa antes de qualquer correção. Para um sintoma ao vivo, como um vazamento, um spin de CPU ociosa ou um glitch visual, o [playbook Runtime forensics](../../skills/poteto-mode/playbooks/runtime-forensics.md) instrumenta o processo em execução. Para um profile que você já capturou, o [playbook Trace forensics](../../skills/poteto-mode/playbooks/trace-forensics.md) lê o artefato e mapeia o frame quente ao fonte. Os dois devolvem um diagnóstico, não uma correção:

```text
/poteto-mode here's a cpuprofile from the slow startup. tell me where the time goes and which source lines own it. no fix yet.
```

## Escreva o teste que falha primeiro com `/tdd`

Quando um bug tem um caminho de teste local barato, o prompt inteiro pode ser duas palavras:

```text
/tdd implement
```

No contexto, isso basta. [`/tdd`](../../skills/tdd/SKILL.md) escreve o menor teste que falha pela razão pretendida, depois a correção, depois roda o teste de novo. Se um teste precisasse de um setup largo de harness ou de mocks frágeis, a skill diz isso e usa a checagem executável mais próxima. Não force um teste onde um comando real é evidência mais forte.

## Carregue as regras de TypeScript pelo nome

[`typescript-best-practices`](../../skills/typescript-best-practices/SKILL.md) transforma os princípios de sistema de tipos em regras concretas: uniões discriminadas, `unknown` nas fronteiras, variantes exaustivas, tipos derivados de schema. Ela não carrega sozinha, então digite `/typescript-best-practices` quando uma tarefa tocar arquivos `.ts` ou `.tsx`.

## Limpe antes de commitar

O [playbook Opening a PR](../../skills/poteto-mode/playbooks/opening-a-pr.md) roda `/deslop` no diff antes de cada commit, e o poteto-mode aplica [`/unslop`](../../skills/unslop/SKILL.md) à descrição do PR e aos corpos de commit. `/deslop` vem no plugin `cursor-team-kit`, não no pstack. Se você não o tem, peça o mesmo desfecho em palavras simples: remova comentários narrativos, guardas sem sustentação, caminhos mortos de compatibilidade e edições sem relação.

Para prosa, `/unslop` recebe um alvo e quaisquer regras extras que você tenha:

```text
/unslop the readme changes, no emdashes
```

Você vai desenvolver o próprio atalho. A skill lê a intenção bem a partir de prompts secos como `unslop that, tighten it`.

## Tire os comentários com `/no-comments`

Comentários precisam da própria passada, e não do agente que os escreveu. Um autor defende os próprios comentários do jeito que você defenderia os seus. Então, antes do review, entregue-os a olhos novos:

```text
/no-comments the diff
```

[`/no-comments`](../../skills/no-comments/SKILL.md) dispara o [Comment Sicko](../../agents/comment-sicko.md), um revisor só de leitura com uma lista curta do que fica: cabeçalhos de licença, comentários de doc numa API pública, links que explicam o que o código não consegue, comportamento forçado por uma dependência externa que você não pode remodelar. Todo o resto sai. Uma surpresa no seu próprio código não ganha essa passada. O comentário volta como uma bandeira de refactor, e `/no-comments` corrige as bandeiras que aceita na causa raiz. Quando um comentário alega uma restrição, "do not remove", a skill oferece codificar a alegação como tipo, teste ou lint. De um jeito ou de outro, o comentário sai.

A divisão do trabalho vale manter clara. `/deslop` limpa slop do código, `/unslop` limpa da prosa, e `/no-comments` entrega os comentários a um revisor que não os escreveu.

**Armadilha:** limpeza não é polimento opcional. Um diff com comentários narrativos e peso morto defensivo lê como inacabado para quem revisa, e o código extra é onde o próximo bug se esconde. Se o diff parece estofado, diga `deslop it` antes de commitar, não depois que o review apontar.

Próximo: [Verifique e entregue](./06-verify-and-ship.md).
