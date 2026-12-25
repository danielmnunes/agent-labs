---
name: create-verification-skill
description: "Gere uma skill de verificação local ao projeto que dirige o app do jeito que uma pessoa faz, em qualquer linguagem, framework ou plataforma. Use para /create-verification-skill, \"make a control skill for this repo\", \"faça uma skill de controle para este repositório\", ou quando um projeto não tem um jeito scriptado de provar comportamento de UI, CLI ou serviço."
disable-model-invocation: true
---

# Crie uma skill de verificação

Todo projeto sério precisa de um jeito scriptado de dirigir o app real e provar comportamento: lançá-lo, exercitar uma funcionalidade como uma pessoa faria, e capturar evidência. Esta skill gera isso como uma skill local ao projeto (`.cursor/skills/verify-<app>/`) sob medida para o repositório. Você escreve a saída do gerador para o próximo agente, não para uma pessoa: ela será lida a frio, no meio da tarefa, por um agente que nunca viu o app.

## 1. Entreviste o repositório, não a pessoa

Responda isto a partir da base de código e pergunte à pessoa só o que você não consegue observar:

- **Superfície:** o que uma pessoa de fato toca? Uma UI web, uma CLI/TUI, um app de desktop, uma API, um app móvel, uma biblioteca? Um repositório pode ter várias. Escolha a primária e anote o resto.
- **Rodar:** como o app começa localmente? Prefira o comando de dev documentado do próprio repositório (scripts de pacote, Makefile, quickstart do README). Anote portas, variáveis de ambiente, dados de seed, auth.
- **Dirigir:** como um agente pode interagir de forma programática? Harnesses existentes primeiro: specs de Playwright/Cypress, scripts expect, helpers de PTY, endpoints que aceitam curl, uma porta de debug. Só então escolha uma receita genérica: browser/CDP para web e Electron, um harness de tmux/PTY para CLI/TUI, HTTP simples para serviços.
- **Observar:** que evidência dá para capturar? Screenshots, transcripts de terminal, corpos de resposta, logs, códigos de saída, estado de banco.
- **Isolar:** duas instâncias conseguem rodar lado a lado (portas, diretórios de dados, perfis)? Se não, diga isso na skill gerada: recusar dirigir em dobro uma instância compartilhada ganha de corromper a sessão da pessoa.

Se o checkout não constrói nem inicia como está, conserte isso primeiro (ou reporte com precisão) antes de gerar. Uma skill escrita contra uma base quebrada ensina passos errados. Quando um asset irrelevante que falta bloqueia a partida (um diretório estático que a API nunca serve, uma config de amostra), a skill gerada pode criá-lo, marcado com clareza como andaime de verificação, e removê-lo na limpeza.

## 2. Gere a skill

Escreva `.cursor/skills/verify-<app>/SKILL.md` com frontmatter YAML (`name: verify-<app>` e uma `description` que nomeia o app, a superfície e quando alcançá-la. Sem frontmatter a skill nunca se registra) e estas seções, cada uma ancorada no que a entrevista de fato encontrou (sem placeholders):

- **Launch:** o comando exato que inicia o app para verificação, e como saber que está pronto (uma linha de log, um prompt). O lançamento precisa chegar a um estado usável a partir de um diretório de dados vazio, inclusive migrações e dados de seed. Pronto significa usável, não só que um processo responde. Uma checagem de saúde de banco pode passar enquanto os scripts de init ainda rodam. Inclua o teardown. Para uma CLI ou TUI de vida curta não há servidor para manter vivo: lançar significa construir o binário (ou instalar deps) uma vez, depois iniciar cada direção na própria sessão isolada de PTY ou tmux.
- **Doctor:** uma checagem somente leitura que responde "esta instância vale a pena dirigir?": processo no ar, versão ou build certo, porta nossa, auth válida. Um agente roda isto primeiro sempre que algo parece fora.
- **Drive:** a receita do harness com seletores e comandos reais deste repositório, não exemplos. Prefira alças estáveis (rótulos ARIA, atributos de dados, strings de prompt, caminhos de rota) a coordenadas e ordem de tab.
- **Evidence:** o que capturar para uma prova e onde vai. Declare os padrões de prova: exercite o caminho real da pessoa, não setters internos nem endpoints só de teste. Capture a ação e o estado resultante, não só a tela final. Verifique efeitos colaterais (arquivos escritos, linhas inseridas, mensagens enviadas) junto do que é visível. Mocks só onde uma fronteira de produção já isola o sistema externo. Quando o caminho seguro é um dry-run ou modo de teste, verifique o que ele de fato pula observando (arquivos, rede, refs de git) em vez de confiar no nome: alguns dry-runs ainda tocam a rede ou abrem um browser.
- **Cleanup:** como derrubar instâncias que a rodada criou. Nunca mate pelo nome do processo. Mate o que você iniciou. A limpeza remove instâncias e estado scratch, nunca a evidência: artefatos de prova sobrevivem ao teardown, num lugar que a skill nomeia.
- **Helpers:** qualquer script que a skill entrega é executável e a invocação aparece no corpo da skill. Um helper que quem lê precisa engenheirar ao contrário não é um helper.

## 3. Semeie o mapa de funcionalidades

Crie `.cursor/skills/verify-<app>/features/README.md` mais um arquivo por funcionalidade voltada à pessoa que você consegue identificar (mire nas 3 a 5 principais para começar, a partir de rotas, comandos, menus ou docs). Siga a forma em [`references/feature-map-example/`](references/feature-map-example/), com um índice README e um arquivo por funcionalidade. Cada arquivo responde, do ponto de vista de quem usa: o que a funcionalidade é, como chegar nela, como dirigi-la com o harness, e qual estado final observável prova que funciona. Os quatro H2 são `Sub-features`, `How to get to it (user POV)`, `Driving it with <harness>` e `Gotchas`. Se os dados de seed não têm um pré-requisito de que uma jornada precisa, a jornada reporta uma falha e o motivo vai nos `Gotchas` dessa funcionalidade. Nunca afrouxe a jornada para ela passar. O mapa é a fonte de verificação mantida do repositório. Uma prova que dirige um ponto de entrada conveniente está incompleta quando o mapa lista outros.

## 4. Prove a skill gerada antes de entregar

Rode as próprias instruções dela de ponta a ponta uma vez: lançar, doctor, dirigir UMA funcionalidade mapeada (uma basta. O mapa existe para rodadas posteriores cobrirem o resto), capturar evidência, limpar. Depois da limpeza, confirme que a evidência ainda existe no lugar nomeado. Uma limpeza que come a prova falha este passo. Conserte o que falha, e rode a limpeza gerada depois de toda iteração que falhou também, para tentativas quebradas não deixarem processos e portas pendurados. Uma skill gerada que nunca foi executada é um rascunho, não um entregável. Se você provou num substituto do alvo real (um container no lugar de uma VM nova, uma stack local no lugar de uma remota), liste todo passo de setup que o substituto fez e o alvo não fará. Esses passos continuam sem verificação até uma rodada no alvo real cobri-los.

## 5. Ofereça o loop de manutenção

Aponte a pessoa para `/maintain-verification-skill` para manter o mapa honesto conforme o app muda. Sugira uma cadência só se pedirem.
