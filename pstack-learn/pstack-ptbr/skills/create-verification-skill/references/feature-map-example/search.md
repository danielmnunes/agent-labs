# Buscar notas

A busca deixa o usuário achar notas por título ou texto do corpo, inspecionar uma nota correspondente e distinguir nenhuma correspondência de uma busca indisponível.

## Sub-features

- `search-open` abre a busca a partir de cada ponto de entrada do browser suportado.
- `search-match` devolve correspondências de título e de corpo sem mudar os dados da nota.
- `search-open-result` abre um resultado no editor de nota.
- `search-empty` mostra um estado vazio completo para uma consulta sem correspondências.
- `search-clear` remove a consulta e restaura a visão de notas recentes.
- `search-cli` devolve as mesmas notas correspondentes a partir do terminal.

## How to get to it (user POV)

- Escolha o botão `Search` na toolbar do browser.
- Pressione `/` no browser enquanto o foco está fora de um campo editável.
- Rode `notes search <query>` num terminal.

## Driving it with control-notes

Preconditions:

- O Notes está saudável em `http://127.0.0.1:4173`.
- O diretório de dados descartável contém `Quarterly plan` com texto de corpo `Draft budget`.
- `control-notes doctor` reporta a URL e o diretório de dados esperados.

- **Entrada pela toolbar.** Escolha o botão `Search`. Rode `control-notes browser click --role button --name "Search"`. Aparece um diálogo chamado `Search notes` com foco na searchbox dele.
- **Entrada pelo teclado.** Feche o diálogo, foque a página e pressione `/`. Rode `control-notes browser press --key "/"`. O mesmo diálogo aparece e a página não insere uma barra.
- **Correspondência de título.** Digite `quarterly`. Rode `control-notes browser fill --role searchbox --name "Search notes" --value "quarterly"`. A lista `Search results` contém `Quarterly plan` e não contém `Grocery list`.
- **Correspondência de corpo.** Substitua a consulta por `budget`. Rode `control-notes browser fill --role searchbox --name "Search notes" --value "budget"`. O resultado `Quarterly plan` continua visível com um trecho de correspondência no corpo.
- **Abrir o resultado.** Escolha `Quarterly plan`. Rode `control-notes browser click --role link --name "Quarterly plan"`. O diálogo fecha e o cabeçalho do editor lê `Quarterly plan`.
- **Estado vazio.** Reabra a busca e informe `volcano`. Rode `control-notes browser fill --role searchbox --name "Search notes" --value "volcano"`. Aparece um status chamado `No matching notes` depois que a busca termina.
- **Limpar a consulta.** Escolha `Clear search`. Rode `control-notes browser click --role button --name "Clear search"`. A searchbox fica vazia e a região `Recent notes` substitui a lista de resultados.
- **Correspondência pela CLI.** Busque a partir do terminal. Rode `control-notes cli -- notes search "quarterly" --format json`. O código de saída é `0` e o stdout contém um objeto cujo título é `Quarterly plan`.
- **Ausência pela CLI.** Busque um valor ausente. Rode `control-notes cli -- notes search "volcano" --format json`. O código de saída é `0` e o stdout é `[]`.
- **Prova.** Capture o estado de resultado preenchido. Rode `control-notes browser snapshot --aria --path artifacts/search/results.aria.txt` e `control-notes browser screenshot --path artifacts/search/results.png`. Os dois artefatos identificam Notes, a consulta e `Quarterly plan`.

## Gotchas

- Pressionar `/` enquanto o editor ou a searchbox tem foco insere texto em vez de abrir a busca.
- Os resultados atualizam depois de um debounce curto. Espere a lista de resultados ou o status vazio, não um sleep fixo.
- Notas arquivadas ficam de fora a menos que o usuário habilite `Include archived`.
- A CLI usa por padrão saída legível por pessoa. Use `--format json` para afirmações estáveis.
- Abrir um resultado muda o estado do browser. Reabra a busca antes de provar outra consulta.
