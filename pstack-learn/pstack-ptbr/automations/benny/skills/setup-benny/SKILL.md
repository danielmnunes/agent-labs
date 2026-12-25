---
name: setup-benny
description: Configure o Benny e prepare as automações de triagem e de reprodução. Use ao instalar o Benny ou ao mudar as configurações de Slack, tracker, repositório, roteamento, controle, modelo ou orçamento.
disable-model-invocation: true
---

# Configurar o Benny

O Benny vem como um pacote de automação inativo dentro do pstack. O manifesto do plugin expõe apenas a raiz normal de skills do pstack; este arquivo e os dois arquivos operacionais não são slash skills.

A pessoa entra no setup apontando o Cursor para o `FOR_AGENTS.md` do pacote. O fluxo de bootstrap copia o pacote inteiro para o repositório de destino e depois lê este arquivo diretamente em `.cursor/automations/benny/skills/setup-benny/SKILL.md`.

O Benny precisa de configuração externa e de duas Cursor automations ativas.

Não crie nem atualize uma automação até o usuário pedir explicitamente. Nunca coloque um valor secreto em arquivos de plugin, prompts ou configuração commitada.

## 1. Copie o pacote e habilite as skills compartilhadas do pstack

Faça isto antes de pedir a configuração do Benny e antes de invocar a skill embutida `/automate`.

Pergunte qual repositório vai rodar as automações. O pacote de origem é o diretório que contém o `FOR_AGENTS.md`. O destino é `<target-repository>/.cursor/automations/benny/`.

Mescle o pacote de origem inteiro no destino:

1. Crie o destino se ele não existir.
2. Copie cada arquivo de origem para o mesmo caminho relativo.
3. Preserve os arquivos que só existem no destino. Nunca apague arquivos não relacionados durante a instalação ou a atualização.
4. Mantenha configuração do usuário, mapas de funcionalidades e mapas de roteamento fora do destino. Nunca os sobrescreva.
5. Quando um arquivo gerenciado pela origem for diferente, inspecione o diff e mescle sem descartar edições locais. Se a posse for ambígua, pare e pergunte antes de substituí-lo.
6. Verifique que o destino contém o `FOR_AGENTS.md`, este arquivo de setup, os dois arquivos operacionais, as referências deles e os templates.

Se este arquivo já estiver sendo lido no destino, considere a cópia concluída e rode a mesma verificação antes de continuar.

Adicione o pstack ao `.cursor/settings.json` do repositório de destino. Se o arquivo ou o diretório `.cursor` não existir, crie-o.

Mescle esta entrada no JSON ou JSONC existente:

```json
{
	"plugins": {
		"pstack": { "enabled": true }
	}
}
```

Preserve toda configuração de primeiro nível não relacionada e todas as outras entradas de plugin. Se `plugins.pstack` já existir, mude apenas o valor de `enabled`. Preserve comentários e a sintaxe JSONC válida quando o arquivo usar JSONC. Valide o arquivo depois de editá-lo.

Recarregue o projeto de destino ou inicie um agente novo com raiz nele. Verifique que estas skills compartilhadas do pstack resolvem a partir do escopo do projeto:

- `why`
- `tdd`
- `unslop`
- `principle-separate-before-serializing-shared-state`
- `principle-minimize-reader-load`
- `principle-guard-the-context-window`
- `principle-sequence-verifiable-units`
- `principle-fix-root-causes`
- `principle-prove-it-works`

Não conte uma skill carregada da sessão atual nem de um plugin no escopo do usuário. A checagem precisa mostrar que um agente novo no repositório de destino recebe o pstack pelas configurações do projeto.

Se a instalação de plugin no escopo do projeto não estiver disponível ou alguma dependência compartilhada não resolver, pare e explique a falha.

Os arquivos do Benny são lidos diretamente de `.cursor/automations/benny/`. Não adicione esse diretório a um manifesto de plugin nem espere que os arquivos `SKILL.md` dele apareçam na lista de slash skills.

