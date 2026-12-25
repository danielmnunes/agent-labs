---
name: setup-pre-commit
description: Configure hooks pre-commit do Husky com lint-staged (Prettier), type checking e testes no repositório atual. Use quando o usuário quiser adicionar hooks pre-commit, configurar o Husky, configurar o lint-staged ou adicionar formatação/typechecking/testes em tempo de commit.
---

# Configurar Hooks Pre-Commit

## O que isso configura

- Hook pre-commit do **Husky**
- **lint-staged** executando o Prettier em todos os arquivos staged
- Configuração do **Prettier** (se ausente)
- Scripts de **typecheck** e **test** no hook pre-commit

## Passos

### 1. Detecte o package manager

Verifique `package-lock.json` (npm), `pnpm-lock.yaml` (pnpm), `yarn.lock` (yarn), `bun.lockb` (bun). Use o que estiver presente. Padrão para npm se não estiver claro.

### 2. Instale as dependências

Instale como devDependencies:

```
husky lint-staged prettier
```

### 3. Inicialize o Husky

```bash
npx husky init
```

Isso cria o diretório `.husky/` e adiciona `prepare: "husky"` ao package.json.

### 4. Crie `.husky/pre-commit`

Escreva este arquivo (sem shebang necessário para Husky v9+):

```
npx lint-staged
npm run typecheck
npm run test
```

**Adapte**: Substitua `npm` pelo package manager detectado. Se o repositório não tiver script `typecheck` ou `test` no package.json, omita essas linhas e avise o usuário.

### 5. Crie `.lintstagedrc`

```json
{
  "*": "prettier --ignore-unknown --write"
}
```

### 6. Crie `.prettierrc` (se ausente)

Crie apenas se nenhuma configuração do Prettier existir. Use estes padrões:

```json
{
  "useTabs": false,
  "tabWidth": 2,
  "printWidth": 80,
  "singleQuote": false,
  "trailingComma": "es5",
  "semi": true,
  "arrowParens": "always"
}
```

### 7. Verifique

- [ ] `.husky/pre-commit` existe e é executável
- [ ] `.lintstagedrc` existe
- [ ] O script `prepare` no package.json é `"husky"`
- [ ] A configuração do `prettier` existe
- [ ] Execute `npx lint-staged` para verificar que funciona

### 8. Faça commit

Faça stage de todos os arquivos alterados/criados e faça commit com a mensagem: `Add pre-commit hooks (husky + lint-staged + prettier)`

Isso passará pelos novos hooks pre-commit: um bom teste de fumaça de que tudo funciona.

## Notas

- O Husky v9+ não precisa de shebangs em arquivos de hook
- `prettier --ignore-unknown` pula arquivos que o Prettier não consegue analisar (imagens, etc.)
- O pre-commit executa primeiro o lint-staged (rápido, apenas staged), depois o typecheck completo e os testes
