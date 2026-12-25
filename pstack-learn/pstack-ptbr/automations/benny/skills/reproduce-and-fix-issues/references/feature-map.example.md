# Exemplo de mapa de funcionalidades

Mapeie toda funcionalidade voltada ao usuário que o Benny possa reproduzir. Leia a seção relevante antes de operar o app. Mantenha o mapa no ponto de vista do usuário. Descubra os detalhes internos e os caminhos de código em tempo de execução em vez de congelá-los aqui.

Copie este arquivo para fora de `.cursor/automations/benny/`, por exemplo para `.cursor/benny/feature-map.md`, e defina `control.feature_map_path` com o caminho da cópia. Atualizações do pacote não podem sobrescrevê-la.

## Template por funcionalidade

### `<feature name>`

`<propósito visível ao usuário em uma linha>`

#### Como o usuário chega lá

- Caminho por cliques: `<screen> -> <menu, tab, or panel> -> <control>`
- Atalho de teclado: `<shortcut or none>`

#### Como o adaptador de controle a opera

- `<adapter action>` com `<inputs>` deve `<visible result>`.
- Redefinição: `<como o adaptador volta a um estado novo>`.

#### Seletores estáveis

- `<role and accessible name>`
- `<ARIA relationship>`
- `<data-component or purpose-named data attribute>`

Nunca use classes CSS ou StyleX geradas, hashes dinâmicos, índices de filhos nem posição frágil no DOM.

#### Estados a exercitar

- Default, hover, focus-visible, active, disabled
- Loading, empty, error
- Selected, open, expanded
- `<variantes relevantes específicas da funcionalidade>`

Marque os estados que não se aplicam.

#### Precondições e setup

- Autenticação: `<account state>`
- Dados: `<fixture>`
- Permissões: `<role>`
- Flags: `<flag or none>`
- Serviços: `<required availability>`

#### Evidência e conferência

- Screenshot: `<identidade do app, funcionalidade e estado discriminante>`
- Vídeo: `<caminho de entrada, interação e estado final>`
- Conferência: `<estado ou valor somente leitura que confirma a UI>`

#### Armadilhas

- `<beco sem saída ou superfície errada conhecidos>`
- `<tradução de ambiente segura>`

## Exemplo fictício

Estas funcionalidades pertencem a um app de tarefas fictício. São exemplos, não funcionalidades exigidas pelo Benny.

### Entrar (Sign in)

Permite ao usuário entrar no app de tarefas.

#### Como o usuário chega lá

- Abrir o app e escolher `Sign in`. Sem atalho.

#### Como o adaptador de controle a opera

- `open_app`, `click Sign in`, `fill credentials` e `click Continue` devem abrir a lista de itens.
- Redefina saindo da conta e limpando a sessão descartável.

#### Seletores estáveis

- Botão `Sign in`, caixas de texto `Email` e `Password`, `data-component="sign-in-form"`

#### Estados a exercitar

- Default, focus-visible, submitting, disabled, loading, error

#### Precondições e setup

- Conta descartável e serviço de autenticação disponível

#### Evidência e conferência

- Grave da página inicial até a lista de itens. Confira o estado da sessão em modo somente leitura.

#### Armadilhas

- Uma página de marketing é a superfície errada. A falta do serviço de autenticação é um bloqueio.

### Lista e detalhe de item

Permite ao usuário navegar pelos itens e abrir um.

#### Como o usuário chega lá

- Abrir a aba `Items` e escolher uma linha.

#### Como o adaptador de controle a opera

- `select_tab Items` e `click <fixture item>` devem abrir o detalhe.
- Redefina fechando o detalhe e limpando a seleção.

#### Seletores estáveis

- Aba e lista chamadas `Items`, linha nomeada pela fixture, `data-component="item-detail"`

#### Estados a exercitar

- Loading, empty, error, selected, open, expanded

#### Precondições e setup

- Itens de fixture nomeados, permissão de leitura, serviço de itens disponível

#### Evidência e conferência

- Mostre a seleção e o título correspondente no detalhe. Confira o ID do item selecionado.

#### Armadilhas

- Resultados de busca podem parecer iguais, mas usam outro caminho.

### Editor de item

Permite ao usuário criar ou editar um item.

#### Como o usuário chega lá

- Escolher `Edit` no detalhe ou `New item` na lista.

#### Como o adaptador de controle a opera

- `click Edit`, `fill <field>` e `click Save` devem atualizar o detalhe.
- Redefina restaurando a fixture.

#### Seletores estáveis

- Botões `Edit`, `New item`, `Save`, formulário `Item editor`, campos ligados a labels

#### Estados a exercitar

- Default, focus-visible, dirty, validating, disabled, saving, error, success

#### Precondições e setup

- Fixture editável, permissão de escrita, serviço de gravação disponível

#### Evidência e conferência

- Mostre a mudança do campo no detalhe atualizado. Confira o valor armazenado do item em modo somente leitura.

#### Armadilhas

- Não injete estado no formulário. Um campo de detalhe somente leitura não é o editor.

### Configurações (Settings)

Permite ao usuário mudar preferências pessoais.

#### Como o usuário chega lá

- Abrir o menu do perfil e escolher `Settings`.

#### Como o adaptador de controle a opera

- `open_menu Profile`, `click Settings` e `toggle <preference>` devem atualizar o controle.
- Redefina restaurando a preferência inicial.

#### Seletores estáveis

- Botão `Profile`, item de menu `Settings`, região `Settings`, atributo de preferência nomeado pelo propósito

#### Estados a exercitar

- Closed, open, selected, focus-visible, disabled, loading, error

#### Precondições e setup

- Conta de teste autenticada, preferências conhecidas, serviço de preferências disponível

#### Evidência e conferência

- Mostre o caminho pelo menu e o estado final do controle. Confira o valor da preferência em modo somente leitura.

#### Armadilhas

- As configurações do sistema operacional são outra superfície.

## Checklist de completude

- Toda funcionalidade reproduzível voltada ao usuário tem uma seção.
- Toda seção nomeia um caminho de usuário, ações do adaptador e a redefinição.
- Os seletores usam roles, nomes, ARIA, marcadores estáveis de componente ou atributos nomeados pelo propósito.
- Nenhum seletor usa classes geradas ou posição no DOM.
- Os estados relevantes de interação, loading, empty, error, selected e expanded estão cobertos.
- Autenticação, fixtures, permissões, flags e serviços estão explícitos.
- Os requisitos de screenshot, vídeo e conferência estão explícitos.
- Superfícies erradas, becos sem saída e traduções de ambiente seguras estão listados.
- Os detalhes de implementação continuam sendo descobertos em tempo de execução.