Diga ao usuário que `.cursor/settings.json`, `.cursor/automations/benny/` e qualquer configuração sem segredos referenciada precisam ser commitados antes de habilitar qualquer uma das automações. Não faça commit deles a menos que o usuário peça.

Depois que esta checagem passar, os prompts das automações ativas podem ler os arquivos operacionais commitados pelos caminhos estáveis relativos ao repositório. Eles não devem embutir um caminho de cache de plugin nem copiar o conteúdo dos arquivos.

## 2. Adapte a configuração

Abra estes exemplos copiados:

- `../../templates/configuration.example.yaml`
- `../reproduce-and-fix-issues/references/feature-map.example.md`

Crie cópias do usuário fora de `.cursor/automations/benny/`. São arquivos de configuração, não arquivos do pacote. Exemplos de local:

- Configuração do projeto, como `.cursor/benny/configuration.yaml`
- Mapa de funcionalidades do projeto, como `.cursor/benny/feature-map.md`
- Mapa de roteamento do projeto, como `.cursor/benny/routing.md`
- Configuração do usuário, como `~/.config/benny/configuration.yaml`
- Mapa de funcionalidades do usuário, como `~/.config/benny/feature-map.md`

Preencha uma seção do mapa para cada funcionalidade voltada ao usuário que a automação possa reproduzir. Mantenha o ponto de vista do usuário. Não congele detalhes de implementação nem caminhos de código atuais no mapa.

Não edite os exemplos copiados. Atualizações do pacote podem alterar arquivos gerenciados pela origem depois da revisão de conflitos, mas nunca podem tocar nas cópias do usuário.

Prefira arquivos commitados e sem segredos no repositório de destino quando um checkout novo da automação precisar lê-los. Caso contrário, parafraseie os valores necessários no prompt ativo. Só referencie um arquivo do repositório depois que a skill embutida `/automate` confirmar que ele está commitado no repositório onde a automação roda.

Use caminhos estáveis relativos ao repositório para o pacote e os arquivos de configuração commitados. Nunca referencie o diretório de origem do plugin nem um caminho de cache de plugin a partir de uma automação ativa.

## 3. Preencha as escolhas obrigatórias

Pergunte ou confirme:

- ID do canal de origem do Slack
- ID do canal de operações ou de status (opcional)
- URL do repositório e branch padrão
- Identidade de triagem ou ID de usuário do Slack
- Tipo de issue tracker, time, projeto, labels e status de entrada
- Skill adaptadora do tracker ou ações MCP
- Caminho do mapa de roteamento (opcional)
- Nome da skill de controle (obrigatório)
- Caminho do mapa de funcionalidades voltadas ao usuário (obrigatório)
- Textos de status com emoji
- Formato de URL de pull request
- Orçamentos de polling e de esforço
- Slug de modelo para triagem, reprodução, código e revisão de mídia

Use apenas slugs de modelo que apareçam como disponíveis no seletor de modelos do Cursor do usuário ou na lista de modelos suportados. Não adivinhe um slug nem carregue um padrão privado.

O canal de origem, a identidade de triagem, o repositório, o adaptador do tracker, a skill de controle e o mapa de funcionalidades precisam ser explícitos. Falhe o setup se algum valor obrigatório continuar ambíguo.

Use a skill `unslop` do pstack nos nomes, descrições e shims de prompt finais das automações antes de salvá-los.

## 4. Verifique as capacidades de integração

A automação de triagem precisa de:

- Acesso de leitura ao canal de origem do Slack configurado e às threads dele
- Acesso de resposta em thread nesse canal
- Acesso aos metadados de anexos e ao download de arquivos quando os relatos incluírem mídia
- Acesso de busca, leitura, criação e atualização pelo adaptador de issue tracker configurado

A automação de reprodução precisa de:

- Acesso de leitura à thread de origem
- Acesso de resposta em thread no canal de origem
- Acesso opcional de postagem e edição no canal de operações configurado
- Acesso de leitura ao repositório e ao histórico
- Uma ação de pull request capaz de abrir um pull request em draft
- A skill de adaptador de controle configurada

