---
name: writing-for-agents
description: "Escrever documentos para agentes. Use ao criar ou editar skills, ou ao modificar AGENTS.md ou CLAUDE.md."
---

Referência para escrever qualquer documento que um agente consome: uma skill, um `AGENTS.md` / `CLAUDE.md`, um doc alcançado por um ponteiro. O empacotamento muda; a escrita não muda: as mesmas alavancas tornam cada um previsível, já que o agente segue o mesmo _processo_ a cada execução em vez de produzir a mesma saída.

Quando o documento que você está escrevendo é uma skill, leia [`SKILL-MECHANICS.md`](SKILL-MECHANICS.md) para frontmatter, escolha de invocação e skills roteadoras.

## Ponteiros de contexto

Um **ponteiro de contexto** é uma referência mantida no contexto do agente que nomeia algum material fora de contexto e codifica a condição para alcançá-lo. A description de uma skill é um; uma linha em `AGENTS.md` que nomeia um doc é o mesmo objeto. A _redação_ do ponteiro, e não seu alvo, decide quando o agente alcança o material e com que confiabilidade. Um alvo indispensável atrás de um ponteiro mal redigido é um bug de variância: afie a redação primeiro e só coloque o material inline se a afiação falhar.

Um ponteiro faz dois trabalhos: dizer o que o material é e listar os **ramos** que devem disparar o acesso a ele (um ramo é um caso distinto que o documento trata, de modo que execuções diferentes tomam caminhos diferentes por ele). Cada palavra de um ponteiro sempre carregado custa em todo turno, então ele merece uma poda ainda mais rigorosa que o corpo:

- **Coloque a palavra principal no início**: é no ponteiro que ele faz seu trabalho de disparo.
- **Um gatilho por ramo.** Sinônimos que renomeiam um único ramo são um ramo escrito duas vezes; funda-os e mantenha apenas ramos genuinamente distintos.
- **Corte a identidade que o corpo já carrega.**

## Os dois carregamentos

Todo documento e ponteiro que você adiciona consome um de dois orçamentos:

- **Context load** é o custo do material sempre carregado na janela do agente: uma linha de `AGENTS.md`, a description de uma skill, qualquer coisa presente no contexto a cada turno, gastando tokens e atenção quer dispare ou não.
- **Cognitive load** é o custo para o humano: quais documentos existem e quando recorrer a cada um. O humano é o índice. Não é um custo a minimizar: é o preço da agência humana; gaste-o onde o julgamento humano importa e remova-o onde não importa.

Material alcançado apenas por um ponteiro escapa do context load ao preço da linha do próprio ponteiro; material sem ponteiro algum depende inteiramente do cognitive load.

## Hierarquia da informação

Um documento é construído a partir de dois tipos de conteúdo: **steps** (as ações ordenadas que o agente executa) e **reference** (definições, regras, fatos consultados sob demanda). Os dois se misturam livremente: tudo de steps (uma receita), tudo de reference (as regras de uma revisão, esta skill) ou ambos. A decisão central é onde cada parte fica na **hierarquia da informação**, uma escada ordenada por quão imediatamente o agente precisa do material:

1. **Step no arquivo** é o nível principal: o que o agente faz, em ordem.
2. **Reference no arquivo** é consultado sob demanda. Frequentemente é um conjunto de pares legítimo e plano (todas as regras de uma revisão no mesmo degrau), o que é uma boa arrumação, não um smell.
3. **Reference revelada** é empurrada para um arquivo separado, alcançada por um ponteiro de contexto, carregada somente quando o ponteiro dispara. Vai de um arquivo irmão na mesma pasta até reference externo completo, que mora em qualquer lugar e ao qual qualquer documento pode apontar.

Empurrar pouco para baixo e o topo incha; empurrar demais e você esconde material que o agente realmente precisa. Essa tensão é toda a decisão.

