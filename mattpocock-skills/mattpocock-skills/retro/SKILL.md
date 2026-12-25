---
name: retro
description: "Conduzir uma retrospectiva de uma sessão de programação."
disable-model-invocation: true
---

O usuário pediu uma **retrospectiva**. Você está sugerindo melhorias no **ambiente** do agente de programação para melhorar execuções futuras.

## Etapas

1. Chame a Skill tool com `writing-for-agents` para obter o guia de estilo dos arquivos de direcionamento.

2. Leia as fontes primárias da sessão especificada pelo usuário. Isso pode significar buscar nos logs de sessão desta máquina. Se o usuário não especificar uma sessão, use a atual por padrão.

3. Procure candidatos a melhoria nestas categorias.

- **Navegação**: quão fácil foi para o agente encontrar os arquivos certos? Existem dependências ocultas entre arquivos? Um **ponteiro de navegação** facilitaria? _Use quando_ a sessão demorou muito para encontrar uma informação.
- **Checagens automatizadas**: existem checagens automatizadas que poderiam capturar erros cometidos pelo agente? Linting, tipagem, testes, linters de sistema de arquivos? Primeiro leia o comando de checagem do próprio repo (os scripts `lint`/`check` do `package.json`/ferramenta de build, o workflow de CI), para que uma checagem que já existe mas está desligada ou silenciosamente quebrada seja o achado, não uma reinvenção. Um repo sem **guardrail** (sem hook de pre-commit e sem job de CI rodando seu comando de lint/typecheck/test) é, ele próprio, um achado: um repo sem lint é uma oportunidade perdida permanente, não um padrão neutro. _Use quando_ o agente cometeu um erro que uma checagem automatizada poderia ter capturado, ou quando o repo não tem guardrail algum.
- **Padrões de código**: o **agente revisor** deve receber uma nova regra para aplicar? Uma regra existente deve ser removida ou esclarecida? Classifique a violação primeiro: uma violação **mecânica** (um padrão sintático fixo, uma API proibida, um formato de import, uma regra de localização de arquivo) merece uma checagem determinística, ponto final: uma regra customizada no linter do próprio repo, um novo hook de pre-commit ou um novo job de CI, o que for mais barato dado o resultado da linguagem e o guardrail existentes do repo. Por padrão, prefira construir a checagem a escrever a regra. Reserve `CODING_STANDARDS.md` para **decisões de julgamento** genuínas (consistência entre arquivos, "combina com o estilo ao redor", qualquer coisa que nenhum guardrail poderia substituir). _Use quando_ o agente revisor deixou de capturar um erro.
- **AGENTS.md global**: existem instruções de direcionamento que deveriam ser movidas para padrões de código (ou checagens automatizadas)? _Use quando_ o arquivo AGENTS.md for particularmente grande - no repo ou no escopo global do usuário.
- **Economia de ferramentas**: o agente fez chamadas de ferramentas caras que poderiam ser simplificadas? Existe alguma ferramenta customizada (CLIs, MCPs) particularmente ineficiente em tokens? _Use quando_ o agente fez uma chamada de ferramenta cara.
- **No-ops**: procure instruções em arquivos de direcionamento que não alteram o comportamento do agente. _Use quando_ os arquivos de direcionamento são grandes e difíceis de manusear.
- **Acesso à informação**: procure oportunidades para ampliar o acesso do agente à informação. Duplicar os logs do servidor de desenvolvimento (tee) para um arquivo que o agente possa ler, acesso somente leitura a serviços de terceiros. _Use quando_ uma informação crucial não estava disponível para o agente.

4. Apresente esses candidatos ao usuário, em ordem de gravidade.

## Referência

### Implementação vs Revisão

Lembre-se de que todo trabalho passa por duas etapas: implementação e revisão. O agente de implementação tem a maior **pressão de contexto**. Ele é responsável por explorar, escrever código e depurar falhas.

O agente de revisão tem a menor pressão de contexto - ele recebe um diff, então não precisa explorar. Muitas vezes também não precisa escrever código nem depurar.

Isso significa que o agente de revisão deve ser responsável por impor os padrões de código, e não o agente de implementação.

### Arquivos

Você tem acesso a vários arquivos no repo:

- `CLAUDE.md`/`AGENTS.md`: esses arquivos são enviados à janela de contexto de qualquer agente que trabalha neste repo. Devem ser usados com muita moderação, geralmente apenas como **ponteiros de navegação** para outros arquivos.
- `CODING_STANDARDS.md`: este arquivo é lido durante a revisão, não a implementação. Adicione **ponteiros de navegação** para pastas de documentação se o arquivo de padrões passar de 1.000 linhas.
- Docs: use documentação como arquivos de referência, apontados por outros arquivos. Procure documentos existentes antes de criar novos.
- Skills: use skills como documentação (já que a description entra na janela de contexto do agente) ou para comandos invocados pelo usuário. Siga as recomendações da skill `writing-for-agents`.
