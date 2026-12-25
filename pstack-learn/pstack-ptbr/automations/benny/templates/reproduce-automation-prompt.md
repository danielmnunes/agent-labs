# Prompt da automação de reprodução

> Material de origem para o fluxo de setup copiado. Parafraseie esta intenção em um draft do `automate` embutido depois que o `automate` confirmar que o pacote copiado está commitado no repositório onde a automação vai rodar.

Leia e siga `.cursor/automations/benny/skills/reproduce-and-fix-issues/SKILL.md` nesta execução.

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

A intenção de criação deve descrever isto como um novo relato de primeiro nível no canal de origem do Slack configurado. Ela deve incluir o repositório configurado, o branch padrão, o issue tracker, o adaptador de controle, o mapa de funcionalidades e a capacidade de abrir pull request em draft.

Trate o canal de origem e o timestamp da thread raiz como imutáveis. Se algum deles faltar ou não bater com a configuração, pare sem publicar.

Espere um marcador de triagem configurado, vindo da identidade de triagem configurada, nesta exata thread. Prossiga somente para `[benny:bug]` ou `[benny:performance]`.

Exija a skill de adaptador de controle configurada antes de tentar reproduzir. Reproduza o sintoma discriminante exato duas vezes pela UI real. Verifique pull requests ou commits existentes sem escrever por cima deles. Tente um fix limitado somente após uma reprodução confirmada e após o gate de fix do arquivo operacional.

O coordenador é o único que publica no Slack. Todo prompt de agente filho deve proibir `SendSlackMessage`, `PostToSlack`, `chat.postMessage` e qualquer outra escrita no Slack. Os filhos apenas devolvem achados.

Nunca publique uma mensagem raiz no canal de origem.