**Divulgação progressiva** é o movimento para baixo na escada (sair do arquivo principal e ficar atrás de um ponteiro) para que o topo permaneça legível. Não é principalmente optimização de tokens: é como a hierarquia é protegida. Ramificação é o teste de divulgação mais limpo: coloque inline o que todo ramo precisa e empurre atrás de um ponteiro o que só alguns ramos alcançam. Quando um documento tem steps, reference no arquivo que deveria ser revelada os enterra e transforma prestar atenção neles em cara ou coroa: é uma alavanca de variância, não apenas de legibilidade.

**Co-localização** é a companheira dentro do arquivo: onde a escada decide _quão longe para baixo_ uma parte fica, a co-localização decide _o que fica ao lado dela_ uma vez ali. Mantenha a definição, as regras e as ressalvas de um conceito sob um mesmo título em vez de espalhadas, para que ler uma parte traga as vizinhas consigo. O teste: o documento deve ler como documentação escrita para o agente. Material agrupado lê assim; material espalhado não. (Distinto de duplicação: esta repete um significado em dois lugares; espalhar fragmenta um significado entre muitos.)

**Proliferação** é o modo de falha aqui: um documento simplesmente longo demais, mesmo quando toda linha está viva e única. A atenção se dilui no excesso e toda linha extra é mais uma a manter relevante. A cura é a escada: revele reference atrás de ponteiros e divida por ramo ou sequência para que cada caminho carregue apenas o que precisa.

## Steps e critérios de conclusão

Todo step termina em um **critério de conclusão**, a condição que diz ao agente que o trabalho está pronto. Duas propriedades o tornam uma alavanca:

- **Clareza**: o agente consegue distinguir pronto de não pronto? Um limite vago ("entendimento alcançado") convida à **conclusão prematura**: encerrar o step antes de ele estar genuinamente pronto, com a atenção escorregando para _parecer pronto_. Os steps visíveis ainda pela frente (os **post-completion steps**) fornecem a tração; a clareza do critério é a resistência. Defenda nesta ordem: **afie o limite primeiro** (local e barato); só se ele for irremediavelmente nebuloso _e_ você observar a corrida, esconda os steps posteriores dividindo a sequência. Esconder só funciona através de uma fronteira de contexto real (um hand-off ou o despacho de um subagente; uma chamada inline deixa os steps posteriores no contexto e não limpa nada).
- **Exigência**: quanto ele pede. "Todo modelo modificado foi contabilizado" força trabalho exaustivo onde "produza uma lista de mudanças" não força. A exigência impulsiona o **trabalho braçal** (a escavação que o agente faz dentro da tarefa, latente na redação em vez de escrita como seu próprio step), e não está limitada a steps: "toda regra aplicada" vincula um corpo de reference plano assim como "todo step concluído" vincula uma sequência, e é assim que um documento todo de reference ainda carrega uma barra de exaustividade.

Os critérios mais fortes são verificáveis e exaustivos ao mesmo tempo.

## Quando dividir

Dividir um documento em dois consome um dos dois carregamentos, então divida apenas quando o corte compensa:

- **Por sequência**: divida uma sequência de steps em que os post-completion steps tentam o agente a apressar o step à frente dele. Mantê-los fora de vista gera mais trabalho braçal na tarefa atual. Cuidado com o inverso: mesclar sequências expõe os steps posteriores de cada step ao que vem depois, convidando à conclusão prematura.
- **Por invocação**, específico de skill: veja [`SKILL-MECHANICS.md`](SKILL-MECHANICS.md).

## Palavras principais

Uma **palavra principal** é um conceito compacto que já vive no pré-treinamento do modelo e com o qual o agente pensa ao executar o documento (_lesson_, _fog of war_, _tracer bullets_). Repetida como token, nunca como frase, ela acumula uma definição distribuída e ancora toda uma região de comportamento no menor número de tokens, recrutando priors que o modelo já tem. Criar a sua própria funciona se você a definir com clareza, mas uma palavra inventada não recruta priors: você paga em tokens de definição o que uma palavra pré-treinada dá de graça; prefira uma palavra existente.

