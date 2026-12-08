# 00 — Visão geral do monorepo

Este capítulo é o mapa. Em dez minutos de leitura você deve sair sabendo três coisas: o que existe nesta raiz, por que cada pedaço existe e em que ordem estudá-los.

Não há código para escrever aqui. Há decisões de navegação para tomar. Ignore os detalhes de implementação nesta primeira passagem; eles voltam nos capítulos seguintes.

Neste capítulo:

1. O que é este monorepo.
2. Mapa de diretórios.
3. O que são as skills do Matt Pocock.
4. Como elas aparecem no seu agente.
5. A aplicação de exemplo.
6. Como navegar o tutorial.
7. Dois caminhos de uso.
8. Convenções do repositório.

---

## 1. O que é este monorepo

Aqui convivem três artefatos. Cada um explica os outros dois.

| Artefato | Onde fica | Por que existe |
| --- | --- | --- |
| Tradução das skills | `mattpocock-skills-ptbr/` | Tornar o método de trabalho do Matt Pocock legível e utilizável em português do Brasil. |
| Aplicação de exemplo | `app/` | Servir de campo de prova: um domínio pequeno o suficiente para não competir com o processo. |
| Tutorial | `tutorial/` | Registrar o caminho, na ordem em que faz sentido percorrê-lo. |

A relação é assim: **as skills são o método de trabalho; a app é o campo de prova; o tutorial é o roteiro entre os dois.**

Pense na separação como uma decisão de design, não como três projetos aleatórios em uma pasta. Se você estudasse apenas as skills, teria vocabulário sem oportunidade de usá-lo. Se estudasse apenas a app, teria um CRUD Java sem a disciplina de especificar, testar, revisar e entregar. O monorepo existe para que você alterne entre os dois sem trocar de contexto.

A app não é o produto final. Ela é o material sobre o qual você aplica o método. Isso explica por que o domínio é deliberadamente enxuto e por que as missões práticas pedem evoluções, não uma reformulação completa.

Há uma segunda razão para manter os três artefatos juntos. As skills orientam você a produzir artefatos de processo: um spec, uma lista de tickets, uma decisão arquitetural. Sem um lugar para esses artefatos e sem código para aplicá-los, o método vira conversa. Aqui o spec tem destino em `docs/`, o ticket vira trabalho em `app/` e o resultado é verificável com um comando no terminal.

Uma consequência prática: quando uma skill pede um spec, um ticket ou uma decisão registrada, o destino é `docs/`, não um arquivo improvisado dentro de `app/`. Você verá isso com mais detalhe na seção 8.

### O que você não vai encontrar aqui

Este monorepo não é um sistema de ingressos pronto para produção. Não há pagamento, autenticação, interface web, confirmação de reserva nem deploy. Se você procurar essas coisas, vai concluir que a app está incompleta. Ela está incompleta de propósito: o que importa é o ciclo de trabalho que você executa em cima dela.

Também não há uma instalação de skills a ser executada na raiz. A descoberta pelo agente já está resolvida pela junção descrita na seção 4. O que existe para configurar é o seu agente, não este repositório.

---

## 2. Mapa de diretórios

A raiz contém estas entradas. Os nomes abaixo foram lidos da raiz do monorepo, não assumidos.

| Entrada | Tipo | Propósito |
| --- | --- | --- |
| `app/` | diretório | Projeto Java de exemplo (Plataforma de Eventos e Ingressos). |
| `mattpocock-skills-ptbr/` | diretório | As 40 skills traduzidas. Cada subpasta é uma skill. |
| `.opencode/` | diretório | Configuração local do agente. Contém apenas a junção `skills`. |
| `.opencode/skills/` | junção | Ponto de descoberta de skills do OpenCode; aponta para `mattpocock-skills-ptbr/`. |
| `docs/` | diretório | Artefatos de processo: `specs/`, `tickets/` e `decisions/`. |
| `tutorial/` | diretório | Este capítulo e os demais capítulos do roteiro. |
| `.tmp-mattpocock-skills/` | diretório | Clone de referência do projeto upstream, usado na preparação da tradução. Ignorado pelo `.gitignore`. |
| `.tmp-inventory.json` | arquivo | Inventário da tradução (contagens, lotes e classificação). Ignorado pelo `.gitignore`. |
| `.gitignore` | arquivo | Exclui os temporários da orquestração, artefatos do Gradle e arquivos de IDE. |

