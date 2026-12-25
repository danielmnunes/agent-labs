---
name: git-guardrails-claude-code
description: Configure hooks do Claude Code para bloquear comandos git perigosos (push, reset --hard, clean, branch -D, etc.) antes que executem. Use quando o usuário quiser impedir operações git destrutivas, adicionar hooks de segurança do git, ou bloquear git push/reset no Claude Code.
---

# Configurar Git Guardrails

Configura um hook PreToolUse que intercepta e bloqueia comandos git perigosos antes que Claude os execute.

## O que é bloqueado

- `git push` (todas as variantes, incluindo `--force`)
- `git reset --hard`
- `git clean -f` / `git clean -fd`
- `git branch -D`
- `git checkout .` / `git restore .`

Quando bloqueado, Claude vê uma mensagem dizendo que não tem autoridade para acessar esses comandos.

## Passos

### 1. Pergunte o escopo

Pergunte ao usuário: instalar para **este projeto apenas** (`.claude/settings.json`) ou **todos os projetos** (`~/.claude/settings.json`)?

### 2. Copie o script do hook

O script incluído está em: [scripts/block-dangerous-git.sh](scripts/block-dangerous-git.sh)

Copie para o local de destino conforme o escopo:

- **Projeto**: `.claude/hooks/block-dangerous-git.sh`
- **Global**: `~/.claude/hooks/block-dangerous-git.sh`

Torne-o executável com `chmod +x`.

### 3. Adicione o hook às configurações

Adicione ao arquivo de configurações apropriado:

**Projeto** (`.claude/settings.json`):

```json
{
  "hooks": {
    "PreToolUse": [
      {
        "matcher": "Bash",
        "hooks": [
          {
            "type": "command",
            "command": "\"$CLAUDE_PROJECT_DIR\"/.claude/hooks/block-dangerous-git.sh"
          }
        ]
      }
    ]
  }
}
```

**Global** (`~/.claude/settings.json`):

```json
{
  "hooks": {
    "PreToolUse": [
      {
        "matcher": "Bash",
        "hooks": [
          {
            "type": "command",
            "command": "~/.claude/hooks/block-dangerous-git.sh"
          }
        ]
      }
    ]
  }
}
```

Se o arquivo de configurações já existir, faça o merge do hook no array `hooks.PreToolUse` existente. Não sobrescreva outras configurações.

### 4. Pergunte sobre customização

Pergunte se o usuário quer adicionar ou remover padrões da lista de bloqueados. Edite o script copiado conforme.

### 5. Verifique

Rode um teste rápido:

```bash
echo '{"tool_input":{"command":"git push origin main"}}' | <path-to-script>
```

Deve sair com código 2 e imprimir uma mensagem BLOCKED no stderr.
