---
name: wayfinder
description: Planeje um bloco enorme de trabalho (maior do que uma sessão de agente consegue segurar) como um mapa compartilhado de tickets de decisão no seu issue tracker, e resolva-os um de cada vez até que o caminho até o destino esteja claro.
disable-model-invocation: true
---

Uma ideia solta chegou, grande demais para uma sessão de agente, embrulhada em névoa: o caminho daqui até o **destino** ainda não é visível. Wayfinding é sobre encontrar esse caminho, não correr em direção ao destino. Esta skill traça o caminho como um **mapa compartilhado** no issue tracker do repositório, depois trabalha seus **tickets de decisão** (perguntas cuja resolução é uma decisão, não fatias de uma construção a executar) um de cada vez até a rota ficar clara.

O destino varia por esforço, e nomeá-lo é o primeiro ato do traçado: ele molda cada ticket. Pode ser um spec para entregar e iterar, uma decisão a travar antes do planejamento começar, ou uma mudança feita no lugar, como uma migração de estrutura de dados. O mapa é agnóstico a domínio: trabalho de engenharia, conteúdo de curso, o que couber na forma.

## Planeje, não faça

Wayfinder é **planejamento** por padrão: cada ticket resolve uma decisão, e o mapa termina quando o caminho está claro, sem nada a decidir antes de alguém ir lá e fazer a coisa. O impulso de só fazer o trabalho geralmente é o sinal de que você chegou à borda do mapa e é hora de fazer handoff. Um esforço pode sobrescrever isso nas suas **Notes**, levando execução para dentro do próprio mapa, mas sem isso, produza decisões, não entregáveis.

## Refira pelo nome

Todo mapa e ticket é uma issue, então tem um **nome**: seu título. Em tudo o que o humano lê (narração, o Decisions-so-far do mapa), refira-se a ele por esse nome, nunca por um id, número ou slug solto. Uma parede de `#42, #43, #44` é ilegível; nomes se leem num relance. O id e a URL não somem; um nome envolve seu link, mas eles viajam _dentro_ do nome, nunca no lugar dele.

## O Mapa

O mapa é uma única issue no issue tracker deste repositório, rotulada `wayfinder:map`, o artefato canônico. Seus tickets são issues filhas do mapa.

O mapa é um **índice**, não um armazém. Ele lista as decisões tomadas e aponta para os tickets que guardam seu detalhe; uma decisão vive em exatamente um lugar, seu ticket, então o mapa nunca a repete, apenas a resume em gist e linka.

**Onde o mapa, seus tickets filhos, o bloqueio e as consultas de fronteira vivem fisicamente é específico de cada tracker.** O issue tracker deveria ter sido fornecido a você. Se não foi, diga ao usuário para rodar `/setup-matt-pocock-skills`. Consulte a seção "Operações de wayfinding" do doc do tracker para saber como _este_ repositório os expressa. Se nenhum tracker foi fornecido, use o tracker local em markdown como padrão.

### O corpo do mapa

O mapa inteiro em baixa resolução, carregado uma vez por sessão. Tickets abertos **não** são listados: eles são issues filhas abertas, encontradas por consulta.

```markdown
## Destination

<what reaching the end of this map looks like: the spec, decision, or change this effort is finding its way to. One or two lines; every session orients to it before choosing a ticket.>

## Notes

<domain; skills every session should consult; standing preferences for this effort>

## Decisions so far

<!-- the index: one line per closed ticket, enough to judge relevance, then zoom the link for the detail the ticket holds -->

- [<closed ticket title>](link): <one-line gist of the answer>

## Not yet specified

<!-- see "Fog of war": in-scope fog you can't ticket yet; graduates as the frontier advances -->

## Out of scope

<!-- see "Out of scope": work ruled beyond the destination; closed, never graduates -->
```

### Tickets

Cada ticket é uma **issue filha** do mapa; o id de issue do tracker é sua identidade. Seu corpo é a pergunta, dimensionada para uma sessão de agente de 100K tokens:

```markdown
## Question

<the decision or investigation this ticket resolves>
```

