---
name: to-tickets
description: "Transforme um plano, spec ou a conversa atual em um conjunto de tickets tracer-bullet, cada um declarando suas arestas bloqueadoras, publicados no tracker configurado (arestas como texto em um arquivo por ticket localmente, ou links de bloqueio nativos em um tracker real)."
disable-model-invocation: true
---

# To Tickets

Transforme um plano, spec ou conversa em um conjunto de **tickets**: fatias verticais tracer-bullet, cada uma declarando os tickets que a **bloqueiam**.

O issue tracker e o vocabulário de labels de triagem devem ter sido fornecidos a você. Se não tiverem sido, diga ao usuário para rodar `/setup-matt-pocock-skills`.

## Processo

### 1. Reunir contexto

Trabalhe a partir do que já estiver no contexto da conversa. Se o usuário passar uma referência (um caminho de spec, número de issue ou URL) como argumento, busque-a e leia o corpo completo e os comentários.

### 2. Explorar a codebase (opcional)

Se você ainda não explorou a codebase, faça-o para entender o estado atual do código. Os títulos e descrições dos tickets devem usar o vocabulário do glossário de domínio do projeto e respeitar as ADRs na área que você está tocando.

Procure oportunidades de prefatorar o código para facilitar a implementação. "Faça a mudança fácil primeiro, depois faça a mudança fácil."

### 3. Esboçar fatias verticais

Divida o trabalho em tickets **tracer bullet**.

<vertical-slice-rules>

- Cada fatia corta um caminho estreito, porém COMPLETO, através de todas as camadas (schema, API, UI, testes): vertical, NÃO uma fatia horizontal de uma única camada
- Uma fatia concluída é demonstrável ou verificável por si só
- Cada fatia tem o tamanho adequado para caber em uma única janela de contexto limpa
- Qualquer prefatoração deve ser feita primeiro

</vertical-slice-rules>

Dê a cada ticket suas **arestas bloqueadoras**: os outros tickets que precisam ser concluídos antes que ele possa começar. Um ticket sem bloqueadores pode começar imediatamente.

**Refactors amplos são a exceção ao fatiamento vertical.** Um **refactor amplo** é uma mudança mecânica única (renomear uma coluna, retipar um símbolo compartilhado) cujo **blast radius** se espalha por toda a codebase, de modo que uma única edição quebra milhares de call sites de uma vez e nenhuma fatia vertical consegue chegar verde. Não force isso em um tracer bullet; sequencie como **expand–contract**. Primeiro expanda: adicione a nova forma ao lado da antiga para que nada quebre. Em seguida migre os call sites em lotes dimensionados pelo blast radius (por pacote, por diretório), cada lote com seu próprio ticket bloqueado pelo expand, mantendo o CI verde de lote para lote porque a forma antiga ainda existe. Por fim, contraia: exclua a forma antiga quando não restar nenhum chamador, em um ticket bloqueado por todos os lotes de migração. Quando nem os lotes conseguem ficar verdes sozinhos, mantenha a sequência, mas faça-os compartilhar uma branch de integração que todos bloqueiam um ticket final de integrar-e-verificar; o verde é prometido apenas nele.

### 4. Questionar o usuário

Apresente a divisão proposta como uma lista numerada. Para cada ticket, mostre:

- **Título**: nome curto e descritivo
- **Blocked by**: quais outros tickets (se houver) precisam ser concluídos primeiro
- **O que entrega**: o comportamento end-to-end que este ticket faz funcionar

Pergunte ao usuário:

- A granularidade parece certa? (muito grossa / muito fina)
- As arestas bloqueadoras estão corretas: cada ticket depende apenas de tickets que realmente o condicionam?
- Alguns tickets deveriam ser mesclados ou divididos ainda mais?

Itere até que o usuário aprove a divisão.

### 5. Publicar os tickets no tracker configurado

Publique os tickets aprovados. **Como** fazer depende do tracker que `/setup-matt-pocock-skills` configurou; os tickets são os mesmos de qualquer forma, muda apenas a forma das arestas bloqueadoras:

- **Arquivos locais** → escreva um arquivo por ticket em `.scratch/<feature-slug>/issues/<NN>-<slug>.md`, numerados a partir de `01` em ordem de dependência (bloqueadores primeiro). O campo "Blocked by" de cada arquivo lista os números/títulos dos quais ele depende. Use o template por ticket abaixo: um ticket por arquivo, nunca um único arquivo combinado.
- **Um issue tracker real (GitHub, Linear, …)** → publique uma issue por ticket em ordem de dependência (bloqueadores primeiro) para que as arestas bloqueadoras de cada ticket possam referenciar identificadores reais. Use a relação de bloqueio nativa da plataforma quando ela existir; caso contrário, defina o "Blocked by" de cada ticket com as issues bloqueadoras. Se a origem foi uma issue existente, faça de cada ticket uma sub-issue dela (operação descrita no doc do tracker). Aplique a label de triagem `ready-for-agent` salvo instrução contrária; os tickets são, por construção, prontos para um agente pegar.

Trabalhe a **fronteira**: todo ticket cujos bloqueadores estejam concluídos. Para uma cadeia puramente linear, isso significa de cima para baixo.

NÃO feche nem modifique nenhuma issue pai.

<local-ticket-template>

# <NN>: <Título do ticket>

**O que construir:** o comportamento end-to-end que este ticket faz funcionar, da perspectiva do usuário, não uma lista de implementação camada por camada.

**Blocked by:** os números/títulos dos tickets que condicionam este, ou "None (can start immediately)".

**Status:** ready-for-agent

- [ ] Critério de aceitação 1
- [ ] Critério de aceitação 2

</local-ticket-template>

<issue-template>

## Pai (opcional)

O título da issue pai seguido da referência dela no tracker.

## O que construir

O comportamento end-to-end que este ticket faz funcionar, da perspectiva do usuário, não uma implementação camada por camada.

## Critérios de aceitação

- [ ] Critério 1
- [ ] Critério 2

## Blocked by

- Uma referência a cada ticket bloqueador, ou "None (can start immediately)". Omita esta seção quando os bloqueadores tiverem sido definidos como arestas nativas.

</issue-template>

Em qualquer um dos formatos, evite caminhos de arquivo específicos ou trechos de código: eles ficam desatualizados rápido. Exceção: se um prototype produziu um trecho que codifica uma decisão com mais precisão do que a prosa conseguiria (máquina de estados, reducer, schema, formato de tipo), inclua-o e observe brevemente que veio de um prototype. Corte para as partes ricas em decisão, não uma demo funcional, apenas os pontos importantes.
