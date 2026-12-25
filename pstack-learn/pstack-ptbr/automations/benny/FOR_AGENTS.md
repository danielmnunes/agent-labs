# intenção de automação do benny

## o que eu quero automatizar

quero duas cursor automations que trabalhem juntas em um canal de problemas do slack.

### automação 1: triagem dos relatos

- gatilho: quando alguém publicar um novo relato de primeiro nível no canal de origem do slack que configurei, quero que esta automação comece nesse relato e guarde as coordenadas da thread original.
- comportamento: quero que ela leia a thread e os anexos, classifique o relato como bug ou problema de desempenho, pedido de funcionalidade, pergunta ou feedback, ou redirecionamento, e rastreie a camada provavelmente responsável antes de encaminhar.
- tracker: quero que ela procure duplicatas no tracker que configurei, atualize uma duplicata segura e só crie um ticket para um bug claramente novo.
- ferramentas: quero acesso de leitura e resposta em threads do slack, a integração com o meu tracker e o meu mapa de roteamento opcional.
- resultado: quero exatamente uma resposta na thread de origem, com um veredito curto e `[benny:bug]`, `[benny:performance]` ou `[benny:other]`. um marcador de bug ou desempenho pode incluir a url do tracker.
- limite: nunca quero que esta automação publique uma mensagem raiz no canal de origem.

### automação 2: reproduzir e corrigir bugs confirmados

- gatilho: quero que esta automação comece a partir do mesmo novo relato de primeiro nível, ou de outro gatilho suportado escolhido no setup, e então espere o marcador de triagem confiável na thread original.
- gates: quero que ela pare quando alguém claramente for o dono do fix. se um pull request existente ou um commit já mergeado puder corrigir o relato, quero verificação em vez de uma mudança concorrente.
- comportamento: quero que ela use o meu adaptador de controle e o meu mapa de funcionalidades, reproduza o sintoma exato duas vezes pela ui real e capture screenshots, vídeo e uma conferência de estado somente leitura.
- fix: quero que ela verifique pull requests existentes sem escrever por cima deles. depois de uma reprodução confirmada, ela pode fazer uma única tentativa limitada de corrigir a causa raiz, usar tdd quando o teste for barato, fazer smoke test do raio de impacto e abrir um pull request em draft somente quando a prova de antes e depois passar.
- ferramentas: quero acesso de leitura e resposta em threads do slack, acesso ao repositório e ao histórico, criação de pull request em draft, o meu tracker e o meu adaptador de controle.
- resultado: quero evidências e um resultado verificado nas threads de origem ou de operações (opcional), mais um pull request em draft opcional. as atualizações devem ser concisas.
- limite: nunca quero que esta automação publique uma mensagem raiz no canal de origem.

### regras compartilhadas

- quero que as coordenadas do canal de origem e da thread raiz permaneçam imutáveis durante toda a execução.
- trato bots utilitários e de debug como evidência, não como delegação ou dono do fix.
- permito que subagentes ajudem, mas eles não podem publicar no slack nem receber credenciais do slack.
- quero este pacote inteiro commitado em `.cursor/automations/benny/` no repositório de destino. os arquivos `SKILL.md` dele são instruções diretas das automações, não skills de plugin registradas.
- quero o pstack habilitado pelo `.cursor/settings.json` commitado no repositório de destino somente para dependências compartilhadas, como `why`, `tdd`, `unslop` e as skills de princípios necessárias.
- quero que cada prompt de automação ativa leia diretamente o seu arquivo operacional commitado. não quero caminhos de cache de plugin, trechos copiados nem descoberta por slash skill.
- mantenho configuração do usuário, mapas de funcionalidades, mapas de roteamento e segredos fora de `.cursor/automations/benny/`, para que atualizações do pacote não os sobrescrevam.
- quero que as duas automações falhem fechadas quando coordenadas do canal, acesso ao tracker, adaptador de controle ou mapa de funcionalidades estiverem ausentes ou incertos.
- quero apenas pull requests em draft. não faça merge nem deploy.

### minha configuração