Prefira as ações de Slack configuradas no Cursor para leituras e postagens. O `BENNY_SLACK_BOT_TOKEN`, opcional, pode cobrir uma lacuna estreita, como editar uma mensagem de status de operações ou baixar um anexo. Guarde o valor em um gerenciador de segredos ou no ambiente, não em YAML.

Não use endpoints de integração não documentados.

## 5. Prepare o mapa de roteamento

Se o usuário quiser redirecionamentos ou pings de dono:

1. Copie `../triage-issue-reports/references/routing.example.md` para fora de `.cursor/automations/benny/`.
2. Substitua cada marcador por valores públicos ou locais da organização.
3. Mantenha os pings de dono desligados por padrão.
4. Permita um ping apenas para um dono de funcionalidade configurado ou um autor provável e confirmado da regressão.

Se nenhum mapa de roteamento estiver configurado, a triagem pode classificar um relato, mas não deve adivinhar destino nem dono.

## 6. Verifique o adaptador de controle

Leia `../reproduce-and-fix-issues/references/control-adapter.md` e o mapa de funcionalidades preenchido pelo usuário.

Confirme que a skill nomeada consegue:

- Subir o app de destino
- Navegar por toda funcionalidade mapeada pela UI real
- Exercitar os estados mapeados por ações declaradas do adaptador
- Inspecionar o estado sem forçar o resultado
- Capturar screenshots
- Iniciar e parar uma gravação
- Limpar os processos e dados temporários dele

Se faltar alguma capacidade, deixe a automação de reprodução desabilitada. Ela deve falhar fechada em vez de alegar uma reprodução que não fez.

## 7. Prepare as automações ativas

Pergunte se esta é a criação pela primeira vez ou a configuração de automações existentes.

Leia `../../FOR_AGENTS.md` do pacote copiado como fonte principal da intenção do usuário nos dois casos. Use-o para entender os dois gatilhos, as ferramentas, as instruções, os resultados e as regras compartilhadas.

### Criação pela primeira vez

Crie uma automação por vez.

Para cada automação:

1. Leia o template de prompt copiado correspondente como material de origem interno e secundário.
2. Transforme o `FOR_AGENTS.md`, a configuração finalizada do Benny e a intenção do template em um pedido completo em linguagem natural.
3. Diga ao prompt ativo para ler e seguir o arquivo operacional commitado exato em `.cursor/automations/benny/`.
4. Use o caminho estável relativo ao repositório, não um caminho de origem ou de cache de plugin. Não copie o conteúdo do arquivo operacional para o prompt ativo.
5. Leia e siga a skill embutida `automate`.
6. Deixe o `automate` descobrir os canais do Slack, o repositório e as integrações conectadas.
7. Deixe o `automate` confirmar que o pacote copiado e os arquivos de configuração referenciados estão commitados no mesmo repositório onde a automação vai rodar.
8. Deixe o `automate` mostrar a tabela de draft, obter aprovação, perguntar sobre a prontidão e abrir o editor de Automations.
9. Conclua o repasse ao editor desta automação antes de começar a próxima.

Entregue ao `automate` esta intenção completa de triagem, preenchida com a configuração:

- Nome `benny-triage`.
- Ler e seguir `.cursor/automations/benny/skills/triage-issue-reports/SKILL.md` em toda execução.
- Disparar em cada novo relato de primeiro nível no canal de origem do Slack configurado.
- Ler a thread que disparou e responder somente dentro dela.
- Usar a integração de issue tracker configurada.
- Classificar, inspecionar evidências, rastrear a causa, deduplicar e criar apenas bugs novos e claros.
- Encerrar com um único veredito, só em thread, com o marcador configurado `[benny:bug]`, `[benny:performance]` ou `[benny:other]` e a URL opcional do tracker.
- Nunca publicar uma mensagem raiz no canal de origem.

Depois de concluir o repasse ao editor da triagem, entregue ao `automate` esta intenção completa de reprodução e fix:

