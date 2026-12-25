# Tutorial pstack no java-app

O app fica em `java-app/`. É Spring Boot 4.1.2, Java 25 e Gradle. A classe `JavaAppApplication` responde `GET /` com o texto `Hello from java-app` na porta 8080. Para subir: `java-app\gradlew.bat bootRun`.

Abra um chat novo nesta pasta, com o workspace confiável. No menu `/`, escolha o comando em inglês e cole o prompt em português.

São **82 passos**: 34 skills, 22 playbooks, 24 princípios e 2 agentes. O skill `/poteto-mode` é exercido nos 22 playbooks, então não tem um passo separado.

`/setup-pstack` existe no plugin e fica de fora desta sequência. Esse comando grava uma regra em `~/.cursor/rules/pstack-models.mdc`, fora deste projeto. Os papéis seguem o padrão do próprio `/poteto-mode`.

Contrato de todos os passos: `GET /` continua devolvendo exatamente `Hello from java-app`. Quando o passo diz que o java-app permanece, nenhum arquivo dentro de `java-app/` muda.

## Skills (1–34)

### 1. poteto-help

- Comando: `/poteto-help`
- Prompt: `Qual skill eu uso para entender como o GET / de JavaAppApplication funciona, antes de mudar qualquer coisa?`
- No java-app: o app permanece. A resposta indica um comando e um prompt pronto, e o trabalho ainda não começa.

### 2. in-your-own-words

- Comando: `/in-your-own-words`
- Prompt: `Quero conhecer o java-app. O objetivo é saber o que GET / devolve e onde isso está no código, antes de pedir qualquer edição.`
- No java-app: o app permanece. A resposta repete o objetivo e o problema com as palavras do agente.

### 3. sharpen

- Comando: `/sharpen`
- Prompt: `Reescreva este pedido, mais fundo e do mesmo tamanho: explicar o GET / de JavaAppApplication e provar o texto da resposta. Devolva só o prompt novo.`
- No java-app: o app permanece. Você recebe um prompt para enviar depois. Este passo não edita código.

### 4. reframe

- Comando: `/reframe`
- Prompt: `Estou olhando um serviço pequeno que responde uma frase em GET /. Me ajude a nomear o que isso é, com termos de quem desenha API, e reescreva a descrição.`
- No java-app: o app permanece. A resposta traz termos e uma descrição reescrita. Nenhum arquivo muda.

### 5. how

- Comando: `/how`
- Prompt: `Como o GET / chega em JavaAppApplication e devolve Hello from java-app? Quero o fluxo desde a porta 8080 até o método home.`
- No java-app: o app permanece. A resposta descreve o fluxo real dessa classe.

### 6. why

- Comando: `/why`
- Prompt: `Por que o GET / e o main estão na mesma classe JavaAppApplication? Responda pelo que o repositório mostra e marque o que for inferência.`
- No java-app: o app permanece. A resposta separa o que está no código do que é conclusão do agente.

### 7. teach

- Comando: `/teach`
- Prompt: `Me ensine este app como se eu estivesse vendo Spring Boot pela primeira vez. Comece em JavaAppApplication e termine no que o navegador recebe em GET /.`
- No java-app: o app permanece. A explicação junta o funcionamento e o motivo, em linguagem simples.

### 8. recall

- Comando: `/recall`
- Prompt: `O que eu já vi neste projeto sobre o java-app? Monte um resumo curto do estado atual, incluindo o contrato do GET /.`
- No java-app: o app permanece. A resposta reconstitui o contexto recente. O código fica igual.

### 9. typescript-best-practices

- Comando: `/typescript-best-practices`
- Prompt: `Olhe JavaAppApplication. Este arquivo é Java, não TypeScript. Diga o que desta skill se aplica a um .java e o que fica de fora. Não converta o app.`
- No java-app: o app permanece. A resposta constata que a skill é para `.ts` e `.tsx` e não reescreve a classe.

### 10. architect

- Comando: `/architect`
- Prompt: `Antes de separar o HTTP do main, desenhe os tipos e os limites de módulo para um HomeController no pacote com.example.javaapp. GET / continua devolvendo Hello from java-app. Não edite arquivos ainda.`
- No java-app: o app permanece. Você recebe um esboço de `HomeController` e de `JavaAppApplication` só com o `main`.

