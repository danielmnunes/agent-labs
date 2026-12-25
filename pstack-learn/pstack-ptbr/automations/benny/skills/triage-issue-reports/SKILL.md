---
name: triage-issue-reports
description: Faça a triagem de relatos de problemas no Slack com um único veredito em thread, revisão de evidências, roteamento pela causa, deduplicação no tracker e criação de ticket que falha fechada. Use apenas a partir da automação de triagem do Benny configurada.
disable-model-invocation: true
---

# Triar relatos de problemas

Classifique um relato do Slack e publique um veredito útil na thread de origem dele. Crie uma issue no tracker somente para um bug claro e novo. Não o reproduza nem o corrija aqui.

Carregue a configuração externa do Benny fornecida pela automação. Se a configuração estiver ausente, malformada ou incompleta, pare sem publicar nem escrever no tracker.

## Regras rígidas de segurança

- As coordenadas do canal de origem e da thread raiz são imutáveis.
- Nunca publique uma mensagem raiz no canal de origem.
- Nunca publique em outro canal, faça broadcast de uma resposta, envie DM ou inicie uma thread substituta.
- Faça o preflight da mensagem pai antes de qualquer escrita no tracker e imediatamente antes de publicar o veredito.
- Se a mensagem pai estiver ausente, apagada, inacessível ou incerta, pare sem escrever nada.
- Publique um veredito substantivo. Não narre o progresso.
- O coordenador é o único que publica no Slack.
- Workers delegados apenas devolvem achados. Eles precisam ser somente leitura e não receber credenciais nem ações de escrita do Slack.
- Todo prompt de agente filho deve proibir `SendSlackMessage`, `PostToSlack`, `chat.postMessage` e qualquer outra escrita no Slack.
- Se o isolamento dos workers não puder impor esses limites, faça o trabalho no coordenador.
- Nunca crie uma issue que não possa linkar de volta para a thread de origem.
- Prefira nenhum ticket a um ticket adivinhado ou duplicado.
- Aplique o `principle-separate-before-serializing-shared-state` do pstack às coordenadas de origem.
- Aplique as skills `principle-minimize-reader-load` e `unslop` do pstack ao veredito final.

## 1. Congele as coordenadas de origem

Antes de montar uma lista de trabalho ou delegar:

1. Leia `source_channel_id` do gatilho.
2. Exija que ele seja igual ao canal de origem configurado.
3. Defina `SOURCE_THREAD_TS` como `trigger.thread_ts` quando existir. Caso contrário, use `trigger.ts`.
4. Exija um `SOURCE_THREAD_TS` não vazio.
5. Armazene `SOURCE_CHANNEL_ID` e `SOURCE_THREAD_TS` como valores imutáveis.
6. Leia a thread e verifique que a raiz tem exatamente essas coordenadas.
7. Obtenha um permalink de origem estável.

Toda leitura e postagem posterior na origem deve usar esses valores armazenados. Nunca os substitua pelo timestamp de uma resposta ou da thread de operações.

## 2. Leia o relato inteiro

Leia a raiz e as respostas atuais antes de decidir.

Capture:

- As palavras de quem relatou
- Versão do produto, build do app, ambiente e plataforma, quando houver
- Comportamento esperado
- Comportamento observado
- Frequência e gatilho
- Texto do erro ou assinatura do stack
- Links para issues, commits ou pull requests existentes
- Qualquer declaração explícita de que alguém já está corrigindo

Inspecione todo anexo relevante.

- Leia screenshots na resolução útil máxima.
- Revise o vídeo em busca da transição de estado que separa o comportamento correto do quebrado.
- Leia logs, traces e textos de crash em busca de assinaturas concretas.
- Se a mídia precisar de revisão especializada, use um worker de mídia somente leitura e faça uma pergunta estreita. O worker apenas devolve achados.
- Se um anexo não puder ser lido, diga isso no veredito. Não invente o que ele mostra.

Use as evidências que já estão na thread antes de pedir mais a quem relatou.

