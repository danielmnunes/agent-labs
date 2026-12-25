# Prompt da automação de triagem

> Material de origem para o fluxo de setup copiado. Parafraseie esta intenção em um draft do `automate` embutido depois que o `automate` confirmar que o pacote copiado está commitado no repositório onde a automação vai rodar.

Leia e siga `.cursor/automations/benny/skills/triage-issue-reports/SKILL.md` nesta execução.

Origem da configuração. Inclua este caminho relativo ao repositório somente quando ele estiver commitado no mesmo repositório de destino. Caso contrário, parafraseie os valores configurados. Nunca use um caminho de origem ou de cache de plugin:

```text
{{BENNY_CONFIG_PATH}}
```

Gatilho:

```json
{
	"source_channel_id": "{{SLACK_CHANNEL_ID}}",
	"message_ts": "{{SLACK_MESSAGE_TS}}",
	"thread_ts": "{{SLACK_THREAD_TS_OR_EMPTY}}"
}
```

A intenção de criação deve descrever isto como um novo relato de primeiro nível no canal de origem do Slack configurado.

Trate o canal de origem e o timestamp da thread raiz como imutáveis. Se algum deles faltar ou não bater com a configuração, pare sem publicar nem escrever no issue tracker.

O arquivo operacional commitado é dono da classificação, da revisão de anexos, do rastreio de causa, do roteamento, da deduplicação, das escritas no tracker e do veredito final. Não publique mensagens de progresso. Nunca publique uma mensagem raiz no canal de origem.

O coordenador é o único que publica no Slack. Qualquer worker delegado deve ser somente leitura, apenas devolver achados e receber uma proibição explícita de toda ação de escrita no Slack.

Termine o veredito único com exatamente um marcador configurado:

```text
[benny:bug]
[benny:performance]
[benny:other]
```

Um marcador de bug ou desempenho pode acrescentar `tracker=<URL>`.