Em forma de árvore, ignorando o conteúdo interno das skills:

```text
matt-skills-ptbr/
├── .opencode/
│   └── skills/                  -> junção para mattpocock-skills-ptbr/
├── app/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradlew.bat
│   ├── gradle/
│   └── src/{main,test}/
├── docs/
│   ├── decisions/
│   ├── specs/
│   └── tickets/
├── mattpocock-skills-ptbr/      (40 pastas de skills)
├── tutorial/
├── .gitignore
├── .tmp-inventory.json          (temporário, ignorado)
└── .tmp-mattpocock-skills/      (temporário, ignorado)
```

As duas entradas temporárias merecem uma palavra. Elas documentam de onde veio a tradução, mas não são parte do que você deve editar ou copiar. O `.gitignore` as exclui justamente para que o conteúdo entregue seja só o que importa.

Leia a árvore como um mapa de responsabilidades, não como uma hierarquia de dependências. `app/` não depende de `mattpocock-skills-ptbr/` em tempo de execução. A ligação entre eles acontece no seu fluxo de trabalho, mediada pelo agente.

### Dentro de `app/`

A estrutura de `app/` segue o layout padrão do Gradle. O que muda é o pacote `br.dev.eventos`, dividido por camada:

| Caminho (a partir da raiz) | O que fica ali |
| --- | --- |
| `app/build.gradle.kts` | Plugins, toolchain Java 25 e dependências. |
| `app/settings.gradle.kts` | Nome do projeto Gradle (`eventos`) e repositórios de plugins. |
| `app/gradlew.bat` | Wrapper do Gradle para Windows. |
| `app/src/main/java/br/dev/eventos/EventosApplication.java` | Classe de inicialização do Spring Boot. |
| `app/src/main/java/br/dev/eventos/domain/` | Entidades e exceções de domínio. |
| `app/src/main/java/br/dev/eventos/persistence/` | Repositórios JPA. |
| `app/src/main/java/br/dev/eventos/service/` | Regras de aplicação. |
| `app/src/main/java/br/dev/eventos/web/` | Controllers e o tratamento global de erros. |
| `app/src/main/java/br/dev/eventos/web/dto/` | Objetos de requisição e resposta. |
| `app/src/main/resources/application.properties` | Configuração de H2, Flyway, threads virtuais e ProblemDetail. |
| `app/src/main/resources/db/migration/V1__create_events_and_batches.sql` | Migração inicial com as tabelas `events` e `ticket_batches`. |
| `app/src/main/resources/db/migration/V2__create_reservations.sql` | Migração da tabela `reservations`. |
| `app/src/test/java/br/dev/eventos/domain/` | Testes das regras de `Evento`, `Lote` e `Reserva`. |
| `app/src/test/java/br/dev/eventos/web/` | Testes de integração da API, incluindo o de concorrência. |

A separação por camada existe para dar ao agente fronteiras explícitas. Quando uma skill pede uma seam — um ponto onde o comportamento é observável — ela pode apontar para o controller, para o service ou para a entidade, e você sabe onde olhar.

Você não precisa decorar essa tabela. Volte a ela quando o capítulo 01 pedir para localizar uma camada.

---

## 3. O que são as skills do Matt Pocock

Uma skill é uma pasta com um arquivo `SKILL.md` e, quando necessário, arquivos auxiliares ao lado dele. O `SKILL.md` começa com frontmatter contendo `name` e `description`. O corpo traz o procedimento que o agente deve seguir. Os arquivos auxiliares são referências, modelos ou scripts que o agente lê sob demanda.

Aqui está o frontmatter de uma skill traduzida, a de TDD:

```markdown
---
name: tdd
description: Desenvolvimento orientado a testes. Use quando o usuário quiser
  construir features ou corrigir bugs test-first, mencionar "red-green-refactor"
  ou quiser testes de integração.
---

Corpo da skill com o procedimento.
```

O campo `description` é a peça mais importante do frontmatter. É ele que diz ao agente quando a skill é relevante. Uma descrição vaga produz uma skill que nunca é carregada; uma descrição ampla demais produz uma skill carregada em toda tarefa.

