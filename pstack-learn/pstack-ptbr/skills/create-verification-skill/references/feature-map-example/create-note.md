# Criar uma nota

Criar nota deixa o usuário salvar uma nota com título pelo browser ou pela CLI, cancelar um rascunho inacabado e confirmar a nota salva a partir de uma segunda visão voltada ao usuário.

## Sub-features

- `create-open` abre um editor em branco a partir de cada ponto de entrada do browser.
- `create-save` persiste um título e um corpo.
- `create-cancel` descarta um rascunho inacabado do browser.
- `create-cli` cria a mesma forma de nota a partir do terminal.

## How to get to it (user POV)

- Escolha o botão `New note` na toolbar do browser.
- Pressione `n` no browser enquanto o foco está fora de um campo editável.
- Rode `notes create --title <title> --body <body>` num terminal.

## Driving it with control-notes

Preconditions:

- O Notes está saudável em `http://127.0.0.1:4173`.
- Nenhuma nota se intitula `Release checklist`.
- `control-notes doctor` reporta a URL e o diretório de dados descartável esperados.

- **Abrir o editor.** Escolha `New note`. Rode `control-notes browser click --role button --name "New note"`. Aparece um formulário chamado `Note editor` com foco na caixa de texto `Title`.
- **Informar o conteúdo.** Digite o título e o corpo. Rode `control-notes browser fill --role textbox --name "Title" --value "Release checklist"` e `control-notes browser fill --role textbox --name "Body" --value "Tag and publish"`. O botão `Save note` fica habilitado.
- **Salvar a nota.** Escolha `Save note`. Rode `control-notes browser click --role button --name "Save note"`. Aparece um status chamado `Note saved` e o cabeçalho lê `Release checklist`.
- **Confirmar a persistência.** Volte à lista de notas e reabra a nota. Rode `control-notes browser click --role link --name "All notes"` e `control-notes browser click --role link --name "Release checklist"`. O editor mostra os dois valores salvos.
- **Cancelar o rascunho.** Abra uma nota nova, informe `Discard me` e escolha `Cancel`. Rode `control-notes browser click --role button --name "New note"`, `control-notes browser fill --role textbox --name "Title" --value "Discard me"` e `control-notes browser click --role button --name "Cancel"`. A lista de notas volta e não tem link `Discard me`.
- **Entrada pela CLI.** Crie uma segunda nota. Rode `control-notes cli -- notes create --title "CLI note" --body "Created from terminal" --format json`. O código de saída é `0` e o stdout contém o ID e o título da nota nova.
- **Prova.** Reabra as duas notas salvas a partir de `All notes`. Rode `control-notes browser snapshot --aria --path artifacts/create-note/list.aria.txt` e `control-notes browser screenshot --path artifacts/create-note/list.png`. Os artefatos mostram `Release checklist` e `CLI note`.

## Gotchas

- Pressionar `n` enquanto uma caixa de texto tem foco digita o caractere em vez de abrir um editor novo.
- Títulos são aparados ao salvar. Afirme o título renderizado, não o valor do input do rascunho.
- Um status de salvamento sozinho não basta como prova. Reabra a nota a partir da lista.
- Remova `Release checklist` e `CLI note` na limpeza da fixture, mas conserve os artefatos de prova delas.