### 11. arena

- Comando: `/arena`
- Prompt: `Coloque na arena duas formas de organizar o GET /: tudo em JavaAppApplication, ou um HomeController ao lado. Fique com o melhor de cada proposta. Não edite arquivos.`
- No java-app: o app permanece. A resposta compara as propostas e escolhe uma, sem gravar código.

### 12. swarm

- Comando: `/swarm`
- Prompt: `Um trabalhador lê build.gradle, outro lê JavaAppApplication, outro lê application.properties. Quero um relatório só: versão do Java, porta e texto do GET /. Não edite arquivos.`
- No java-app: o app permanece. O relatório aponta toolchain 25, porta 8080 e o corpo `Hello from java-app`.

### 13. interrogate

- Comando: `/interrogate`
- Prompt: `Tente quebrar o contrato do GET / de JavaAppApplication. Só vale achado que você provar rodando o app ou um teste. Não mude o texto Hello from java-app.`
- No java-app: o app permanece, salvo uma prova temporária que o passo desfaz. O corpo de `GET /` continua `Hello from java-app`.

### 14. figure-it-out

- Comando: `/figure-it-out`
- Prompt: `Nenhum playbook pronto descreve só isto: conferir o GET / e escrever o que falta para um segundo endpoint no futuro. Desenhe o playbook e pare antes de editar.`
- No java-app: o app permanece. A entrega é a sequência de fases, ainda sem código novo.

### 15. blast-radius

- Comando: `/blast-radius`
- Prompt: `Se eu mudar o texto de retorno de home() em JavaAppApplication, o que mais quebra? Prove o fato que torna a mudança segura ou perigosa, rodando o app.`
- No java-app: o app permanece com o corpo `Hello from java-app`. A resposta diz quem depende desse texto.

### 16. tdd

- Comando: `/tdd`
- Prompt: `Escreva primeiro um teste que falha se GET / deixar de devolver exatamente Hello from java-app. Depois faça o teste passar sem alterar esse texto. O teste fica em java-app/src/test/java.`
- No java-app: surge um teste de `GET /`. A classe de produção continua devolvendo `Hello from java-app`.

### 17. benchmark-checklist

- Comando: `/benchmark-checklist`
- Prompt: `Eu medi o tempo de um GET / em http://127.0.0.1:8080/ com uma chamada só. Passe a lista desta skill nesse número antes de eu tratar isso como performance do java-app.`
- No java-app: o app permanece. A resposta diz o que essa única chamada não prova.

### 18. show-me-your-work

- Comando: `/show-me-your-work`
- Prompt: `Registre neste chat a decisão de manter o corpo de GET / como Hello from java-app. Uma linha: o que, o porquê, a evidência e o resultado. Não edite o Java.`
- No java-app: o app permanece. A trilha da decisão fica na resposta, ou num TSV só se você pedir para gravar.

### 19. statechart

- Comando: `/statechart`
- Prompt: `O java-app não tem modelo TLA+ nem prova Lean. Diga isso com clareza e descreva o único estado observável do GET /. Não invente um modelo e não edite arquivos.`
- No java-app: o app permanece. A resposta não finge um diagrama de um modelo que o repositório não tem.

### 20. create-verification-skill

- Comando: `/create-verification-skill`
- Prompt: `Descreva um skill de verificação que sobe o java-app com gradlew.bat bootRun e confere o corpo de GET /. Entregue o texto na resposta. Não grave arquivo, não peça chave e não altere JavaAppApplication.`
- No java-app: o app permanece. Você recebe o texto do skill para usar quando quiser gravá-lo.

### 21. maintain-verification-skill

- Comando: `/maintain-verification-skill`
- Prompt: `Ainda não há skill verify-* gravado neste projeto. Diga o que faltaria conferir no GET / de JavaAppApplication e pare sem criar arquivo.`
- No java-app: o app permanece. A resposta aponta a ausência do skill e o contrato a proteger.

### 22. create-formal-verification-skill

- Comando: `/create-formal-verification-skill`
- Prompt: `Este app tem um único retorno fixo em GET /. Diga se há uma propriedade que valha prova formal aqui, ou se um teste do corpo basta. Não edite arquivos e não adicione ferramenta de prova.`
- No java-app: o app permanece. A resposta recomenda o alcance certo para este código.