O ponto importante é o carregamento sob demanda. O agente não recebe o texto inteiro de todas as skills a cada mensagem. Ele recebe uma lista enxuta com ID, nome e descrição. Quando a tarefa combina com uma descrição, ele carrega o corpo daquela skill. Isso mantém o contexto livre para o problema que você está resolvendo.

Algumas skills guardam apoio em arquivos separados. A skill `tdd` tem `tests.md`, `mocking.md` e uma pasta `agents/`. A skill `domain-modeling` tem `ADR-FORMAT.md` e `GLOSSARY-FORMAT.md`. A skill `perfect-docs` tem `learn.md`, `guides.md`, `reference.md`, `style.md`, `links.md` e `examples.md`. O `SKILL.md` manda consultar esses arquivos no momento certo; o agente não os lê de antemão.

O ID da skill vem do nome da pasta, não do campo `name`. Por isso os nomes das pastas são `kebab-case` em inglês: `to-spec`, `code-review`, `writing-for-agents`. O `name` é apenas o rótulo de exibição.

### As 40 skills traduzidas

São 40 pastas diretamente dentro de `mattpocock-skills-ptbr/`. Elas ficam em um único nível; os grupos abaixo são uma classificação funcional, não subdiretórios no disco.

| Grupo funcional | Qtd. | O que o grupo cobre |
| --- | --- | --- |
| Engenharia | 20 | Desenvolvimento, revisão, design de codebase, modelagem de domínio, specs e tickets. |
| Em progresso (`in-progress`) | 9 | Escrita, entrega contínua de software, configuração de ambientes e documentação. |
| Utilitários (`misc`) | 4 | Guardrails de git, migração de asserções, scaffold de exercícios, hooks de commit. |
| Produtividade | 7 | Entrevistas, questionários, ensino, repasse de contexto e escrita para agentes. |

A soma fecha em 40. Se você contar as pastas no disco, deve encontrar o mesmo número.

Os nomes, agrupados pela mesma classificação:

```text
Engenharia (20)
ask-matt                  code-review               codebase-design
diagnosing-bugs           domain-modeling           grill-with-docs
implement                 implement-spec            improve-codebase-architecture
pr                        prototype                 research
retro                     setup-matt-pocock-skills  tdd
to-spec                   to-tickets                triage
wayfinder                 wizard

Em progresso (9)
chief-of-staff            claude-handoff            loop-me
perfect-docs              setup-ts-deep-modules     software-factory
writing-beats             writing-fragments         writing-shape

Utilitários (4)
git-guardrails-claude-code  migrate-to-shoehorn     scaffold-exercises
setup-pre-commit

Produtividade (7)
grill-me                  grilling                  handoff
teach                     to-questionnaire          wait-what
writing-for-agents
```

Algumas skills são decorrentes de um fluxo maior. A sequência típica de uma ideia até a entrega passa por afiar a ideia, escrever um spec, dividir em tickets, implementar, revisar e registrar a retro. Outras são independentes: você as chama quando a necessidade aparece. Há ainda skills que são camadas de vocabulário, usadas por baixo para manter a conversa consistente. Você não precisa memorizar o mapa agora; o capítulo 04 é a referência.

Repare que os rótulos dos grupos não são pastas. Se você procurar `mattpocock-skills-ptbr/engineering/`, não vai encontrar. A classificação ajuda a entender a função; o disco é plano.

### Quem aciona a skill: você ou o agente

Há dois modos de invocação, e a diferença afeta como você trabalha.

| Modo | Quantidade | Como aparece | Exemplos |
| --- | --- | --- | --- |
| Acionada pelo agente (`model-invoked`) | 16 | A descrição entra na lista que o agente consulta a cada passo; ele decide carregar. | `code-review`, `tdd`, `perfect-docs`, `domain-modeling`. |
| Acionada por você (`user-invoked`) | 24 | Não entra na lista automática do agente; você a chama pelo ID quando quiser. | `to-spec`, `to-tickets`, `implement`, `grill-with-docs`, `handoff`. |

No arquivo, a distinção aparece no frontmatter. Uma skill `user-invoked` traz `disable-model-invocation: true`. Sem essa chave, a skill é `model-invoked`.