Cada ticket carrega um label `wayfinder:<type>`, um de `research`, `prototype`, `grilling`, `task` (veja [Tipos de ticket](#tipos-de-ticket)). Labels `wayfinder:` são os únicos labels que um mapa e seus tickets carregam, nunca um label de triagem como `ready-for-agent`: eles são decisões, não trabalho de implementação.

Uma sessão **reivindica** um ticket atribuindo-o ao dev que conduz o mapa, **primeiro**, antes de qualquer trabalho, para que sessões concorrentes o pulem. Esse assignee _é_ a reivindicação: um ticket aberto e sem assignee está não reivindicado.

O bloqueio usa a relação de dependência **nativa** do tracker: essencial porque ela renderiza a fronteira _visualmente_ na própria UI do tracker, então o humano vê o que está disponível sem abrir o mapa. Só um tracker sem bloqueio nativo cai em uma convenção de corpo. Um ticket está **desbloqueado** quando todo ticket que o bloqueia está fechado; a **fronteira** são os filhos abertos, desbloqueados e não reivindicados, a borda do conhecido.

A resposta não faz parte do corpo; ela é registrada na resolução (veja [Trabalhe pelo mapa](#trabalhe-pelo-mapa)). Ativos criados ao resolver um ticket são linkados a partir da issue, não colados nela.

## Tipos de ticket

Todo ticket é **HITL** (human in the loop, trabalhado _com_ um humano que fala por si) ou **AFK**, conduzido só pelo agente. Um ticket HITL só se resolve por essa troca ao vivo; o agente nunca ocupa o lado do humano nela (um agente de grilling que responde às próprias perguntas violou isso).

- **Research** (AFK): Ler documentação, APIs de terceiros ou recursos locais como bases de conhecimento para trazer à tona um fato do qual uma decisão depende. Resolvido por um subagente que chama a Skill tool com "research". Ele sempre bloqueia um ticket de grilling em que os achados são discutidos. Use quando conhecimento fora do diretório de trabalho atual for necessário.
- **Prototype** (HITL): Chame a Skill tool com "prototype". Linka o protótipo como ativo. Use quando "como deve parecer" ou "como deve se comportar" é a pergunta-chave.
- **Grilling** (HITL): Conversa. O caso padrão. Sempre chame a Skill tool duas vezes, para "grilling" e "domain-modeling".
- **Task** (HITL ou AFK): Trabalho manual que precisa acontecer antes de uma _decisão_ poder ser tomada: nada a decidir, prototipar ou pesquisar, mas a discussão está bloqueada até isso terminar. Assinar um serviço para que sua API possa ser julgada, provisionar acesso, mover dados para que sua forma possa ser vista. É o único tipo que _faz_ em vez de decidir, e conquista seu lugar destravando uma decisão, não entregando o destino. O agente o conduz sozinho onde puder (AFK); caso contrário, entrega ao humano um checklist preciso (HITL). Resolvido quando o trabalho termina; a resposta registra o que foi feito e quaisquer fatos resultantes (local das credenciais, novas URLs, contagens de linhas) dos quais tickets posteriores dependem.

## Névoa de guerra

O mapa é _deliberadamente_ incompleto: não trace o que você ainda não consegue ver. Além dos tickets vivos jaz a **névoa de guerra**: a visão difusa de decisões e investigações que você percebe que estão vindo mas ainda não consegue fixar, porque dependem de perguntas ainda abertas. Resolver um ticket limpa a névoa à frente dele, graduando o que agora é especificável em novos tickets, um de cada vez, até que o caminho até o destino esteja claro e não restem tickets.

A seção **Not yet specified** do mapa é onde essa visão difusa é registrada: a pergunta suspeita, a área a revisitar depois. É a fronteira ainda não descoberta _em direção_ ao destino: tudo aqui está no escopo, só não está nítido o suficiente para virar ticket. Escreva tão solto ou tão completo quanto a visão permitir; ela serve também de placa para colaboradores lerem para onde o esforço se dirige.

**Névoa ou ticket?** O teste é se você consegue enunciar a pergunta com precisão agora, _não_ se consegue respondê-la agora.

- **Ticket quando** a pergunta já está nítida, mesmo que esteja bloqueada e você ainda não possa agir nela.
- **Not yet specified quando** você ainda não consegue formulá-la tão nítida. Não pré-fatie a névoa em pedaços do tamanho de ticket: ela é mais grossa que um ticket, e um remendo pode se graduar em vários tickets, ou em nenhum, quando a fronteira o alcançar.

**Not yet specified** exclui o que já está decidido (Decisions so far), o que já é ticket vivo, e o que está fora de escopo (a próxima seção).

## Fora de escopo

A névoa só se acumula _em direção_ ao destino. O destino fixa o escopo, então trabalho além dele está **fora de escopo**: não é névoa, e não pertence a **Not yet specified**. Ele ganha sua própria seção **Out of scope** no mapa: trabalho que você conscientemente descartou _deste_ esforço. É o escopo, não a nitidez, que o coloca ali.

Trabalho fora de escopo nunca se gradua (a fronteira para no destino), então ele só retorna se o destino for redesenhado, e aí como um esforço novo, não uma retomada.

Descartar algo como fora de escopo é um ato de escopo, não um passo da rota. Quando um ticket que já existe se revela além do destino (mal escopado no traçado, ou exposto por uma resolução), **feche-o** (um ticket fechado está inequivocamente fora da fronteira) e deixe uma linha na seção **Out of scope**: o gist mais por que está fora de escopo, linkando o ticket fechado. Ele fica fora de **Decisions so far**, que registra a rota realmente percorrida; uma fronteira de escopo não é um passo dela.

## Invocação

Dois modos. De qualquer forma, **nunca resolva mais de um ticket por sessão**, com exceção de tickets de research.

### Traçar o mapa

O usuário invoca com uma ideia solta.

1. **Nomeie o destino.** Chame a Skill tool duas vezes, para "grilling" e "domain-modeling", para fixar aonde este mapa está encontrando caminho: o spec, a decisão ou a mudança. O destino fixa o escopo, então ele é fechado primeiro.
2. **Mapeie a fronteira.** Faça grilling de novo, **em largura** desta vez: abra leque por todo o espaço em vez de fundo em um único fio, trazendo à tona as decisões abertas e os primeiros passos possíveis agora. **Se isso não revelar névoa** (o caminho até o destino já está claro, a jornada inteira pequena o bastante para uma sessão), você não precisa de um mapa. Pare e pergunte ao usuário como ele quer prosseguir.
3. **Crie o mapa** (label `wayfinder:map`): Destination e Notes preenchidos, Decisions-so-far vazio, a névoa esboçada em **Not yet specified**.
4. **Crie os tickets que você já consegue especificar** como issues filhas do mapa, depois ligue as arestas de bloqueio em uma **segunda passada** (issues precisam de ids antes de poderem se referenciar). Escreva as referências cruzadas nessa passada também, com ids reais: um placeholder `#<n>` auto-linka para uma issue não relacionada. A ligação os ordena entre a fronteira e os bloqueados; tudo o que você ainda não consegue especificar fica na névoa: a seção **Not yet specified**.
5. **Dispare os subagentes de research.** Para cada ticket `research` que você acabou de criar, suba um subagente com uma janela de contexto nova que chama a Skill tool com "research" para resolvê-lo em paralelo, capturando seus achados em um branch descartável `research/<name>` com um ponteiro de contexto a partir do ticket. Dê push no branch mas não abra PR: ele nunca é mergeado.
6. Pare: traçar é trabalho de uma sessão; ele não resolve nada à mão.

### Trabalhe pelo mapa

O usuário invoca com um mapa (URL ou número). Um ticket é **opcional**: sem um, você escolhe a próxima decisão, não o usuário.

1. Carregue o **mapa**: a visão de baixa resolução, não o corpo de cada ticket.
2. Escolha o ticket. Se o usuário nomeou um, use-o. Caso contrário, pegue o primeiro ticket da fronteira em ordem; se não sobrar nenhum, pergunte ao usuário como transformar **Not yet specified** em tickets: o mapa só está pronto quando essa seção estiver vazia. **Reivindique-o**: atribua-o a você antes de qualquer trabalho.
3. Resolva-o conforme o tipo que seu label `wayfinder:<type>` nomeia (veja [Tipos de ticket](#tipos-de-ticket)). Leia o label, não só o corpo: o corpo nunca declara o tipo. **Aproxime conforme necessário**: busque o corpo completo de qualquer ticket relacionado ou fechado sob demanda; chame a Skill tool para as skills que o bloco `## Notes` nomear. Em dúvida, chame a Skill tool duas vezes, para "grilling" e "domain-modeling".
4. Registre a resolução: publique a resposta como um **comentário de resolução**, **feche** a issue, e **adicione um ponteiro de contexto** sob o título `## Decisions so far` do mapa.
5. Adicione tickets recém-revelados (crie-depois-ligue); gradue qualquer névoa que a resposta tornou especificável, limpando cada remendo graduado de **Not yet specified** para que ele viva só como seu novo ticket. Se a resposta revelar que um ticket (este ou outro) está além do destino, **descarte-o do escopo** em vez de resolvê-lo na rota. Se a decisão invalidar outras partes do mapa, atualize ou apague esses tickets.

O usuário pode rodar tickets desbloqueados em paralelo, então espere que outras sessões estejam editando o tracker ao mesmo tempo.
