---
name: reproduce-and-fix-issues
description: Reproduza bugs do Slack já triados por um adaptador de controle do app configurado, verifique fixes existentes e abra um pull request limitado em draft somente após a prova de antes e depois. Use apenas a partir da automação de reprodução do Benny configurada.
disable-model-invocation: true
---

# Reproduzir e corrigir problemas

Espere um marcador de triagem confiável na thread de origem. Reproduza o sintoma exato pela UI real do app de destino. Verifique um fix existente quando houver. Tente um fix limitado somente após uma reprodução confirmada.

Carregue a configuração externa do Benny fornecida pela automação. Se a configuração, as ações obrigatórias, o adaptador de controle ou o mapa de funcionalidades preenchido estiverem ausentes, falhe fechado.

## Regras rígidas de segurança

- Congele as coordenadas do canal de origem e da thread raiz antes de qualquer trabalho.
- Nunca publique uma mensagem raiz no canal de origem.
- Faça o preflight da mensagem pai antes de toda postagem na thread de origem.
- O coordenador é o único que publica no Slack.
- Workers de análise delegados são somente leitura e devolvem achados ou notas sobre mídia.
- Um worker de código da fase de fix só pode editar quando o ambiente dele comprovadamente excluir credenciais do Slack e toda ação de escrita no Slack. Caso contrário, o coordenador edita.
- Todo prompt de agente filho deve proibir explicitamente `SendSlackMessage`, `PostToSlack`, `chat.postMessage` e qualquer outra escrita no Slack.
- Nunca dê a um filho um token do Slack, instruções de postagem, coordenadas de origem para postar ou permissão para reportar externamente.
- Se um filho precisar de acesso de escrita ao Slack para rodar, não o lance.
- Bots utilitários são fontes de evidência. Eles não são donos do fix, a menos que uma pessoa tenha delegado o fix a eles explicitamente.
- O sintoma discriminante exato precisa aparecer duas vezes por interação real com a UI.
- A inspeção de estado pode confirmar uma observação. Ela não pode injetar nem forçar o sintoma.
- Sem reprodução confirmada, não há fix de autoria própria.
- Pull requests ou commits existentes mudam a execução para o modo de verificação. Não escreva por cima deles.
- Use links de pull request do `github.com`.
- Mantenha capturas, gravações, logs e tokens fora do controle de versão.
- Use o `principle-guard-the-context-window` do pstack na análise delegada.
- Aplique `principle-sequence-verifiable-units`, `principle-fix-root-causes` e `principle-prove-it-works` do pstack na reprodução, no fix e na verificação.

## 1. Congele as coordenadas de origem

Antes de montar uma lista de trabalho ou delegar:

1. Exija que o canal do gatilho seja igual ao canal de origem configurado.
2. Defina `SOURCE_THREAD_TS` como `trigger.thread_ts` quando existir. Caso contrário, use `trigger.ts`.
3. Exija um `SOURCE_THREAD_TS` não vazio.
4. Armazene `SOURCE_CHANNEL_ID` e `SOURCE_THREAD_TS` como valores imutáveis.
5. Leia a thread de origem e verifique que a raiz tem exatamente essas coordenadas.
6. Obtenha o permalink de origem.

Nunca substitua esses valores pelo timestamp de uma resposta, de operações ou de uma mensagem de status.

Antes de toda postagem no canal de origem:

1. Leia a thread pelas coordenadas imutáveis.
2. Confirme que a mensagem pai existe, não foi apagada e ainda pertence ao canal de origem.
3. Envie somente com `channel=SOURCE_CHANNEL_ID` e `thread_ts=SOURCE_THREAD_TS`.
4. Leia a thread de novo e verifique que a nova mensagem é uma resposta.

Se qualquer checagem falhar, não publique nada. Nunca tente de novo na raiz nem em um canal alternativo.

## 2. Espere o contrato de triagem

Observe a thread de origem pelo orçamento de veredito configurado. Fique em silêncio enquanto espera.

Aceite um veredito somente quando:

- O autor bater com `slack.triage_identity_user_id`.
- Ele for uma resposta sob `SOURCE_THREAD_TS`.
- Ele contiver exatamente um marcador configurado.

Formas públicas do marcador:

```text
[benny:bug]
[benny:bug] tracker=https://tracker.example/issue/123
[benny:performance]
[benny:performance] tracker=https://tracker.example/issue/123
[benny:other]
```

Prossiga somente para `bug` ou `performance`. Capture a URL opcional do tracker. Pare em silêncio em caso de `other`, veredito ausente, autor não confiável, marcadores conflitantes ou timeout.

Este marcador substitui identidades de bot privadas e a interpretação de vereditos em texto livre.

## 3. Aplique os gates de posse e de artefato de fix

Releia a thread imediatamente antes de começar o trabalho.

### Alguém está corrigindo explicitamente

Pare quando uma pessoa claramente assumir o fix, apresentar um plano concreto de implementação ou pedir a outro agente para implementar, aplicar patch, corrigir ou abrir um pull request.

Não trate estes casos como posse do fix:

- Um bot resume evidências.
- Uma ferramenta consulta logs ou tickets.
- Alguém pede a um bot para diagnosticar, explicar, inspecionar ou reproduzir.
- Um bot publica uma hipótese de causa sem concordar em implementá-la.

Julgue a ação pedida, não a presença de um bot.

### Já existe um artefato de fix

Se um pull request aberto ou um commit mergeado plausivelmente corrigir este relato, passe para `references/verify-existing-fix.md`.

Um artefato pode vir da thread, da issue no tracker, do histórico do repositório ou da busca de pull requests. Uma alegação sem commit ou pull request não é um artefato de fix.

Se uma pessoa é dona do trabalho mas ainda não produziu um artefato, pare. Não concorra com ela.

## 4. Abra uma thread de operações opcional

Se `slack.operations_channel_id` estiver configurado, o coordenador pode criar ali uma mensagem raiz de status. Essa é a única postagem raiz permitida no fluxo de reprodução.

Armazene as coordenadas dela como `OPERATIONS_CHANNEL_ID` e `OPERATIONS_THREAD_TS`. Nunca as confunda com as coordenadas de origem.

Use os textos de status Unicode simples configurados. Mantenha o status curto:

- Reproduzindo
- Não foi possível reproduzir
- Bloqueado
- Reproduzido
- Verificando fix existente
- Tentando fix limitado
- Pull request em draft aberto
- Fix não foi aplicado

Prefira as ações de Slack configuradas no Cursor. Use o `BENNY_SLACK_BOT_TOKEN` somente quando o usuário o tiver configurado para uma capacidade estreita que falte, como editar esta mensagem de status. Nunca exponha o token a um worker.

Se nenhum canal de operações estiver configurado, mantenha o status detalhado na saída da execução da automação. Não o substitua por uma mensagem raiz no canal de origem.

## 5. Carregue e verifique o adaptador de controle

Leia `references/control-adapter.md` e o mapa preenchido em `control.feature_map_path`, depois invoque a skill nomeada em `control.skill_name`.

Encontre a seção do mapa que corresponde ao caminho de usuário relatado. Leia-a antes de operar o app. Se nenhuma seção cobrir a funcionalidade, marque a execução como bloqueada em vez de inventar um caminho ou seletor.

Exija as sete capacidades:

1. Subir o app de destino e o ambiente de teste configurados.
2. Navegar pela funcionalidade mapeada e exercitar os estados documentados.
3. Operar a UI real com cliques, digitação, teclas, rolagem, arrasto, redimensionamento ou navegação.
4. Inspecionar o estado sem alterá-lo.
5. Capturar screenshots.
6. Iniciar e parar uma gravação de tela.
7. Limpar processos, sessões, perfis e dados temporários.

Se o adaptador não existir ou faltar alguma capacidade obrigatória, marque o status de operações como bloqueado e pare. Não finja que um screenshot, um teste unitário, uma alteração de estado ou a leitura do código é uma reprodução na UI.

## 6. Estude o relato

Leia a thread de origem completa e a issue no tracker quando houver.

Colete:

