---
name: wizard
description: Gere um wizard bash interativo que guia um humano por passos que só ele pode fazer. Use quando provisionar infraestrutura, configurar credenciais ou secrets de CI, percorrer um dashboard de terceiro desconhecido, ou executar uma migração ou cutover pontual. Não invoque isto para passos que o agente pode fazer por conta própria.
---

# Wizard

Um **wizard** é um script bash que guia um humano, passo a passo, por um procedimento manual que é tedioso de fazer à mão e tedioso de reexplicar a uma IA toda vez. Ele abre cada URL, diz exatamente o que clicar e copiar, captura os valores, escreve-os onde pertencem (`.env`, GitHub secrets), confirma em cada estágio e mostra quantos estágios faltam. Ele pode configurar serviços de terceiros, executar uma migração pontual ou mover o projeto de um estado para outro.

A UX agradável já é resolvida por [template.sh](template.sh): progresso estágio por estágio, portões de confirmação, abertura de URL multiplataforma (incluindo WSL), entrada oculta de secrets, upserts idempotentes em `.env`, escritas com `gh secret`/`gh variable` e um resumo final. **Seu trabalho é apenas delimitar o procedimento e escrever seus estágios.** A biblioteca acima do marcador `STAGES` é idêntica em todo wizard; essa consistência é o ponto: nunca a edite à mão.

Um wizard é efêmero por padrão: construído para uma única execução, salvo em um caminho temporário ou em `scripts/`, excluído quando o trabalho termina. Faça commit dele apenas quando o usuário quiser um caminho de setup repetível que deva viver no repositório.

## Processo

### 1. Delimite o procedimento

Descubra cada passo manual que o humano precisa dar e cada valor que é capturado ao longo do caminho. Leia o repositório primeiro, não pergunte a frio:

- Para setup: `.env`, `.env.example`, `.env.*`, `README`, `docker-compose*`, configuração do framework e `.github/workflows/*` (cada referência `secrets.*` / `vars.*` é um valor que o wizard deve produzir).
- Para uma migração ou transição: o estado atual, o estado alvo e as ações irreversíveis entre eles.

Depois mostre ao usuário a lista ordenada de estágios e os valores que cada um produz, e confirme: ele pode adicionar, remover ou reordenar.

**Concluído quando:** cada estágio estiver nomeado em ordem, e para cada valor capturado você souber (a) onde o humano o obtém, (b) onde ele é escrito (`.env`, um GitHub secret, ambos ou nenhum lugar; alguns estágios são ações puras), e (c) se é secreto (entrada oculta) ou público.

### 2. Mapeie a jornada de cada estágio

Para cada estágio, escreva o caminho preciso que um humano percorre: qual URL abrir, o que fazer ali, onde um valor é mostrado, qual variável ele preenche: ex.: "Dashboard → Developers → API keys → Reveal test key → copy". Onde você na verdade não conhece a UI atual ou o comando exato, diga isso e pergunte ao usuário ou verifique a documentação: nunca invente passos que podem não existir.

**Concluído quando:** cada estágio rastrear instruções concretas que um estranho poderia seguir.

### 3. Escreva o wizard

Copie `template.sh` para o caminho de destino. Substitua o estágio de exemplo por um `stage` por passo, em ordem de dependência. Use os helpers da biblioteca: `stage`, `say`/`step`, `open_url`, `ask`/`ask_secret`, `write_env`, `set_secret`/`set_var`, `pause`/`confirm`. Defina `TOTAL_STAGES` como o número de estágios que você escreveu.

Mantenha o padrão que o template estabelece: abra a URL antes de pedir seu valor, use `ask_secret` para qualquer coisa secreta, `write_env` em cada valor persistido, `set_secret` apenas nos valores de que o CI realmente precisa, e `confirm` antes de qualquer ação irreversível. Cada `stage` limpa a tela para que apenas o passo atual fique visível: mantenha um estágio a uma tarefa focada para que nada de que o humano precisa role para fora da vista. Não toque na biblioteca acima do marcador.

### 4. Verifique e entregue

- `bash -n <script>`; execute `shellcheck` se disponível.
- `chmod +x <script>`.
- Não o execute de ponta a ponta você mesmo: ele abre navegadores e bloqueia aguardando entrada humana. Rastreie-o estaticamente: cada valor do passo 1 é capturado e vai para onde o passo 1 disse, e cada nome de `set_secret` corresponde exatamente a uma referência `secrets.*` no CI.
- Diga ao usuário como executá-lo. Se for um caminho de setup repetível, faça commit dele e vincule-o a partir do README para que a próxima pessoa execute o script em vez de perguntar a uma IA.
