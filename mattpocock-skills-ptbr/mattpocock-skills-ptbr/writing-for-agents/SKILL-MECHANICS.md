# Mecânicas da skill

O ramo específico de skills de [`writing-for-agents`](SKILL.md): o que muda quando o documento é uma skill (frontmatter, a escolha de invocação e skills roteadoras). Todo o resto sobre como escrevê-la está na referência universal de `SKILL.md`.

## Invocação

Duas escolhas, negociando os dois carregamentos:

- Uma skill **model-invoked** mantém uma `description`, para que o agente possa dispará-la autonomamente e outras skills possam alcançá-la. Você ainda pode digitar o nome dela: model-invocation sempre _inclui_ o alcance pelo usuário; uma description apenas acrescenta descoberta pelo agente, nunca remove a do humano. A description é o ponteiro de contexto de nível superior da skill, obrigado a permanecer carregado o tempo todo: context load permanente em troca de capacidade de descoberta. Uma skill model-invoked cujo conteúdo é todo reference também é um lar para reference compartilhada: outra skill pode invocá-la, então reference necessária a várias skills mora em um só lugar. Mecânica: omita `disable-model-invocation` e escreva uma description voltada ao modelo que carregue os ramos de gatilho (as regras de escrita de ponteiro em `SKILL.md` se aplicam integralmente).
- Uma skill **user-invoked** retira a description do alcance do agente: só o humano digitando o nome pode invocá-la, e nenhuma outra skill pode. Context load zero, mas consome cognitive load: você é o índice que precisa lembrar que ela existe. Mecânica: defina `disable-model-invocation: true`; a `description` passa a ser voltada ao humano: um resumo de uma linha, sem listas de gatilho.

Escolha model-invocation somente quando o agente precisa alcançar a skill por conta própria, ou quando outra skill precisa. Se ela só é disparada manualmente, faça-a user-invoked e não pague context load.

Reference compartilhada da qual duas skills user-invoked precisam não pode morar em nenhuma delas: sem descriptions, nenhuma pode disparar a outra. Empurre-a para um arquivo comum fora do sistema de skills: reference externo ao qual qualquer skill pode apontar.

## Divisão por invocação

O corte de invocação na divisão (o corte de sequência mora em `SKILL.md`): separe uma skill model-invoked quando você tiver uma palavra principal distinta que deva dispará-la por conta própria (uma palavra de gatilho que você realmente usa nos seus prompts) ou quando outra skill precisar alcançá-la. Você paga context load pela nova description sempre carregada, então esse alcance independente precisa valer a pena.

## Skills roteadoras

Quando skills user-invoked se multiplicam além do que você consegue lembrar, esse cognitive load acumulado se cura com uma **skill roteadora**: uma única skill user-invoked que nomeia as outras e quando recorrer a cada uma, para que o humano tenha uma skill para lembrar em vez de muitas. Ela só pode sugerir, nunca dispará-las: skills user-invoked não têm description, então nada além do humano pode alcançá-las.
