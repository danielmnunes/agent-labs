---
name: to-questionnaire
description: Transforme uma decisão que você não consegue responder por completo em um questionário para outra pessoa preencher.
disable-model-invocation: true
---

Transforme algo que o usuário não consegue responder sozinho em um **questionário**: um documento Markdown que ele entrega a uma pessoa para preencher de forma assíncrona, ou para preencherem juntos em uma reunião. O destinatário detém conhecimento que o usuário não tem; o questionário extrai esse conhecimento dele.

**Faça grilling do envio, não do assunto.** Entreviste o usuário apenas sobre o _envio_, que ele sempre consegue responder: para quem vai, e o que ele precisa de volta. As perguntas no documento então miram o **gap** entre o que o destinatário sabe e o que o usuário precisa.


1. **Para quem vai?** Pergunte, em uma única troca, o papel, a expertise e a relação do destinatário com o usuário. Isso define o tom do questionário e quanto contexto ele precisa carregar. Concluído quando você souber quem é o destinatário e o que ele sabe que o usuário não sabe.

2. **O que você precisa de volta?** Pergunte, em uma única troca, as decisões ou fatos específicos que o usuário não consegue resolver sozinho e precisa dessa pessoa. Concluído quando você tiver uma lista concreta do que o usuário precisa sair capaz de fazer ou decidir.

3. **Escreva o questionário.** Redija perguntas voltadas ao gap dos passos 1–2, seguindo a estrutura do documento abaixo. Escreva-o em `to-questionnaire-<slug>.md` no diretório atual (slug a partir do tema) e reporte o caminho. Concluído quando o arquivo existir e cada item citado pelo usuário no passo 2 estiver coberto por uma pergunta.

## Estrutura do documento

Enquadre o documento como um **questionário de discovery**: o usuário não tem o contexto, o destinatário o detém. Ordene as perguntas da mais importante para a menos importante, já que assíncrono significa que você pode ter apenas uma passagem, e agrupe-as sob títulos `##` por tema quando houver mais do que um punhado. Escreva-o usando o template abaixo.

<questionnaire-template>

# <título do questionário>

**Propósito:** por que este questionário existe e a decisão que depende dele.

**De:** <o usuário>, **Para:** <o destinatário>, **Como suas respostas serão usadas:** <para onde elas vão>

## Contexto

Um parágrafo orientando um destinatário que não estava na cabeça do usuário. O suficiente para responder bem, não uma página.

## Como responder

Prazo e esforço aproximado. Respostas parciais e "não sei" são úteis: sinalize qualquer coisa sobre a qual você não tenha certeza em vez de pular.

## <título do tema>

Uma seção `##` por tema. Sob cada uma, suas perguntas, da mais importante para a menos importante. Cada pergunta é uma ideia, nunca composta, com um espaço de resposta diretamente abaixo, e um _por que isso importa_ em uma linha apenas onde a pergunta puder ser mal interpretada ou convidar uma resposta descartável.

<question-example>
### Que carga o sistema deve suportar no lançamento?

_Por que isso importa: decide se provisionamos para tráfego de pico agora ou adiamos._

>
</question-example>

## Mais alguma coisa?

Um encerramento amplo: algo que não perguntamos que deveríamos saber?

</questionnaire-template>