- Nome `benny-reproduce`.
- Ler e seguir `.cursor/automations/benny/skills/reproduce-and-fix-issues/SKILL.md` em toda execução.
- Disparar nos mesmos novos relatos de primeiro nível no canal de origem do Slack configurado.
- Usar o repositório e o branch padrão configurados.
- Ler a thread de origem e responder somente dentro dela.
- Incluir a criação de pull request e os requisitos configurados de tracker, adaptador de controle e mapa de funcionalidades. Parafraseie os caminhos e estados de usuário mapeados, a menos que o `automate` confirme um arquivo commitado elegível no mesmo repositório.
- Esperar um marcador de triagem confiável antes de agir.
- Reproduzir o sintoma exato duas vezes pela UI real mapeada e capturar evidências.
- Verificar um fix existente sem escrever por cima dele.
- Tentar um fix limitado opcional somente após reprodução confirmada, e então abrir um pull request em draft quando a prova e as checagens passarem.
- Nunca publicar uma mensagem raiz no canal de origem.

Não duplique o trabalho do `automate` com Slack, repositório, integrações, completude, autenticação, revisão do draft, aprovação, prontidão ou repasse ao editor.

### Automações existentes

A skill embutida `automate` serve apenas para criação. Não a use para procurar, inspecionar ou atualizar automações existentes.

Conclua a validação da configuração, do roteamento, do adaptador de controle e do mapa de funcionalidades. Depois entregue ao usuário este checklist conciso do editor.

Na automação de triagem existente, atualize:

- Nome e descrição
- Instrução direta para ler `.cursor/automations/benny/skills/triage-issue-reports/SKILL.md`
- Gatilho de novo relato de primeiro nível no Slack e canal de origem
- Capacidades de leitura e resposta em threads do Slack
- Integração com o issue tracker
- Instruções de triagem parafraseadas, regra de somente thread e marcadores de veredito do Benny

Na automação de reprodução existente, atualize:

- Nome e descrição
- Instrução direta para ler `.cursor/automations/benny/skills/reproduce-and-fix-issues/SKILL.md`
- Gatilho do Slack e canal de origem correspondentes
- Repositório e branch padrão
- Capacidades de leitura e resposta em threads do Slack
- Ação de pull request
- Requisitos de tracker, adaptador de controle e mapa de funcionalidades
- Instruções parafraseadas de espera do marcador, evidência, verificação e fix limitado

Peça ao usuário para atualizar cada automação existente diretamente no editor de Automations dela. Não crie substitutas nem duplicatas.

### Limite da criação

Nunca chame diretamente um serviço de backend ou uma ferramenta de backend de automação. Nunca use uma URL de navegador que carregue campos do draft. Nunca monte nem abra um deep link de protocolo do Cursor. Para automações novas, o único caminho de conclusão é o repasse revisado ao editor de Automations feito pela skill embutida `automate`.

Não habilite nenhuma das automações até o teste de segurança de thread passar, depois de salvar no editor.

## 8. Teste a segurança de thread

Use um canal de teste ou um relato de teste inofensivo.

Antes de testar, confirme que o `.cursor/settings.json`, o `.cursor/automations/benny/` e todo arquivo de configuração sem segredos referenciado no repositório de destino estão commitados no branch usado pelo checkout da automação. Confirme que os dois prompts ativos apontam para os arquivos operacionais commitados exatos. Se alguma checagem falhar, pare. Diga ao usuário que a automação ainda não pode ser habilitada.

Verifique:

1. A triagem guarda o `thread_ts` raiz e publica exatamente um veredito como resposta.
2. O veredito contém um marcador configurado.
3. A reprodução aceita o marcador somente da identidade de triagem configurada.
4. A reprodução mantém as mesmas coordenadas de origem imutáveis.
5. Nenhuma mensagem raiz aparece no canal de origem.
6. Um worker delegado não consegue usar nenhuma ação de escrita no Slack.
7. Coordenadas ausentes, mensagem pai apagada ou preflight com falha não geram postagem nem issue no tracker.

Habilite o tráfego normal somente depois que as sete checagens passarem.