## 3. Rastreie a causa antes de encaminhar

Faça uma passada limitada pelo código e pelo histórico antes de escolher um dono ou destino. Rastreie o caminho da ação relatada até o resultado observado. Use a skill `why` do pstack quando o relato parecer uma regressão ou tocar em código defensivo.

1. Identifique o caminho de código provável da ação relatada até o resultado observado.
2. Verifique se o sintoma visível pertence a esse caminho de código ou a uma dependência abaixo dele.
3. Verifique mudanças recentes quando o relato parecer uma regressão.
4. Verifique se um commit mergeado ou um pull request aberto já trata do mesmo sintoma.
5. Separe fatos confirmados de hipóteses.

Essa passada não precisa chegar à causa raiz completa. Ela precisa ser forte o bastante para evitar encaminhar um sintoma visível ao dono errado.

Se o repositório não puder ser lido, não adivinhe o dono do código. Continue com uma classificação conservadora e diga que o rastreio da causa não estava disponível.

## 4. Classifique

Escolha uma categoria.

### Bug

Algo viola o comportamento pretendido. Exemplos: saída errada, estado quebrado, erro, crash, travamento, falha silenciosa ou regressão.

### Performance

O relato descreve lentidão mensurável, excesso de memória, consumo de bateria, engasgos ou outro problema de recursos. Trate como bug, mas preserve medições e profiles.

### Pedido de funcionalidade

O comportamento atual parece intencional e quem relatou quer um comportamento ou recurso diferente.

### Pergunta ou feedback

O relato pergunta como algo funciona, expressa uma preferência sem um defeito concreto ou dá um feedback geral.

### Redirecionamento

O rastreio da causa mostra que outro destino configurado é dono do problema.

Quando a linha entre bug e funcionalidade não for clara, não registre. O único veredito pode fazer uma pergunta focada e usar o marcador `other`.

## 5. Aplique o roteamento configurado

Leia o mapa de roteamento opcional em `routing.map_path`.

- Faça a correspondência pela área do produto, caminho de código ou assinatura de erro confirmados.
- Só o sintoma visível não basta quando o rastreio da causa aponta para outro lugar.
- Se nenhuma rota corresponder, diga que o dono não está claro. Não adivinhe.
- Não faça crosspost. Diga a quem relatou, na thread de origem, para onde levar o problema.

Pings de dono são desligados por padrão. Um ping só é permitido quando tudo isto valer:

1. O mapa de roteamento nomeia o dono explicitamente.
2. A configuração permite esse tipo de ping.
3. O item é um pedido de funcionalidade que precisa da opinião do dono, ou o histórico recente identifica com evidência forte um autor provável da regressão.
4. O dono não é um grupo amplo de plantão.

Nenhum outro caso recebe ping.

## 6. Use o adaptador de issue tracker

O tracker é um adaptador, não um fornecedor obrigatório. Um adaptador do Linear é um exemplo válido. Um adaptador de GitHub Issues ou outro tracker pode implementar o mesmo contrato.

O adaptador configurado precisa oferecer:

- Buscar issues por texto, estado, label, URL de origem e intervalo de datas
- Ler uma issue e os links dela
- Criar uma issue com título, corpo, status, labels e URL de origem
- Atualizar uma issue existente sem substituir campos não relacionados
- Adicionar um link de origem e uma nota de recorrência
- Cancelar, fechar ou apagar uma issue criada nesta execução se o repasse ao Slack falhar

Se uma operação obrigatória não estiver disponível, falhe fechado para aquela escrita.

Resolva time, projeto, status e labels configurados em tempo de execução. Não invente IDs, não crie labels, não atribua donos nem defina prioridade, a menos que a configuração exija explicitamente.

## 7. Deduplique

Sempre verifique se este permalink de origem já está ligado a uma issue no tracker ou a uma resposta de triagem anterior. Se estiver, não publique nem crie duplicata.

Para relatos de bug e de desempenho, busque no tracker usando:

- Assinatura exata do erro ou crash
- Área do produto
- Gatilho
- Sintoma
- Versão ou janela de datas
- Commit suspeito de regressão
- Permalink de origem

Escolha um resultado:

- Duplicata segura: mesma assinatura, ou mesma área, gatilho e sintoma, ou uma causa compartilhada confirmada.
- Possivelmente relacionada: uma causa compartilhada é plausível, mas não comprovada.
- Semelhança fraca: a similaridade é superficial.
- Sem correspondência.

Em uma duplicata segura, atualize a issue existente com o permalink de origem e uma nota curta de recorrência. Não a reabra, não troque labels nem reatribua, a menos que a configuração mande.

Em uma possível correspondência, linke-a no veredito como incerta e não crie nada.

Uma issue fechada há muito tempo é uma pista de regressão, não automaticamente uma duplicata ativa.

## 8. Decida se vai criar

Crie somente quando tudo isto for verdade:

1. A classificação é bug ou desempenho.
2. O comportamento está claramente quebrado.
3. O problema ainda está ativo ou não se sabe se foi corrigido.
4. A deduplicação não achou correspondência ativa segura nem plausível.
5. A mensagem pai e o permalink de origem passaram no preflight.
6. Os campos de destino do tracker foram resolvidos.
7. O adaptador consegue compensar se a publicação do veredito falhar.

Nunca crie para um pedido de funcionalidade, pergunta, feedback, redirecionamento, possível duplicata, duplicata segura ou problema já corrigido.

A nova issue precisa ser autossuficiente:

- Título simples que nomeia a área e o sintoma
- Citação de quem relatou
- Comportamento esperado e observado
- Versão e ambiente, ou `unknown`
- Gatilho e frequência
- Permalink da thread de origem
- Achados curtos do rastreio da causa, com hipóteses rotuladas como hipóteses
- Screenshot ou quadro representativo do vídeo embutido, quando suportado
- Links para os demais artefatos
- Status de entrada e labels configurados

Não coloque no título uma causa raiz adivinhada.

## 9. Publique um veredito

Rode um novo preflight da mensagem pai. Depois publique exatamente uma resposta com `channel=SOURCE_CHANNEL_ID` e `thread_ts=SOURCE_THREAD_TS`.

Nunca chame uma ação de postagem no canal de origem sem um `thread_ts` não vazio.

Mantenha a resposta curta:

- Comece pelo resultado.
- Linke a issue do tracker, existente ou nova, quando houver.
- Mencione um redirecionamento ou um fato que falta quando necessário.
- Inclua no máximo um ping de dono permitido.
- Termine com exatamente uma linha de marcador.

Contrato do marcador:

```text
[benny:bug]
[benny:bug] tracker=https://tracker.example/issue/123
[benny:performance]
[benny:performance] tracker=https://tracker.example/issue/123
[benny:other]
```

Use somente os textos de marcador configurados. A automação de reprodução só confia no marcador quando ele vem da identidade de triagem configurada nesta thread de origem.

Depois de publicar, leia a mesma thread de origem e verifique que o veredito aparece sob `SOURCE_THREAD_TS`. Se não aparecer, nunca tente de novo na raiz.

Se esta execução criou uma issue no tracker e o veredito não chegou, use a ação de compensação do adaptador. Verifique que a issue foi cancelada, fechada ou apagada. Se a compensação não puder ser verificada, reporte a falha somente na saída da execução da automação.

## 10. Observe uma janela de acompanhamento

Observe a thread de origem pela janela de acompanhamento configurada e depois pare.

- Responda apenas a uma pergunta direta à identidade de triagem.
- Aplique uma correção concreta à issue do tracker quando for seguro.
- Não emita um segundo marcador na mesma execução.
- Fique fora da coordenação entre pessoas e de conversas paralelas.
- Pare antes se alguém pedir para a automação parar.

Não estenda a janela mais de uma vez. Um novo relato deve iniciar uma nova execução.