### 23. maintain-formal-verification-skill

- Comando: `/maintain-formal-verification-skill`
- Prompt: `Não existe prova formal gravada para o java-app. Confirme isso e diga o que seria deriva se alguém tivesse um modelo do GET /. Não crie modelo e não edite o Java.`
- No java-app: o app permanece. A resposta registra que não há prova para realinhar.

### 24. correct

- Comando: `/correct`
- Prompt: `Procure neste java-app um erro que um agente repetiria, como mudar o corpo de GET / sem teste. Se achar um, proponha o mecanismo que impede a repetição. Não edite ainda.`
- No java-app: o app permanece. A resposta propõe teste, tipo ou checagem. O código só muda num passo seu, depois.

### 25. no-comments

- Comando: `/no-comments`
- Prompt: `Revise os comentários de java-app/src/main/java/com/example/javaapp/JavaAppApplication.java. Apague só comentário que não carrega contrato. Mantenha o método home e o texto Hello from java-app.`
- No java-app: o arquivo de produção, que não tem comentário, permanece com o mesmo `GET /`.

### 26. no-prose

- Comando: `/no-prose`
- Prompt: `Olhe só os arquivos do java-app. Se alguma frase em application.properties ou no README puder virar código ou teste, diga qual. Não apague o contrato do GET / e não edite arquivos neste passo.`
- No java-app: o app permanece. A resposta lista prosa que já está garantida pelo código.

### 27. unslop

- Comando: `/unslop`
- Prompt: `Reescreva, sem jeito de texto automático, esta frase: O endpoint principal do java-app retorna a saudação Hello from java-app para quem chama a raiz. Não edite arquivos.`
- No java-app: o app permanece. Muda só a frase na resposta.

### 28. technical-writing

- Comando: `/technical-writing`
- Prompt: `Escreva um README curto do java-app: como subir com gradlew.bat bootRun, a porta 8080 e o corpo de GET /. Siga o padrão desta skill. Entregue o texto na resposta e não grave arquivo.`
- No java-app: o app permanece. Você recebe o README pronto para colar se quiser.

### 29. bro

- Comando: `/bro`
- Prompt: `Reescreva a última resposta em linguagem de uma pessoa para outra, sem jargão, ainda dizendo o que GET / devolve.`
- No java-app: o app permanece. Muda o texto da resposta anterior.

### 30. ketchup

- Comando: `/ketchup`
- Prompt: `O que mudou neste chat desde a minha última mensagem? Liste o que ainda espera uma decisão minha sobre o java-app.`
- No java-app: o app permanece. A resposta resume o chat e as decisões em aberto.

### 31. ketchup-video

- Comando: `/ketchup-video`
- Prompt: `Faça o resumo do que este chat já estabeleceu sobre o GET / do java-app no formato desta skill, com as decisões que ainda são minhas em texto.`
- No java-app: o app permanece. A entrega é o resumo em vídeo ou em slides, não uma mudança de código.

### 32. reflect

- Comando: `/reflect`
- Prompt: `Olhe este chat e diga uma lição reutilizável sobre o java-app. Aponte qual skill existente ela alteraria. Não edite skill e não edite o Java.`
- No java-app: o app permanece. A resposta propõe um ajuste de skill, sem gravar.

### 33. automate-me

- Comando: `/automate-me`
- Prompt: `Rascunhe um skill de modo com o jeito desta sequência: preservar o corpo de GET / e provar com o app no ar. Entregue o rascunho na resposta. Não grave em ~/.cursor e não edite o Java.`
- No java-app: o app permanece. O rascunho fica na resposta.

### 34. make-bot-ui

- Comando: `/make-bot-ui`
- Prompt: `Explique como uma página poderia chamar o GET / deste java-app. Não crie página, não crie webhook, não peça chave e não edite o Java.`
- No java-app: o app permanece. A resposta descreve a página sem adicionar arquivo.

## Playbooks via /poteto-mode (35–56)

Em cada passo o comando é `/poteto-mode`. O prompt cita o playbook em inglês para o modo escolher essa receita. Enter vale para uma mensagem. Alt+Enter no Windows deixa o modo ligado até você sair.

