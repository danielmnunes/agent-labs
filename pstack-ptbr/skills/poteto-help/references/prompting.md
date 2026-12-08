# Dê forma ao prompt

Um prompt declara a intenção e a checagem de pronto. O playbook fornece os passos, então umas poucas frases simples ganham de uma spec.

## Ponha

- O objetivo. Diga o que está errado ou o que a pessoa quer.
- A checagem de pronto. Ela pode passar ou falhar. "Melhore" e uma duração não são checagens.
- A prova a mostrar. Peça a saída real do comando, um vídeo do fluxo, o valor armazenado, ou um número de antes e depois.
- O que a pessoa já sabe. Um sintoma, um passo de reprodução, um log ou um link poupa uma busca ao agente.
- As restrições reais. "reproduza primeiro", "não mude código ainda", "zero mudança de comportamento" e "deixe eu revisar antes de seguir" mudam cada um o que o agente faz.

## Deixe de fora

- O como. Diga o que alcançar, e deixe espaço para o agente achar um jeito melhor.
- Uma lista de skills ou passos. Uma ordem escrita à mão derruba ou reordena passos que o playbook mantém. Nomeie uma skill só para substituir uma escolha.
- A teoria da pessoa sobre a causa, até o agente reafirmar o problema. Um palpite declarado estreita a busca.

## Carregue o contexto primeiro

- Para um relato ruidoso, peça ao agente que reafirme o problema de fundo com as próprias palavras e em português claro antes de fazer qualquer outra coisa. Uma leitura errada aparece antes de existir código.
- Num chat novo, `/recall` do trabalho anterior no tópico. Chats velhos guardam contexto que o agente novo não tem.
- Antes de uma mudança em código desconhecido, peça `/how` para a mecânica e `/why` para as razões. Um agente sem um modelo rastreado corrige o sintoma no primeiro lugar plausível.
- Peça `/teach` para fazer o caso de uma escolha, como em "me convença de que corrige a causa e não o sintoma". Um caso é mais fácil de checar que um resumo.

## Desenhe antes do plano

- Nunca aceite o primeiro desenho. Peça protótipos de algumas opções, com screenshots ou vídeos para UI, e escolha a partir da evidência.
- Deixe os protótipos responderem as perguntas em aberto. Não revise um plano abstrato de forma adversarial, porque revisores inventam riscos que nunca acontecem.
- Para um pacote ou API compartilhado, peça o README ou um tutorial primeiro, depois volte ao código. O doc vira o alvo contra o qual o agente se checa.
- Peça o plano só depois de o desenho estar assentado. Cada passo do plano termina numa checagem.

## Acompanhe curto

- "faz", "continue" e "continue até terminar" são prompts inteiros quando o chat já tem a tarefa. Também valem "do it", "continue" e "keep going until done".
- Comece com "tarefa nova" ou "new task" quando o assunto muda. Senão o modo trata a mensagem como o próximo passo.

## Antes de se afastar

- Diga "vou dormir" ou "vou me afastar" para o agente parar de perguntar. Também valem "im going to bed" e "im stepping away".
- Escreva pronto como checagens que toda iteração consegue rodar, e dê a `/loop` esse predicado.
- Peça um worktree novo fora de uma base nomeada.
- Pré-responda o que faria o agente parar, como "não me pergunte antes de commitar".
- Peça um log de decisão para auditar depois.
- Dê uma saída: "se você estiver de fato travado depois de algumas horas, pare e escreva por quê".

## Conduza numa linha

- Reafirme o objetivo: "eu disse que o objetivo é reproduzir. eu não pedi uma correção ainda."
- Nomeie o princípio: "aplique prove it works. me mostre a saída real, não o log de build."
- Um nome de princípio funciona porque o agente já leu a regra. A resposta dele nomeia a decisão que a regra mudou.