- canal de origem do slack: `<channel>`
- canal de operações opcional: `<channel or none>`
- repositório e branch padrão: `<repo>`, `<branch>`
- tracker: `<type, team, project, labels, intake status>`
- mapa de roteamento: `<path or none>`
- identidade de triagem: `<slack identity>`
- skill de controle: `<configured skill or adapter>`
- mapa de funcionalidades: `<committed same-repo path outside the copied pack, or behavior to paraphrase>`
- modelos: `<triage, reproduce, code, media review>`
- textos de status com emoji: `<seen, reproducing, reproduced, blocked, fixing, failed, pull request opened>`
- orçamentos: `<polling, verdict wait, follow-up, repro, rejection, fix>`
- capacidade opcional do token de bot: `<none, file download, or editable operations status>`

comece por [`configuration.example.yaml`](./templates/configuration.example.yaml) e [`feature-map.example.md`](./skills/reproduce-and-fix-issues/references/feature-map.example.md). copie e preencha os dois fora deste pacote, por exemplo em `.cursor/benny/`. guarde valores secretos em um gerenciador de segredos ou no ambiente.

## para o agente

a pessoa entra no setup apontando o cursor para este arquivo. não procure nem invoque uma slash skill benny descoberta.

1. pergunte qual repositório vai rodar as automações.
2. trate o diretório que contém este `FOR_AGENTS.md` como o pacote de origem.
3. mescle o pacote de origem inteiro em `<target-repository>/.cursor/automations/benny/`.
4. preserve todo arquivo que só exista no destino. nunca apague arquivos não relacionados nem sobrescreva configuração do usuário, mapas de funcionalidades ou mapas de roteamento.
5. quando um arquivo existente no destino, em um caminho gerenciado pela origem, for diferente, revise o diff e mescle sem descartar edições locais. se a posse for ambígua, pare e pergunte antes de substituí-lo.
6. verifique que o `FOR_AGENTS.md` copiado e o `skills/setup-benny/SKILL.md` existem no repositório de destino.
7. leia e siga `.cursor/automations/benny/skills/setup-benny/SKILL.md` diretamente do repositório de destino.

quero que você mescle esta entrada no `.cursor/settings.json` do repositório de destino:

```json
{
	"plugins": {
		"pstack": { "enabled": true }
	}
}
```

preserve toda configuração e todo plugin não relacionados. preserve comentários e a sintaxe jsonc válida quando o arquivo existente usar jsonc.

quero uma verificação feita por um agente novo com raiz no repositório de destino. confirme que `why`, `tdd`, `unslop` e as skills de princípios do pstack usadas pelo benny resolvem no escopo do projeto. não conte skills carregadas da sessão atual nem de uma instalação no escopo do usuário.

se plugins no escopo do projeto não estiverem disponíveis ou alguma dependência compartilhada não resolver, pare e explique o que falhou. não adicione `.cursor/automations/benny/skills/` a um manifesto de plugin nem espere que os arquivos dali apareçam na lista de slash skills.

diga-me que `.cursor/settings.json`, `.cursor/automations/benny/` e qualquer configuração sem segredos referenciada precisam ser commitados antes de habilitar qualquer uma das automações. não crie nem atualize uma automação até eu pedir explicitamente.

na criação pela primeira vez, use o `/automate` embutido uma vez para a triagem e uma vez para reprodução e fix. conclua a revisão do draft, a aprovação, a checagem de prontidão e o repasse ao editor de Automations da primeira automação antes de começar a segunda.

parafraseie esta intenção e a configuração finalizada em cada draft. o prompt de triagem deve ler e seguir `.cursor/automations/benny/skills/triage-issue-reports/SKILL.md`. o prompt de reprodução deve ler e seguir `.cursor/automations/benny/skills/reproduce-and-fix-issues/SKILL.md`. use esses caminhos relativos ao repositório somente depois que o `/automate` confirmar que eles estão commitados no repositório onde a automação vai rodar.

para automações existentes, não use o `/automate` para inspecioná-las ou atualizá-las. valide a configuração e depois use o checklist conciso de campos do arquivo de setup copiado, para eu editar cada automação diretamente no editor dela. não crie duplicatas.