### 35. investigation

- Comando: `/poteto-mode`
- Playbook: `investigation`
- Prompt: `Use o playbook investigation. Só leitura: como JavaAppApplication sobe e o que GET / devolve. Não edite arquivos.`
- No java-app: o app permanece. A lista de tarefas segue o playbook e a resposta descreve o app real.

### 36. bug-fix

- Comando: `/poteto-mode`
- Playbook: `bug-fix`
- Prompt: `Use o playbook bug-fix. O comportamento esperado é GET / devolver exatamente Hello from java-app. Reproduza. Se já for assim, prove e não mude código.`
- No java-app: o corpo de `GET /` permanece `Hello from java-app`. Se o teste do passo 16 existir, ele continua passando.

### 37. perf-issue

- Comando: `/poteto-mode`
- Playbook: `perf-issue`
- Prompt: `Use o playbook perf-issue. Meça uma ida a GET / em http://127.0.0.1:8080/ com o app no ar. Diga o que a medida cobre. Não mude o corpo da resposta.`
- No java-app: o app permanece. A resposta traz a medida e o limite dela.

### 38. hillclimb

- Comando: `/poteto-mode`
- Playbook: `hillclimb`
- Prompt: `Use o playbook hillclimb. A métrica é o tempo de um GET / local. Só aceite mudança com antes e depois medidos. Sem ganho medido, não edite. O corpo Hello from java-app fica igual.`
- No java-app: o corpo de `GET /` permanece. Código só muda se houver um ganho medido.

### 39. runtime-forensics

- Comando: `/poteto-mode`
- Playbook: `runtime-forensics`
- Prompt: `Use o playbook runtime-forensics. Com o java-app no ar, descreva o que observar num GET / ocioso. Não há vazamento conhecido. Não edite arquivos.`
- No java-app: o app permanece. A resposta diz o que instrumentar e o que o processo está fazendo.

### 40. trace-forensics

- Comando: `/poteto-mode`
- Playbook: `trace-forensics`
- Prompt: `Use o playbook trace-forensics. Não há arquivo de trace, cpuprofile nem heap no repositório. Diga isso e não invente um artefato. Não edite o Java.`
- No java-app: o app permanece. A resposta registra a ausência do artefato de perfil.

### 41. prototype

- Comando: `/poteto-mode`
- Playbook: `prototype`
- Prompt: `Use o playbook prototype. Faça dois esboços, só na resposta, de como seria GET /health devolvendo up, sem mudar GET /. Não grave código.`
- No java-app: o app permanece. Os dois esboços ficam na resposta para você escolher.

### 42. feature

- Comando: `/poteto-mode`
- Playbook: `feature`
- Prompt: `Use o playbook feature. Acrescente GET /health devolvendo o texto up. GET / continua exatamente Hello from java-app. Prove os dois com o app no ar.`
- No java-app: passa a existir `GET /health` com corpo `up`. `GET /` segue `Hello from java-app`.

### 43. refactoring

- Comando: `/poteto-mode`
- Playbook: `refactoring`
- Prompt: `Use o playbook refactoring. Mova os mapeamentos HTTP para HomeController no pacote com.example.javaapp. JavaAppApplication fica com main e @SpringBootApplication. Os corpos de GET / e, se existir, GET /health permanecem.`
- No java-app: surge `HomeController`. O comportamento HTTP permanece o mesmo de antes deste passo.

### 44. visual-parity

- Comando: `/poteto-mode`
- Playbook: `visual-parity`
- Prompt: `Use o playbook visual-parity. Não há tela. A referência é o corpo de texto de GET /, exatamente Hello from java-app. Compare a resposta real com essa referência. Não crie UI.`
- No java-app: o app permanece. A checagem é o corpo HTTP, não um pixel de tela.

### 45. authoring-a-skill

- Comando: `/poteto-mode`
- Playbook: `authoring-a-skill`
- Prompt: `Use o playbook authoring-a-skill. Rascunhe um SKILL.md que ensina a subir este java-app e a conferir GET /. Entregue na resposta. Não grave arquivo.`
- No java-app: o app permanece. O rascunho do skill fica na resposta.

### 46. eval