Por que existem os dois modos? Algumas atividades são contínuas e o agente precisa iniciá-las sozinho ao notar o contexto: revisar código depois de uma mudança, aplicar TDD ao escrever um teste. Outras são decisões suas: você é quem decide que uma conversa virou spec, que um ticket deve ser implementado, que uma sessão precisa ser repassada. Colocar essas últimas no controle do agente geraria interrupções.

Uma skill oculta da lista automática continua registrada. Você pode carregá-la explicitamente pelo ID. Na prática, isso significa que `disable-model-invocation: true` controla *quem inicia*, não *se a skill existe*.

Se você for escrever uma skill nova, decida primeiro o modo. Uma regra útil: se a habilidade deve disparar sempre que o contexto aparece, deixe o agente decidir. Se ela representa um ponto de decisão seu, marque `disable-model-invocation: true`.

---

## 4. Como elas aparecem no seu agente

O OpenCode descobre skills de projeto em `.opencode/skills`. Aqui essa pasta não é uma cópia: é uma **junção** (junction) do Windows que aponta para `mattpocock-skills-ptbr/`.

Confira a partir da raiz do monorepo:

```powershell
Get-Item .opencode\skills | Select-Object LinkType, Target
```

Saída esperada:

```text
LinkType Target
-------- ------
Junction C:\Users\danie\dev\matt-skills-ptbr\mattpocock-skills-ptbr
```

O campo `LinkType` é a prova. Se ele trouxer outro valor, você não está diante da junção esperada e vale parar para investigar antes de editar qualquer tradução.

O efeito prático é o que importa. Quando você edita `mattpocock-skills-ptbr\tdd\SKILL.md`, está editando o mesmo arquivo que o agente lê em `.opencode\skills\tdd\SKILL.md`. Não há cópia, não há etapa de sincronização e não há risco de as duas versões divergirem. A junção é uma entrada de diretório que aponta para outro diretório no mesmo volume.

Isso também define onde editar. Use sempre o caminho `mattpocock-skills-ptbr/...` como endereço canônico. O caminho `.opencode/skills/...` existe para o agente, não para você escrever nele.

### Como confirmar o que está carregado

No disco, liste as pastas vistas pelo agente:

```powershell
Get-ChildItem .opencode\skills -Directory | Select-Object -ExpandProperty Name
```

A lista deve trazer os 40 nomes da seção 3. Se alguma pasta estiver faltando, verifique a junção antes de suspeitar da skill.

Junto ao agente, há duas formas de observar o que foi carregado:

- As skills disponíveis aparecem na descrição da ferramenta `skill` que o agente usa. Ao perguntar "quais skills estão disponíveis?", ele responde a partir dessa lista de IDs, nomes e descrições.
- Para carregar uma skill específica na sua própria mensagem, mencione o ID com o prefixo `@`, por exemplo `@tdd`. O agente então lê o corpo do `SKILL.md` na hora.

Os arquivos auxiliares não entram automaticamente. Se o `SKILL.md` manda consultar `tests.md` ou `scripts/`, o agente lê esses arquivos quando chegar a essa instrução. É por isso que editar um arquivo auxiliar também altera o comportamento da skill, sem nenhuma outra etapa.

Um detalhe de horizonte: o agente monta a lista de skills disponíveis a cada passo do modelo. Se você corrigir uma tradução no meio de uma sessão, a correção vale para o carregamento seguinte. Não é necessário reinstalar nada.

### Sintomas e causas prováveis

| Sintoma | Primeira verificação |
| --- | --- |
| Uma skill não aparece na lista do agente. | O `SKILL.md` está diretamente na pasta da skill e tem `description` no frontmatter? |
| O agente carrega uma versão antiga do texto. | Você editou em `mattpocock-skills-ptbr/` e a junção aponta para lá? |
| Duas skills com o mesmo ID competem. | IDs vêm do nome da pasta; procure pastas com o mesmo nome em outras origens de skills. |
| A skill existe mas nunca é sugerida. | Ela tem `disable-model-invocation: true`; nesse caso, chame pelo ID. |

---

## 5. A aplicação de exemplo

