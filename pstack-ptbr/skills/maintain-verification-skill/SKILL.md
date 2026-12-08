---
name: maintain-verification-skill
description: "Passada periódica que mantém honestas a skill de verificação de um projeto e o mapa de funcionalidades: leitores de fonte em paralelo por funcionalidade, uma sessão ao vivo dirigindo cada funcionalidade, no máximo um PR de correções provadas. Use para /maintain-verification-skill ou \"audit the verify skill\", \"audite a skill de verificação\"."
disable-model-invocation: true
---

# Mantenha uma skill de verificação

Um mapa de funcionalidades apodrece no momento em que o app muda. Esta skill é o loop de manutenção de uma skill gerada por `/create-verification-skill` (ou qualquer skill de verificação local ao projeto com um mapa de funcionalidades). A unidade de rigor é a funcionalidade, não cada frase: cubra todo arquivo de funcionalidade a partir do fonte e exercite toda funcionalidade ao vivo, sem terminalizar cada bullet.

## Desfechos

Escolha um, e diga qual:

- **clean**: toda funcionalidade teve cobertura de fonte e ao vivo. Nada que valha entregar. Sem branch, sem PR.
- **changed**: um PR entrega correções provadas de doc, harness ou mapa.
- **blocked**: a cobertura não pôde terminar ou uma correção provada não pôde ser entregue com segurança. Diga exatamente o que bloqueou.

## Escopo de edição

Edite só o próprio diretório da skill de verificação (o SKILL.md dela, features/, e quaisquer scripts de harness que ela é dona). Nunca edite código de produto durante uma rodada: um comportamento que o mapa descreve e o app não faz mais é ou deriva de doc (conserte o mapa) ou uma regressão de produto (reporte, não encubra na doc).

## Passada

0. **Localize o alvo.** Encontre a skill de verificação a manter: a skill local ao projeto cujo corpo tem seções de launch/drive e um mapa de funcionalidades (em geral `.cursor/skills/verify-*/`). Vários candidatos: pergunte qual. Nenhum: pare e aponte para `/create-verification-skill` em vez de inventar um alvo.

1. **Higiene do índice.** Leia o README do mapa de funcionalidades e faça glob dos arquivos irmãos. Conserte entradas faltando, extras, duplicadas ou mortas. Leve. Sem inventário gerado.

2. **Onda de fonte.** Um subagente somente leitura por arquivo de funcionalidade, lançados juntos. Cada um explica "como esta funcionalidade voltada à pessoa funciona?" a partir do fonte, sinaliza deriva provável de doc com citações, e devolve uma receita concisa de verificação ao vivo. Os filhos nunca dirigem o app e nunca editam arquivos. Forma da volta: resumo da funcionalidade / pontos de entrada no fonte / deriva provável ou nenhuma / uma receita.

3. **Reconcilie.** Todo arquivo de funcionalidade tem um resumo devolvido. Una receitas que se sobrepõem no menor número prático de estados do app. Confira por amostragem a deriva citada. Não reprove afirmações limpas. Varra o churn recente em busca de superfícies voltadas à pessoa que faltam no mapa. Exija um caminho concreto de fonte antes de chamar uma de faltando.

4. **Passada ao vivo.** Obrigatória mesmo quando o fonte parece limpo. O coordenador é dono de toda direção. Siga o próprio modelo de lançamento da skill de verificação: uma instância de vida longa dirigida em série para servidores e UIs, ou uma sessão isolada nova por direção para CLIs de vida curta (a seção Launch da skill decide, não esta). Exercite toda funcionalidade pelo menos uma vez, e segure três invariantes a passada inteira, qualquer que seja a falha: (1) nunca dirija uma instância que você não checou a saúde desde a última vez que ela fez algo surpreendente. Doctor antes da primeira direção, doctor em cada sessão nova onde a sessão é a unidade, doctor de novo depois de qualquer direção que falhou, e onde o doctor não vê a falha (um estado de UI travado num processo saudável), reinicie para um estado conhecido ou relance em vez de torcer. (2) a evidência capturada até agora sobrevive a toda limpeza, checada no lugar nomeado, não assumida. (3) nada que uma direção iniciou sobrevive à utilidade dessa direção. Resíduo de iteração que falhou é limpo esteja a sessão travada, encerrada ou compartilhada (para uma instância compartilhada, limpe o resíduo, não a instância). Uma falha de doctor causada por deriva da skill é deriva: conserte sob o escopo de edição e tente uma vez. Reinicie o que a correção invalidou, nada mais, antes de chamar a passada de `blocked`. Uma funcionalidade que não se alcança é `verified-unreachable` só com o pré-requisito concreto (auth, direito, SO, estado externo) e a rota tentada. Se o mapa omite esse pré-requisito, isso é deriva. Qualquer correção de harness da triagem é redirigida ao vivo antes de entregar. O teardown final acontece depois da última direção da rodada, inclusive essas reprovas, para nada sobreviver à rodada (a evidência fica, conforme a skill).

5. **Triagem.** Descrição errada ou faltando do ponto de vista de quem usa: deriva de doc, conserte. Comportamento que funciona e o harness não consegue dirigir: lacuna de harness, conserte. Uma correção de harness segue a mesma regra de helpers da geração (scripts executáveis, invocação documentada no corpo da skill). Comportamento do app que está de fato quebrado: lacuna de produto. Registre para a pessoa, mantenha fora deste PR.

6. **Entregue ou pare.** Para changed: um PR de correções provadas, relendo todo arquivo mudado primeiro. Para clean ou blocked: sem PR, reporte o desfecho e a cobertura com honestidade.

Mantenha notas concisas da rodada (funcionalidades cobertas, pré-requisitos inalcançáveis, deriva confirmada, desfecho) num lugar scratch. Não faça commit delas.