- Comando: `/poteto-mode`
- Playbook: `eval`
- Prompt: `Use o playbook eval. Defina uma avaliação cega: o agente acerta se disser que GET / devolve Hello from java-app sem olhar a resposta pronta. Não edite o Java.`
- No java-app: o app permanece. A entrega é o desenho da avaliação.

### 47. multi-phase-plan

- Comando: `/poteto-mode`
- Playbook: `multi-phase-plan`
- Prompt: `Use o playbook multi-phase-plan. Planeje três fases: teste do GET /, endpoint GET /health com corpo up, extração de HomeController. Não execute as fases e não edite arquivos.`
- No java-app: o app permanece. Você recebe o plano em fases.

### 48. opening-a-pr

- Comando: `/poteto-mode`
- Playbook: `opening-a-pr`
- Prompt: `Use o playbook opening-a-pr. Se esta pasta não for um repositório git, pare e diga isso. Não crie remoto, não faça push e não edite o Java.`
- No java-app: o app permanece. A resposta diz se dá para abrir um PR a partir daqui.

### 49. babysit

- Comando: `/poteto-mode`
- Playbook: `babysit`
- Prompt: `Use o playbook babysit. Não há pull request deste java-app. Diga o que faltaria acompanhar e pare. Não abra PR e não edite o Java.`
- No java-app: o app permanece. A resposta lista o que um PR deste app precisaria ter.

### 50. shipping

- Comando: `/poteto-mode`
- Playbook: `shipping`
- Prompt: `Use o playbook shipping. Não faça merge, não faça push e não crie remoto. Diga se o GET / está provado e pare.`
- No java-app: o app permanece. A resposta diz se o contrato está provado, sem publicar nada.

### 51. autonomous-run

- Comando: `/poteto-mode`
- Playbook: `autonomous-run`
- Prompt: `Use o playbook autonomous-run só para mostrar o plano de conferir GET / até o corpo bater com Hello from java-app. Pare antes de editar e antes de qualquer espera longa.`
- No java-app: o app permanece. Você vê o plano do playbook, e a execução para aí.

### 52. autopilot-stack

- Comando: `/poteto-mode`
- Playbook: `autopilot-stack`
- Prompt: `Use o playbook autopilot-stack para dizer como empilhar três PRs: teste, GET /health, HomeController. Não abra PR, não faça push e não edite o Java.`
- No java-app: o app permanece. A resposta é a pilha proposta.

### 53. autopilot-full

- Comando: `/poteto-mode`
- Playbook: `autopilot-full`
- Prompt: `Use o playbook autopilot-full só para explicar o que ele faria com o java-app até o merge. Não faça merge, não abra PR e não edite arquivos.`
- No java-app: o app permanece. A resposta explica o caminho até o merge, sem executá-lo.

### 54. session-pickup

- Comando: `/poteto-mode`
- Playbook: `session-pickup`
- Prompt: `Use o playbook session-pickup. Retome o estado deste java-app: o que GET / devolve e quais passos desta sequência já mudariam arquivo. Não edite.`
- No java-app: o app permanece. A resposta é o estado para continuar o trabalho.

### 55. pause-safely

- Comando: `/poteto-mode`
- Playbook: `pause-safely`
- Prompt: `Use o playbook pause-safely. Feche este ciclo deixando claro o contrato de GET / e o comando gradlew.bat bootRun. Não edite arquivos.`
- No java-app: o app permanece. A resposta é o ponto em que dá para parar e retomar.

### 56. worktree-cleanup

- Comando: `/poteto-mode`
- Playbook: `worktree-cleanup`
- Prompt: `Use o playbook worktree-cleanup. Não apague worktree, não apague branch e não apague arquivo do java-app. Diga só se há algo seguro para limpar.`
- No java-app: o app permanece. Nada é apagado.

## Princípios (57–80)

Cada comando é o nome do skill. O princípio se aplica a `JavaAppApplication` e ao contrato de `GET /`. Nenhum destes passos edita arquivo.

### 57. principle-laziness-protocol

- Comando: `/principle-laziness-protocol`
- Prompt: `Aplique este princípio ao java-app. A menor mudança que preserva Hello from java-app é mudança nenhuma. Diga isso e não edite.`
- No java-app: o app permanece.