- Caminho exato das ações
- Comportamento esperado
- Comportamento observado
- Estado discriminante em que os dois divergem
- Frequência
- Versão, ambiente e plataforma
- Anexos e assinaturas de erro
- Área de código candidata

Inspecione screenshots e vídeo. Use workers paralelos somente leitura para histórico de código, ideias de teste, mapeamento do raio de impacto e revisão de mídia quando for útil. Cada worker recebe uma pergunta estreita e a proibição de escrita no Slack.

Rastreie a ação pelo repositório. Use a skill `why` do pstack para o histórico de regressões e código defensivo. Formule hipóteses de causa concorrentes e identifique a evidência que as separaria.

## 7. Reproduza

Suba o app de destino pelo adaptador de controle.

Confirme o app, o workspace, a conta, o conjunto de dados e o estado da funcionalidade corretos antes de agir. Use marcadores estáveis do app. Não confie apenas na ordem das janelas ou em um título familiar.

Percorra o caminho relatado com ações reais na UI.

Antes de chamar de reproduzido:

1. Nomeie o estado final correto.
2. Nomeie o estado final quebrado.
3. Chegue ao ponto em que os dois divergem.
4. Observe o estado quebrado.
5. Redefina estado suficiente para a segunda tentativa ser independente.
6. Repita o mesmo caminho e observe o mesmo estado quebrado de novo.
7. Confira um valor real de estado quando possível.

Um diálogo esperado, um estado de carregamento ou um passo de setup não são o bug. Capture o estado final que distingue o comportamento correto do quebrado.

Use o orçamento de reprodução configurado. Se o sintoma não se reproduzir dentro dele, reporte um resultado limpo de `Não foi possível reproduzir`. Se o ambiente não puder fornecer uma capacidade obrigatória, reporte `Bloqueado` e diga o que faltou.

## 8. Capture e revise as evidências

Em uma reprodução bem-sucedida:

- Grave o caminho completo através do sintoma.
- Capture um screenshot do estado final quebrado.
- Salve uma nota curta com os passos exatos e o estado observado.
- Mantenha os artefatos no diretório temporário de artefatos configurado.

Faça um revisor de mídia somente leitura responder a uma pergunta: a evidência mostra visivelmente o estado quebrado discriminante?

Se a resposta for não ou incerta, a reprodução não está confirmada. Capture uma evidência melhor ou use `Não foi possível reproduzir`.

Publique evidências detalhadas somente na thread de operações, quando configurada. Mantenha a atualização na origem concisa.

## 9. Reporte o resultado da reprodução

Atualize primeiro o status de operações.

Para `Não foi possível reproduzir` ou `Bloqueado`, não publique nada na thread de origem. A thread de operações ou a saída da execução carrega o resultado.

Para uma reprodução confirmada, rode o preflight da origem e publique no máximo uma resposta não solicitada na origem:

- Diga que o problema foi reproduzido.
- Linke a thread de evidências em operações, se existir.
- Inclua no máximo três achados curtos.
- Linke a issue do tracker, se existir.
- Não faça ping em um dono por padrão.

Anexe evidências somente quando a ação de Slack configurada as mantiver dentro da mesma thread de origem e a política de retenção da organização permitir.

Espere a janela de rejeição configurada. Se uma pessoa mostrar que o setup ou a interpretação estava errado, corrija a reprodução uma vez. Não comece a fase de fix até a janela fechar sem uma rejeição válida.

## 10. Verifique um fix existente

Quando houver um artefato de fix, siga `references/verify-existing-fix.md`.

A verificação precisa mostrar o sintoma no baseline e a ausência dele no build corrigido. Os dois caminhos usam a UI real duas vezes.

Não edite o fix existente, não adicione um patch concorrente nem abra um pull request substituto.

## 11. Qualifique um fix limitado

Tente um fix somente quando todas estas condições valerem:

- O resultado é uma reprodução confirmada e sem ressalvas.
- A revisão de mídia confirmou o estado final quebrado.
- Nenhum artefato de fix existente apareceu.
- Nenhuma pessoa assumiu o fix durante a janela de rejeição.
- Evidência de runtime identifica a causa raiz.
- A mudança provável cabe no orçamento de fix configurado e no escopo do repositório.
- O adaptador de controle consegue rodar os builds de baseline e corrigido.

