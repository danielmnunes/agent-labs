# Issue tracker: Markdown Local

Issues e specs deste repositório vivem como arquivos markdown em `.scratch/`.

## Convenções

- Uma feature por diretório: `.scratch/<feature-slug>/`
- A spec é `.scratch/<feature-slug>/spec.md`
- Issues de implementação são um arquivo por ticket em `.scratch/<feature-slug>/issues/<NN>-<slug>.md`, numerado a partir de `01`, nunca um único arquivo de tickets combinado
- O estado de triage é registrado como uma linha `Status:` perto do topo de cada arquivo de issue (veja `triage-labels.md` para as strings de papel)
- Comentários e histórico da conversa são acrescentados ao fim do arquivo sob um título `## Comments`

## Quando uma skill diz "publicar no issue tracker"

Crie um novo arquivo sob `.scratch/<feature-slug>/` (criando o diretório se necessário).

## Quando uma skill diz "buscar o ticket relevante"

Leia o arquivo no caminho referenciado. Normalmente o usuário passará o caminho ou o número da issue diretamente.

## Operações de wayfinding

Usadas por `/wayfinder`. O **mapa** é um arquivo com um arquivo **filho** por ticket.

- **Mapa**: `.scratch/<effort>/map.md` (o corpo Notes / Decisions-so-far / Fog).
- **Ticket filho**: `.scratch/<effort>/issues/NN-<slug>.md`, numerado a partir de `01`, com a pergunta no corpo. Uma linha `Type:` registra o tipo do ticket (`research`/`prototype`/`grilling`/`task`); uma linha `Status:` registra `claimed`/`resolved`.
- **Bloqueio**: uma linha `Blocked by: NN, NN` perto do topo. Um ticket está desbloqueado quando cada arquivo que ele lista está `resolved`.
- **Fronteira**: varra `.scratch/<effort>/issues/` em busca de arquivos abertos, desbloqueados e não reivindicados; o primeiro por número vence.
- **Reivindicar**: defina `Status: claimed` e salve antes de qualquer trabalho.
- **Resolver**: acrescente a resposta sob um título `## Answer`, defina `Status: resolved`, depois adicione um ponteiro de contexto (gist + link) sob o título `## Decisions so far` em `map.md`.