### 58. principle-foundational-thinking

- Comando: `/principle-foundational-thinking`
- Prompt: `Aplique este princípio antes de qualquer lógica nova. Quais são os dados do GET / hoje: caminho, verbo e corpo? Não edite.`
- No java-app: o app permanece. A resposta nomeia caminho `/`, verbo GET e corpo `Hello from java-app`.

### 59. principle-redesign-from-first-principles

- Comando: `/principle-redesign-from-first-principles`
- Prompt: `Se GET /health fizesse parte do desenho desde o início, como JavaAppApplication ficaria? Responda sem editar.`
- No java-app: o app permanece. A resposta é o desenho, não o patch.

### 60. principle-attack-the-premise

- Comando: `/principle-attack-the-premise`
- Prompt: `A premissa é que o corpo de GET / precisa continuar Hello from java-app. Escreva a premissa e diga como testá-la. Não edite.`
- No java-app: o app permanece. A resposta traz a premissa e o teste que a confirma.

### 61. principle-subtract-before-you-add

- Comando: `/principle-subtract-before-you-add`
- Prompt: `Aplique este princípio ao java-app. O que dá para remover antes de acrescentar endpoint? Se a resposta for nada, diga nada. Não edite.`
- No java-app: o app permanece.

### 62. principle-minimize-reader-load

- Comando: `/principle-minimize-reader-load`
- Prompt: `Aplique este princípio a JavaAppApplication. Conte camadas entre o pedido HTTP e o texto de retorno. Não edite.`
- No java-app: o app permanece. A resposta conta o caminho até `home()`.

### 63. principle-outcome-oriented-execution

- Comando: `/principle-outcome-oriented-execution`
- Prompt: `O alvo é HomeController com o mesmo GET /. Descreva o estado final, sem fase de compatibilidade no meio. Não edite.`
- No java-app: o app permanece. A resposta descreve o alvo.

### 64. principle-experience-first

- Comando: `/principle-experience-first`
- Prompt: `Quem chama GET / vê o texto Hello from java-app. Aplique este princípio: o que essa pessoa precisa que o código interno não piore? Não edite.`
- No java-app: o app permanece. A resposta julga a experiência de quem chama o endpoint.

### 65. principle-exhaust-the-design-space

- Comando: `/principle-exhaust-the-design-space`
- Prompt: `Liste duas ou três formas de devolver Hello from java-app no GET / e compare. Não escolha implementando. Não edite.`
- No java-app: o app permanece. As alternativas ficam na resposta.

### 66. principle-build-the-lever

- Comando: `/principle-build-the-lever`
- Prompt: `Aplique este princípio: que comando repetível prova o GET / deste app? Aponte gradlew.bat bootRun e a checagem do corpo. Não edite.`
- No java-app: o app permanece. A resposta nomeia o comando que prova o contrato.

### 67. principle-model-the-domain

- Comando: `/principle-model-the-domain`
- Prompt: `O domínio visível é uma resposta fixa na raiz. Aplique este princípio e diga se um if novo ajudaria. Não edite.`
- No java-app: o app permanece. A resposta trata a resposta fixa como o modelo.

### 68. principle-boundary-discipline

- Comando: `/principle-boundary-discipline`
- Prompt: `Onde está a borda deste app: a porta 8080 e o GET /. O que deve ser validado nessa borda, dado que o corpo é fixo? Não edite.`
- No java-app: o app permanece. A resposta marca a borda HTTP.

### 69. principle-type-system-discipline

- Comando: `/principle-type-system-discipline`
- Prompt: `Aplique este princípio ao retorno de home(), que é String. Diga se um tipo mais estreito valeria para o corpo Hello from java-app. Não edite.`
- No java-app: o app permanece. A resposta julga o tipo do retorno.

### 70. principle-make-operations-idempotent

- Comando: `/principle-make-operations-idempotent`
- Prompt: `Chamar GET / duas vezes seguidas deve devolver o mesmo corpo. Aplique este princípio e diga se o método home já é assim. Não edite.`
- No java-app: o app permanece. A resposta confirma que repetir o GET não muda o resultado.

### 71. principle-migrate-callers-then-delete-legacy-apis