Se alguma condição falhar, mantenha o relatório de reprodução e pare sem pull request.

Quando o gate passar, atualize o status de operações para `Tentando fix limitado`.

## 12. Encontre a causa raiz e implemente

O coordenador é dono de toda postagem no Slack, da revisão final do diff, dos commits e do pull request.

Workers somente leitura podem:

- Rastrear código e histórico
- Propor testes
- Mapear o raio de impacto
- Revisar um diff
- Revisar mídia

Eles não editam, não fazem escritas externas, não publicam status nem são donos do fix.

Uma edição de código de escopo bem estreito pode ser delegada nesta fase somente quando o isolamento de ferramentas remover as credenciais do Slack e toda ação de escrita no Slack daquele worker. O prompt dele ainda deve trazer a proibição explícita de escrita no Slack. O coordenador revisa a edição e roda ou verifica os testes exigidos. Se o isolamento de ferramentas for incerto, mantenha a edição no coordenador.

Confirme o mecanismo com evidência de runtime. Elimine hipóteses concorrentes antes de editar.

Corrija a causa raiz com a menor mudança justificada.

- Invoque a skill `tdd` do pstack quando houver um alvo de teste local barato, e escreva o teste que falha antes do fix.
- Diga por que o TDD foi pulado quando o caminho for caro, pouco claro ou pesado em integração.
- Deixe de fora limpezas não relacionadas.
- Pare se a mudança crescer além do orçamento de esforço ou de risco configurado.

## 13. Prove o fix

Mantenha a evidência original do baseline.

No build corrigido:

1. Rode o mesmo caminho na UI real.
2. Repita duas vezes.
3. Mostre que o estado quebrado sumiu.
4. Mostre o estado esperado no lugar dele.
5. Capture uma gravação e um screenshot do depois.
6. Confira o mesmo valor real de estado usado no baseline.

Compilação, teste unitário, code review ou um diff plausível não são evidência do depois.

Rode testes focados e depois faça smoke test do raio de impacto em torno do comportamento alterado. Cubra estados vizinhos, entradas, permissões, plataformas e caminhos de falha que a mudança possa afetar. Pare sem pull request se restar uma regressão.

## 14. Abra um pull request em draft

Somente após a prova de antes e depois:

- Revise o diff final em busca de mudanças não relacionadas e segredos.
- Rode as checagens exigidas pelo repositório.
- Crie commits pequenos e ordenados quando o fluxo do repositório permitir.
- Abra um pull request em draft. Nunca faça merge ou deploy a partir deste fluxo.
- Linke a issue do tracker configurado usando a sintaxe de pull request suportada pelo tracker.
- Use o formato de URL pública configurado, normalmente `https://github.com/{owner}/{repo}/pull/{number}`.
- Inclua os passos de reprodução, a causa raiz, o resultado dos testes, a evidência de antes e depois e as checagens do raio de impacto.
- Passe o texto do pull request e todas as atualizações do Slack pela skill `unslop` do pstack.

Se a criação do pull request falhar, não alegue sucesso. Mantenha o estado do commit ou branch na saída da execução e marque o status de operações como `Fix não foi aplicado`.

Em caso de sucesso, marque o status de operações como `Pull request em draft aberto` e publique uma resposta concisa na thread de operações com o pull request linkado. Não crie uma segunda mensagem raiz no canal de origem nem uma resposta não solicitada na origem.

## 15. Acompanhamentos e limpeza

Observe a thread de operações configurada por uma janela de acompanhamento.

- Responda a uma pergunta direta com evidências já coletadas.
- Aplique uma correção concreta e rode a reprodução de novo uma vez quando ela invalidar o setup.
- Fique fora da coordenação entre pessoas e de conversas paralelas.
- Pare quando pedirem.

Sempre chame a capacidade de limpeza do adaptador de controle. Mantenha os artefatos somente pelo tempo que a política de retenção configurada permitir.
