# benny

o benny entrega duas cursor automations para relatos de problemas no slack. uma faz a triagem de cada relato. a outra reproduz bugs confirmados e pode preparar um pequeno fix em draft.

os arquivos deste diretório são fontes inativas de setup e de automação. eles não aparecem como slash skills.

## como configurar

1. aponte o cursor para [`FOR_AGENTS.md`](./FOR_AGENTS.md) e informe o repositório de destino.
2. deixe o setup mesclar este diretório inteiro no destino, em `.cursor/automations/benny/`. ele precisa preservar os arquivos que só existem no destino e revisar conflitos em vez de sobrescrever edições locais.
3. deixe o setup habilitar o pstack no `.cursor/settings.json` do repositório de destino para as dependências compartilhadas:

```json
{
	"plugins": {
		"pstack": { "enabled": true }
	}
}
```

4. mantenha a configuração do usuário fora do pacote copiado, por exemplo em `.cursor/benny/`. adapte [`configuration.example.yaml`](./templates/configuration.example.yaml) e [`feature-map.example.md`](./skills/reproduce-and-fix-issues/references/feature-map.example.md).
5. faça commit de `.cursor/settings.json`, de `.cursor/automations/benny/` e de qualquer configuração sem segredos antes de habilitar qualquer uma das automações.
6. revise cada draft de automação nova ou atualize as automações existentes nos editores delas. depois envie um relato de teste inofensivo e verifique que toda postagem no canal de origem fica na thread original.
