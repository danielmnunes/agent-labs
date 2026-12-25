# Verificar um fix existente

Use este modo quando um pull request aberto ou um commit mergeado plausivelmente corrigir o relato.

O artefato existente é o dono do fix. Verifique-o. Não o edite, não escreva um patch concorrente nem abra outro pull request.

## Qualifique o artefato

Exija um artefato concreto:

- Um pull request aberto com mudanças de código que tratam o sintoma
- Um pull request mergeado
- Um commit mergeado com código e intenção correspondentes

Uma alegação na thread, um status no tracker, um nome de branch ou uma hipótese de causa sem pull request ou commit não bastam.

Quando houver vários artefatos, escolha o que estiver linkado na thread de origem ou no tracker. Caso contrário, escolha o mais próximo do código afetado e diga por quê.

## Proteja a árvore de trabalho

Use um worktree isolado ou outro checkout limpo quando o repositório permitir. Não sobrescreva mudanças do usuário.

Registre:

- Revisão de baseline
- Revisão corrigida
- URL do pull request ou commit
- Entradas de build e de ambiente compartilhadas pelas duas execuções

Use links normais de pull request do `github.com`.

## Meça o baseline

Em um pull request aberto, use o branch base dele como baseline.

Em um fix mergeado, use a revisão imediatamente anterior ao fix quando ela compilar e representar o comportamento antigo.

Pelo adaptador de controle configurado:

1. Suba o app do baseline.
2. Confirme o app e o ambiente corretos.
3. Percorra o caminho relatado com ações reais na UI.
4. Observe o sintoma discriminante.
5. Redefina e repita.
6. Capture a gravação, o screenshot e a conferência de estado do baseline.

Se o sintoma não aparecer duas vezes no baseline, não há baseline. Não alegue que o fix funciona.

## Meça o build corrigido

Compile e rode o pull request ou o commit do fix com o mesmo ambiente e os mesmos dados.

1. Percorra o mesmo caminho na UI.
2. Repita duas vezes.
3. Confirme que o estado quebrado sumiu.
4. Confirme que o estado esperado aparece.
5. Capture a gravação, o screenshot e a mesma conferência de estado do depois.

Não pare na compilação ou nos testes. O resultado do depois precisa vir de um app corrigido em execução.

## Resultados

### Confirmado

O baseline reproduz duas vezes e o build corrigido resolve as duas.

- Marque o status de operações como verificado.
- Linke o artefato.
- Publique uma resposta concisa na thread de origem depois do preflight.
- Inclua o resultado de antes e depois.
- Não abra pull request.

### Fix insuficiente

O sintoma aparece tanto no baseline quanto no build corrigido.

- Marque o status de operações como reproduzido, mas não corrigido.
- Linke o artefato e diga que ele não resolveu o sintoma.
- Publique a atualização normal de reprodução confirmada na origem, se a execução ainda não a tiver usado.
- Não abra um pull request concorrente.

### Inconclusivo

O baseline não reproduz, o app corrigido não roda ou a evidência não mostra o estado discriminante.

- Não alegue sucesso.
- Diga qual metade não pôde ser medida.
- Mantenha o resultado na thread de operações ou na saída da execução.
- Não publique nada na thread de origem, a menos que uma pergunta direta exija resposta.

## Limpeza

Pare os dois builds, remova perfis temporários e capturas conforme a política de retenção e devolva o repositório ao estado anterior sem descartar trabalho do usuário.