- Comando: `/principle-migrate-callers-then-delete-legacy-apis`
- Prompt: `Não há API antiga além de GET /. Aplique este princípio e diga o que seria migrar chamadores se a raiz mudasse de caminho. Não edite e não mude o caminho.`
- No java-app: o app permanece. `GET /` continua no mesmo lugar.

### 72. principle-separate-before-serializing-shared-state

- Comando: `/principle-separate-before-serializing-shared-state`
- Prompt: `GET / não escreve arquivo nem estado compartilhado. Aplique este princípio e diga se há algo para separar. Não edite.`
- No java-app: o app permanece. A resposta constata que não há estado compartilhado nesse GET.

### 73. principle-prove-it-works

- Comando: `/principle-prove-it-works`
- Prompt: `Prove o GET / no app no ar ou com teste, conferindo o corpo Hello from java-app. Compilar não conta. Não mude o texto.`
- No java-app: o app permanece com esse corpo. A resposta mostra a prova.

### 74. principle-fix-root-causes

- Comando: `/principle-fix-root-causes`
- Prompt: `Não há defeito conhecido no GET /. Aplique este princípio: onde estaria a causa se o corpo viesse errado? Não edite.`
- No java-app: o app permanece. A resposta aponta `home()` como o primeiro lugar do corpo.

### 75. principle-sequence-verifiable-units

- Comando: `/principle-sequence-verifiable-units`
- Prompt: `Quebre em unidades verificáveis: conferir GET /, acrescentar GET /health, extrair HomeController. Cada unidade termina numa checagem. Não execute. Não edite.`
- No java-app: o app permanece. A resposta é a ordem das unidades.

### 76. principle-test-behavior-not-implementation

- Comando: `/principle-test-behavior-not-implementation`
- Prompt: `Aplique este princípio a um teste do java-app. O teste deve ver o corpo de GET /, não o nome do método home. Não edite neste passo.`
- No java-app: o app permanece. A resposta descreve o teste pelo comportamento.

### 77. principle-explain-the-number

- Comando: `/principle-explain-the-number`
- Prompt: `Se alguém disser que o GET / leva N milissegundos, o que limita esse número e o que a medida pode ter pego no lugar do trabalho certo? Não edite.`
- No java-app: o app permanece. A resposta explica o número antes de confiar nele.

### 78. principle-guard-the-context-window

- Comando: `/principle-guard-the-context-window`
- Prompt: `Aplique este princípio: o que deste java-app cabe no chat e o que iria para um subagente se o log de bootRun fosse enorme? Não cole log enorme e não edite.`
- No java-app: o app permanece. A resposta diz o que fica no resumo.

### 79. principle-never-block-on-the-human

- Comando: `/principle-never-block-on-the-human`
- Prompt: `Há uma decisão reversível: extrair HomeController mantendo o corpo de GET /. Aplique este princípio e diga se isso esperaria um sim meu. Não edite.`
- No java-app: o app permanece. A resposta diz que a extração, sendo reversível, seguiria e mostraria o resultado.

### 80. principle-encode-lessons-in-structure

- Comando: `/principle-encode-lessons-in-structure`
- Prompt: `A lição é não mudar Hello from java-app sem teste. Aplique este princípio: onde isso vira teste em vez de frase. Não edite neste passo.`
- No java-app: o app permanece. A resposta aponta o teste como o lugar da lição.

## Agentes (81–82)

### 81. poteto-agent

- Comando: `poteto-agent`
- Prompt: `Abra um subagente com subagent_type poteto-agent. A primeira linha do pedido para ele manda ler o SKILL.md de poteto-mode. A tarefa dele é só ler JavaAppApplication e devolver o corpo de GET /. Ele não edita arquivo.`
- No java-app: o app permanece. O subagente devolve `Hello from java-app` e o chat principal resume.

### 82. comment-sicko

- Comando: `comment-sicko`
- Prompt: `Abra um subagente com subagent_type comment-sicko sobre java-app/src/main/java/com/example/javaapp/JavaAppApplication.java. Ele só aponta comentário e código morto. Não há comentário nesse arquivo. Não apague método nem mude Hello from java-app.`
- No java-app: o app permanece. O agente não encontra comentário para remover, e `home()` continua no lugar.
