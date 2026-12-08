# Prompts que valem copiar

Troque pelos caminhos, skills e checagens de pronto reais. Redação informal funciona.

## Entender

- `/poteto-mode leia <thread>. reafirme o problema de fundo com suas palavras, em português claro.`
- `/in-your-own-words <pedido longo ou bagunçado>`
- `/sharpen <o prompt que você está prestes a enviar>`
- `/reframe <o que você está construindo, com suas palavras>`
- `/poteto-mode investigue por que <sintoma>. me dê o que sabemos, que dados você usou, e suas melhores hipóteses. não mude código ainda.`
- `use /how para entender <subsistema>. depois use /why para descobrir por que quebrou recentemente.`
- `/recall meu trabalho em <tópico> da semana passada, depois leia <issue>.`
- `/teach me por que você implementou deste jeito e não <outro jeito>. o que você trocou?`
- `/poteto-mode take over this branch. leia o log de decisão, ache o que está pronto, e continue. não refaça trabalho terminado.`

## Construir

- Bug: `/poteto-mode <sintoma>. reproduza primeiro, depois corrija e verifique.`
- Bug num app: `/poteto-mode reproduza isto com /verify-<app>. se reproduzir em main, corrija e me mostre um vídeo como prova.`
- Bug com teste barato: `/poteto-mode reproduza <bug> primeiro. se houver um caminho de teste barato, faça /tdd. depois corrija e rode de novo.`
- Funcionalidade: `/poteto-mode acrescente <comportamento>. <saída atual> continua idêntica byte a byte. verifique os dois.`
- Refactor: `/poteto-mode mova <código> para um módulo, zero mudança de comportamento. registre a saída atual primeiro e prove que não mudou depois.`
- Performance: `/poteto-mode <operação> leva <tempo> em <fixture>. rastreie, corrija a causa medida, me mostre antes e depois.`

## Desenhar e planejar

- `/poteto-mode prototipe algumas opções para <funcionalidade>. tire screenshots ou vídeos para eu comparar.`
- `/poteto-mode precisamos de <funcionalidade>. /architect primeiro, e responda perguntas em aberto com protótipos. deixe eu revisar antes de seguir.`
- `/poteto-mode escreva um tutorial de como eu usaria <pacote novo> primeiro. depois /teach me por que ele ganha do atual.`
- `peça a /arena uma segunda opinião nesta thread e na nossa abordagem.`
- `/poteto-mode transforme este desenho num plano. PRs pequenos e verificáveis, cada um com os próprios passos de verificação.`
- `/poteto-mode planeje a migração de <biblioteca> para <alvo>. PRs pequenos e verificáveis. o resultado precisa casar com o original exatamente, bugs inclusos.`

## Revisar e entregar

- `/interrogate a branch inteira, com ceticismo. não mude nada ainda. sem nitpick a menos que seja um bug real ou uma regressão.` Leia a lista Descartados também.
- `/no-prose <dir ou repo>` audita markdown voltado a agentes, codifica regras imponíveis em código e lints, e poda o resto por ablação cega.
- `/create-formal-verification-skill prove que <propriedade> vale em <módulo>, mesmo quando <passos> se intercalam ou tentam de novo.` Depois de merges ou refactors nesse código: `/maintain-formal-verification-skill`.
- `/swarm cheque todo pacote sob <dir> contra o script de checagem dele. um worker por pacote. um relatório.`
- `/poteto-mode abra o pr. commits pequenos e ordenados, evidência na descrição.`
- `/poteto-mode babysit this pr. deixe verde.` Só status: `/poteto-mode check on pr <número>. algo pendente?`
- `/poteto-mode land the stack.`

## Longe e de volta

- `/poteto-mode vou dormir. <objetivo> num worktree novo fora de <base>. pronto significa <checagens>. mantenha um log de decisão. não me pergunte antes de commitar. /loop até terminar. se você estiver de fato travado depois de algumas horas, pare e escreva por quê.`
- `/show-me-your-work me ponha em dia sobre o que você fez ontem à noite.` Leia primeiro a seção Atenção.
- `/ketchup` põe você em dia neste chat desde a sua última mensagem e lista toda chamada que espera por você.
- `/poteto-mode full autopilot on this queue. cada item é independente.`
- `/poteto-mode autopilot these changes, but don't merge. eu vou pousá-las.`
- `/reflect capture o que aprendemos para a próxima rodada não repetir.` Aprove só edições que mudam uma decisão futura.
- `/bro` reescreve a última resposta em palavras simples.