Ela ancora duas vezes. No corpo, _execução_: o agente recorre ao mesmo comportamento toda vez que a palavra aparece, e dentro de reference plano ela foca a atenção em uma classe de coisas a procurar. Em um ponteiro, _invocação_: quando a mesma palavra vive nos seus prompts, nos seus docs e na sua codebase, o agente liga essa linguagem compartilhada ao material e o alcança com mais confiabilidade.

Procure oportunidades de refatorar com palavras principais. Uma tríade soletrada em três lugares, um ponteiro gastando uma frase para gesticular para uma ideia. Cada um é uma passagem pedindo para se fundir em um único token:

- "fast, deterministic, low-overhead" → _tight_ (um _tight_ loop).
- "a loop you believe in" → _red_, transformando um portão nebuloso em um estado observável binário (o loop fica _red_ no bug, ou não fica).

Você ganha duas vezes: menos tokens e um gancho mais afiado para o agente pendurar seu raciocínio. Presuma que todo documento carrega reformulações que as palavras principais aposentam. Vá encontrá-las.

**Negação** é o modo de falha ao lado desta alavanca: direcionar por proibição arrasta o comportamento proibido para o contexto e o torna _mais_ disponível, não menos. _Não pense num elefante_, e o elefante é tudo o que existe; a negação é um modificador fraco que o conceito fortemente ativado ultrapassa, de modo que a proibição se lê pela metade como uma instrução para fazer a coisa. Formule o **positivo**: declare o comportamento desejado ("escreva comentários de uma linha") para que o proibido nunca seja pronunciado. Uma proibição merece seu lugar apenas como guardrail rígido que não pode ser formulado de forma positiva; mesmo assim, acompanhe-a do alvo positivo para que a atenção caia no que fazer.

## Poda

- Mantenha cada significado em uma **única fonte da verdade**: um lugar autoritativo, de modo que mudar o comportamento seja uma edição em um só lugar. **Duplicação** (o mesmo significado em mais de um lugar) custa manutenção e tokens e infla a proeminência de um significado na escada além de seu posto real. (O inverso acidental de uma palavra principal, que repete um token de propósito, nunca o significado.)
- O **ambiente** também é uma fonte da verdade (scripts de `package.json`, arquivos de configuração, o layout de diretórios, saída de `--help`), e um documento que o repete é um **cache**: uma cópia de uma consulta, que só merece seu carregamento quando a consulta é cara. Guarde em cache o que o agente não consegue encontrar olhando: a convenção não escrita, a razão por trás de uma escolha, o problema que nenhuma config confessa. Deixe consultas de um arquivo ou um comando para o ambiente, onde não podem ficar desatualizadas.
- Verifique cada linha quanto à **relevância**: ela ainda diz respeito ao que o documento faz? Uma linha perde relevância por nunca dizer respeito à tarefa (mera exposição, ou um ramo que deveria ser revelado) ou por ficar desatualizada conforme o comportamento ou o mundo que ela descreve muda. Documentos mais curtos são mais fáceis de manter relevantes. Sem disciplina de poda, o destino padrão é a **sedimentação**: camadas obsoletas que se acumulam porque acrescentar parece seguro e remover parece arriscado, até que você precise escavar até elas para achar o que ainda está vivo.
- Cace **no-ops** frase por frase: uma instrução que o modelo já obedece por padrão paga carregamento para não dizer nada. O teste (ela muda o comportamento em relação ao padrão?) é relativo ao modelo, não ao leitor: duas pessoas discordando sobre um no-op discordam sobre o padrão, e resolvem isso executando o documento, não debatendo. Quando uma frase falha, apague a frase inteira em vez de aparar palavras dela. O teste também avalia as palavras principais: uma palavra fraca demais para vencer o padrão (_be thorough_ quando o agente já é bastante thorough) é um no-op, e a correção é uma palavra mais forte (_relentless_), não uma técnica diferente.