A app é a **Plataforma de Eventos e Ingressos**. O domínio foi escolhido para ser pequeno e fácil de verificar:

- Um **evento** tem nome, descrição, início, fim e local. A regra de período impede que o fim preceda o início.
- Um **lote de ingressos** pertence a um evento e tem nome, preço, quantidade total, quantidade disponível e janela de venda.
- A **disponibilidade** é a quantidade disponível do lote. Na criação, ela começa igual à quantidade total.
- A **reserva temporária** segura uma quantidade de um lote por tempo limitado, decrementa a disponibilidade de forma atômica e devolve a quantidade ao lote quando é cancelada ou expira.

Domínio enxuto não significa domínio vazio. As entidades já validam suas entradas e lançam exceções de domínio. Isso dá ao agente algo real para testar, sem exigir que você aprenda um sistema complexo antes de aplicar o método.

As validações ficam nos métodos de criação das entidades. `Evento.create` recusa nome vazio, datas ausentes e período invertido. `Lote.create` recusa evento ausente, nome vazio, preço negativo, quantidade total não positiva e janela de venda invertida. `Reserva.criar` recusa lote ausente, quantidade não positiva e expiração que não seja posterior à criação. Os erros são coletados em uma lista antes de virar exceção, para que a resposta de validação traga todos os campos problemáticos de uma vez.

A migração `V1__create_events_and_batches.sql` reflete as regras de evento e lote no banco. As tabelas `events` e `ticket_batches` têm restrições de período, preço não negativo e disponibilidade entre zero e a quantidade total. A migração `V2__create_reservations.sql` acrescenta `reservations`, com quantidade positiva, status limitado ao enum e `expires_at` posterior a `created_at`. O Hibernate roda com `ddl-auto=validate`, então o schema é a referência: se você mudar uma entidade sem mudar a migração, a aplicação avisa.

### Stack confirmada nos arquivos

