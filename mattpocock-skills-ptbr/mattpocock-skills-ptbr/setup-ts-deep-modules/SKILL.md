---
name: setup-ts-deep-modules
description: Conecte o dependency-cruiser a um repositório TypeScript para que cada pacote seja um deep module, com a implementação escondida em subpastas e acessível apenas por seus arquivos entry-point. Invocado pelo usuário.
disable-model-invocation: true
---

# Setup de TS Deep Modules

Faça de cada pacote neste repositório um **deep module**: muito comportamento atrás de uma interface pequena. A superfície pública de um pacote são seus **entry points** (os arquivos na raiz do pacote), e tudo em suas subpastas está escondido. Esta skill instala o [dependency-cruiser](https://github.com/sverweij/dependency-cruiser) e as regras que fazem os entry points serem o único caminho de entrada, depois prova que as regras mordem.

Para o vocabulário (deep module, interface, seam, depth), chame a Skill tool com "codebase-design" e use sua linguagem em toda parte.

## A forma que isto impõe

```
src/packages/
  <name>/
    index.ts        ← an entry point (public). Import this from outside.
    client.ts       ← another entry point. Packages may expose SEVERAL.
    lib/            ← implementation: hidden from outside, free to import each other.
    tests/          ← co-located tests + fixtures (a subfolder, so private).
```

A superfície pública são os **arquivos da raiz** do pacote, não um único `index.ts` designado. Por convenção, a implementação vive em `lib/` e os testes em `tests/`, dando a cada pacote a mesma forma de duas pastas. A regra em si é geral, porém: *qualquer coisa* em *qualquer* subpasta é privada, então você nunca estende a configuração para adicionar uma pasta.

Quatro regras, todas `error`:

1. **Fronteira de entry-point**: código fora de um pacote (código de app ou outro pacote) pode importar apenas os entry points daquele pacote (seus arquivos raiz), nunca qualquer coisa em suas subpastas.
2. **Liberdade intra-pacote**: os arquivos de um pacote importam uns aos outros livremente.
3. **Testes pelos entry points**: arquivos sob `<pkg>/tests/` podem importar os entry points de qualquer pacote e seus próprios fixtures de `tests/`, mas nunca internos de subpasta de nenhum pacote (nem dos seus próprios). Testes de integração entre pacotes são ok; imports profundos (deep imports) não.
4. **Sem ciclos**: nenhuma dependência cíclica.

**Entry points, não um barrel.** Porque a superfície pública é *todo* arquivo da raiz, um pacote pode expor vários entry points pequenos (`index.ts`, `client.ts`, `server.ts`) em vez de afunilar tudo por um único `index.ts` gigante. Arquivos barrel que reexportam uma subárvore inteira são desencorajados; mantenha os entry points pequenos e esconda a implementação em subpastas.

Camadas (quais pacotes podem depender de quais) são uma preocupação *diferente* e são deixadas como um stub comentado na configuração para este repositório preencher.

## Passos

### 1. Detecte o ambiente

- **Package manager**: `pnpm-lock.yaml` → pnpm, `yarn.lock` → yarn, `bun.lockb` → bun, senão npm. Use-o para cada comando abaixo (`pnpm`/`yarn`/`npm run`/`bunx`).
- **Raiz de pacotes**: se `src/` existir, use `src/packages`, senão `packages`. Confirme a escolha com o usuário se o repositório já tiver uma convenção óbvia diferente.
- **Configuração existente**: verifique um arquivo `.dependency-cruiser.*`. Se um existir, **não** o sobrescreva: faça merge das quatro regras e das opções nele, e diga ao usuário o que você adicionou.

**Concluído quando:** package manager, raiz de pacotes e status da configuração existente forem todos conhecidos.

### 2. Instale o dependency-cruiser

Instale `dependency-cruiser` como devDependency com o package manager detectado.

**Concluído quando:** `dependency-cruiser` estiver em `devDependencies`.

### 3. Escreva a configuração

Copie [`dependency-cruiser.config.cjs`](./dependency-cruiser.config.cjs) para a raiz do repositório como `.dependency-cruiser.cjs`. Defina `PACKAGES_ROOT` como a raiz detectada no passo 1. As regras são baseadas em profundidade de caminho e agnósticas a extensão, então nada mais precisa de adaptação.

**Concluído quando:** `.dependency-cruiser.cjs` existir com o `PACKAGES_ROOT` correto, e as quatro regras proibidas estiverem presentes.

### 4. Conecte-o às verificações

- Adicione um script `lint:boundaries`: `depcruise <packages-root>` (ou `depcruise src`).
- Incorpore-o ao comando de verificação guarda-chuva do repositório, o que já executa o typecheck (ex.: um script `check` / `ci` / `validate`). **Não** toque no `tsconfig` nem adicione path aliases.
- Se não houver script guarda-chuva, adicione `lint:boundaries` e diga ao usuário para incluí-lo no CI.

**Concluído quando:** `lint:boundaries` existir e executar como parte do mesmo comando que o typecheck.

### 5. Gere o pacote de exemplo (scaffold)

Crie um `<packages-root>/example/` comitado como template para copiar:

- `index.ts` é um entry point. Exporte uma função que delega a um arquivo interno (para que o pacote seja visivelmente *profundo (deep)*, não um pass-through).
- `lib/impl.ts`: um arquivo interno em uma **subpasta**, importado por `index.ts`, não acessível de fora.
- `tests/example.test.ts` importa **apenas** `../index` (um entry point) e assevera contra a função pública.

Diga ao usuário que isto é um template inicial para copiar ou excluir.

**Concluído quando:** o pacote de exemplo existir, expuser seu comportamento por um entry point da raiz, e esconder `impl` em uma subpasta.

### 6. Prove que as regras mordem

Este é o critério de conclusão da skill inteira: uma configuração que não falha em uma violação não vale nada.

1. Execute `lint:boundaries`. Deve **passar** no exemplo limpo.
2. Adicione temporariamente um deep import a `tests/example.test.ts` (ex.: `import { thing } from "../lib/impl"`). Execute `lint:boundaries` de novo; deve **falhar** com `tests-through-entrypoints`.
3. Reverta o deep import. Execute mais uma vez, e deve **passar**.

**Concluído quando:** você observou um passar, depois um falhar no deep import, depois um passar de novo. Se o passo 2 não falhar, as regras não estão conectadas corretamente, então corrija antes de terminar. Se a execução reportar 0 módulos verificados (cruised), o dependency-cruiser não consegue analisar a versão de TypeScript do projeto: `npx depcruise --info` mostra a faixa suportada.

### 7. Documente a convenção

Escreva um `README.md` **na pasta de pacotes** (`<packages-root>/README.md`, ao lado dos pacotes que ele governa) cobrindo: o layout `src/packages/<name>/` (entry points na raiz, `lib/` para implementação, `tests/` para testes), "importe apenas pelos entry points de um pacote (seus arquivos raiz)", e como executar `lint:boundaries`. **Desencoraje arquivos barrel** explicitamente: exponha vários entry points pequenos em vez de reexportar uma subárvore inteira por um único index. Mantenha-o no snippet para copiar mais as quatro regras, um parágrafo cada.

Depois adicione um **ponteiro de contexto** a ele a partir do arquivo de instruções a agentes do repositório (`CLAUDE.md` se presente, senão `AGENTS.md`, criando `AGENTS.md` se nenhum existir). Uma linha é suficiente, ex.: `Packages are deep modules: see [src/packages/README.md](./src/packages/README.md) before adding or importing one.` É isso que faz um agente descobrir a regra de fronteira em vez de tropeçar nela.

**Concluído quando:** `<packages-root>/README.md` existir e desencorajar barrels, e o `CLAUDE.md`/`AGENTS.md` do repositório linkar para ele.

## Notas

- As back-references `$1` da configuração (o matching de grupos do dependency-cruiser) são o que permite a um pacote acessar seus próprios internos enquanto externos não podem. Não as achate em regras separadas por pacote.
- Público vs privado é decidido pela **profundidade**: os arquivos raiz de um pacote são entry points; qualquer coisa em uma subpasta é privada. As subpastas convencionais são `lib/` (implementação) e `tests/`, mas a regra não as codifica rigidamente: qualquer subpasta é privada, então uma nova pasta nunca precisa de mudança de configuração. Adicionar um entry point é apenas adicionar um arquivo raiz (sem barrel).
- Pacotes são **planos (flat)**: um nível de filhos imediatos sob a raiz. Os internos de um pacote podem aninhar tão profundo quanto você quiser; um pacote não pode conter outro pacote.
- Use `.cjs` (não `.js`) para que o `module.exports` da configuração funcione mesmo em repositórios `"type": "module"`.