| Tecnologia | Versão ou configuração | Onde conferir |
| --- | --- | --- |
| Java | toolchain 25 | `app/build.gradle.kts` |
| Gradle | wrapper 9.9.3, script em Kotlin DSL | `app/gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| Spring Boot | 4.2.0 | `app/build.gradle.kts` |
| H2 | em memória, banco `eventos` | `app/src/main/resources/application.properties` |
| Flyway | habilitado, migrações `V1` e `V2` em `db/migration` | `application.properties`, `V1__create_events_and_batches.sql` e `V2__create_reservations.sql` |
| JPA/Hibernate | `ddl-auto=validate` | `app/src/main/resources/application.properties` |
| Threads virtuais | `spring.threads.virtual.enabled=true` | `app/src/main/resources/application.properties` |
| ProblemDetail (RFC 9457) | `spring.mvc.problemdetails.enabled=true` e `ApiExceptionHandler` | `application.properties` e `app/src/main/java/br/dev/eventos/web/ApiExceptionHandler.java` |

O `ApiExceptionHandler` não é detalhe decorativo. Ele garante que erros de validação, erros de domínio e erros do próprio framework saiam com `type`, `title` e `errors` consistentes. Quando você evoluir a API, preserve esse contrato.

Threads virtuais também fazem parte do experimento. A configuração habilita o uso pelo Spring MVC. É um detalhe de infraestrutura que você não precisa ativar manualmente, mas precisa saber que existe ao raciocinar sobre a concorrência no teste de reserva.

### Superfície HTTP atual

Os controllers expõem estas rotas neste momento:

| Método | Rota | Finalidade |
| --- | --- | --- |
| `POST` | `/api/events` | Criar evento. |
| `GET` | `/api/events` | Listar eventos. |
| `GET` | `/api/events/{id}` | Buscar evento por ID. |
| `POST` | `/api/events/{eventId}/batches` | Criar lote em um evento. |
| `GET` | `/api/events/{eventId}/batches` | Listar lotes de um evento. |
| `GET` | `/api/events/{eventId}/batches/{batchId}` | Buscar lote de um evento. |
| `POST` | `/api/batches/{batchId}/reservations` | Reservar ingressos de um lote. |
| `GET` | `/api/reservations/{id}` | Consultar reserva. |
| `DELETE` | `/api/reservations/{id}` | Cancelar reserva. |

Trate esta tabela como retrato do estado atual, não como contrato congelado. As missões do capítulo 03 ampliam a superfície.

Os testes existem em duas frentes: testes de domínio para `Evento`, `Lote` e `Reserva`, e testes de integração da API para eventos, lotes e reservas, incluindo um teste de concorrência com virtual threads. Use-os como rede de segurança quando o agente mudar regras de negócio.

### Comandos que funcionam no PowerShell

A partir da raiz do monorepo:

```powershell
cd app; .\gradlew.bat test
cd app; .\gradlew.bat bootRun
```

O primeiro roda a suíte de testes. O segundo sobe a aplicação com H2 em memória. Use a forma `.bat` do wrapper; a forma Unix (`./gradlew`) não é o caminho normal no Windows.

Se o wrapper precisar baixar o Gradle pela primeira vez, a rede é necessária nesse momento. Depois disso, os builds seguintes usam a distribuição em cache.

---

## 6. Como navegar o tutorial

Os capítulos formam uma sequência. Leitura vem antes de prática, e a referência fica para o fim.

| Capítulo | Natureza | O que resolve |
| --- | --- | --- |
| `00-visao-geral.md` (este) | Leitura | Orienta você sobre o que existe, por que existe e onde olhar primeiro. |
| [`01-setup-e-arquitetura.md`](01-setup-e-arquitetura.md) | Leitura + verificação | Faz o projeto subir e mostra as camadas da app antes de qualquer mudança. |
| [`02-fluxo-principal-ponta-a-ponta.md`](02-fluxo-principal-ponta-a-ponta.md) | Leitura + prática guiada | Percorre um ciclo completo de trabalho com as skills, da ideia à entrega. |
| [`03-evoluindo-a-app-exercicios.md`](03-evoluindo-a-app-exercicios.md) | Prática | Três missões para aplicar o método sobre a Plataforma de Eventos e Ingressos. |
| [`04-catalogo-completo-todas-as-skills.md`](04-catalogo-completo-todas-as-skills.md) | Referência | Cataloga as 40 skills com descrição e prompts de exemplo. |

A ordem recomendada é a da tabela. O capítulo 01 depende deste mapa. O capítulo 02 depende da app funcionando. O capítulo 03 depende do fluxo do capítulo 02. O capítulo 04 você consulta quando precisar, sem precisar ler de ponta a ponta.

A distinção entre leitura e prática não é formalidade. Nos capítulos de leitura, o objetivo é reconhecer estrutura: você pode ler sem abrir o editor. Nos capítulos de prática, o objetivo é produzir artefatos: spec, tickets, código e testes. Pular a leitura para chegar antes à prática costuma custar mais tempo, porque você passa a decidir onde escrever enquanto escreve.

Se quiser apenas usar as skills no seu trabalho diário, pare após este capítulo e vá direto para a seção 7. O roteiro de app existe para quem quer treinar, não é pré-requisito para adotar o método.

---

## 7. Dois caminhos de uso

Há duas formas legítimas de aproveitar este monorepo. Elas têm destinos diferentes e não se confundem.

### Caminho A — usar as skills no seu próprio projeto

Você já tem um codebase e quer aplicar o método nele.

Copie apenas:

- `mattpocock-skills-ptbr/` — as 40 skills traduzidas.
- A configuração de descoberta de skills do seu agente — por exemplo, no OpenCode, faça `.opencode/skills` apontar para essa pasta ou coloque as skills nesse diretório.

Não copie `app/`. A aplicação de eventos é o laboratório deste tutorial; ela não faz parte do pacote de skills e não tem valor no seu projeto. Não copie `tutorial/`, `docs/`, `.tmp-mattpocock-skills/` nem `.tmp-inventory.json` — o primeiro é o roteiro, os outros são artefatos temporários.

Depois de copiar, confira o que o agente enxerga com o comando da seção 4, adaptando o diretório para o seu projeto. Se uma skill não aparecer, o problema é quase sempre caminho de descoberta ou ID duplicado, não conteúdo da tradução.

Vale repetir o motivo da restrição. As skills são independentes de Java, de Spring e deste domínio. Elas falam sobre especificar, testar, revisar, escrever e entregar. Levar a app junto só adicionaria código que o seu projeto não usa e daria a impressão errada de que o método depende dessa tecnologia.

### Caminho B — usar este monorepo como laboratório

Você quer aprender o método com um projeto controlado.

Use a raiz inteira:

1. Leia este capítulo e o capítulo 01.
2. Suba a app com `.\gradlew.bat bootRun` e rode os testes com `.\gradlew.bat test`.
3. Execute o fluxo do capítulo 02 sobre uma mudança pequena.
4. Faça as três missões do capítulo 03.
5. Registre specs, tickets e decisões em `docs/` à medida que o fluxo principal pedir.

A vantagem é o ciclo curto: você vê o efeito de cada skill em código que cabe na cabeça. A desvantagem é só o tempo gasto subindo a app, que o capítulo 01 resolve.

| Critério | Caminho A | Caminho B |
| --- | --- | --- |
| Objetivo | Aplicar o método no seu código. | Aprender o método antes de aplicar. |
| O que levar | `mattpocock-skills-ptbr/` e configuração do agente. | Raiz completa do monorepo. |
| Papel da app | Nenhum; não copiar. | Campo de prova das missões. |
| Onde registrar artefatos | No seu repositório. | Em `docs/` deste monorepo. |
| Pré-requisito | Um agente que descubra skills de projeto. | Terminal, JDK 25 e o wrapper do Gradle. |

Os dois caminhos convergem no ponto que importa: você passa a tratar o processo como algo explícito, com artefatos verificáveis, em vez de uma sequência de passos na cabeça.

---

## 8. Convenções do repositório

Seguem algumas convenções para você não precisar decidir o que já foi decidido.

- **PT-BR na prosa e nas descrições.** Texto corrido, títulos e o campo `description` do frontmatter são em português do Brasil. É o que permite ao agente decidir quando carregar uma skill.
- **Nomes de pasta e skill em inglês.** Use `kebab-case`: `to-spec`, `implement-spec`, `codebase-design`. O nome da pasta é o ID da skill; mudá-lo muda o identificador.
- **Código e comandos intactos.** Não traduza identificadores, palavras-chave, nomes de propriedades, flags de CLI nem caminhos. `spring.threads.virtual.enabled` continua assim. `.\gradlew.bat test` continua assim.
- **Chaves de configuração são código.** `disable-model-invocation`, `name` e `description` no frontmatter mantêm o nome original, mesmo com a descrição em PT-BR.
- **`docs/` é o destino dos artefatos de processo.** As pastas `docs/specs/`, `docs/tickets/` e `docs/decisions/` existem e já contêm o spec, os quatro tickets e a decisão da reserva temporária. Elas são o lugar para specs, tickets e decisões produzidos pelas skills. Não crie uma estrutura paralela.
- **Temporários ficam fora da entrega.** `.tmp-mattpocock-skills/` e `.tmp-inventory.json` são ignorados pelo `.gitignore`. Trate-os como histórico da preparação, não como fonte a editar.
- **A junção é infraestrutura.** `.opencode/skills` existe para o agente descobrir as skills. Conteúdo novo entra sempre em `mattpocock-skills-ptbr/`.

### Antes de editar uma tradução

Use esta checagem curta:

1. O texto está em PT-BR e o título da skill permanece legível como instrução?
2. O frontmatter manteve `name`, `description` e, quando aplicável, `disable-model-invocation`?
3. Os nomes de arquivos auxiliares citados no corpo continuam batendo com os arquivos da pasta?
4. Você editou em `mattpocock-skills-ptbr/` e não em uma cópia?

Os quatro itens existem porque os erros mais comuns em tradução não são de língua. São de referência quebrada: um `tests.md` renomeado, uma chave de frontmatter perdida, uma edição feita em outro caminho.

### Antes de passar para o capítulo 01

Você deve conseguir responder sim a estas três perguntas:

1. Sei dizer, em uma frase, o papel de `mattpocock-skills-ptbr/`, `app/` e `tutorial/`?
2. Sei por que editar uma skill em `mattpocock-skills-ptbr/` muda o que o agente carrega?
3. Sei qual parte do monorepo levo para outro projeto e qual fica aqui?

Se alguma resposta ficou incerta, releia a seção correspondente. O próximo capítulo presume essas três respostas.
