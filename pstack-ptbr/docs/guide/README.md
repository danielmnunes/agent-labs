# O guia do pstack

O pstack funciona melhor quando você para de microgerenciar o agente. Você descreve o que quer e como vai saber que está pronto. `/poteto-mode` escolhe o playbook, roda as outras skills conforme os passos precisam, e mostra a evidência. Este guia ensina esse hábito com prompts realistas.

O que você vai aprender:

1. [Instale o pstack](./01-setup.md). Instale o plugin e escolha os modelos.
2. [Encaminhe o trabalho por `/poteto-mode`](./02-poteto-mode.md). Dê um objetivo e veja ele escolher um playbook.
3. [Entenda o código](./03-understand.md). Uma investigação só de leitura, depois `/how`, `/why`, `/teach` e `/recall` antes de editar qualquer coisa.
4. [Desenhe a mudança](./04-design.md). `/architect`, `/arena`, `/swarm`, `/interrogate`, protótipos e planos antes que o código trave uma forma.
5. [Construa e limpe a mudança](./05-build-and-clean.md). Os playbooks de build, `/tdd`, `/unslop` e `/no-comments`.
6. [Verifique e entregue](./06-verify-and-ship.md). Prove o comportamento no app real, verifique formalmente o que os testes raramente alcançam, vete números com `/benchmark-checklist`, depois abra um PR focado e leve-o até merged.
7. [Rode trabalho enquanto dorme](./07-overnight.md). Confiança antes de loops, um contrato da noite, um log de decisão que você audita, e Projects e automations que passam de um agente só.
8. [Conduza com os nomes dos princípios](./08-principles.md). Os 24 nomes que redirecionam um agente no meio da tarefa.
9. [Deixe do seu jeito](./09-make-it-yours.md). O próprio modo, `/correct` para erros repetidos, e como testar uma mudança de skill.
10. [Receitas e armadilhas](./10-recipes-and-pitfalls.md). Prompts para copiar e erros para pular.

Leia as páginas em ordem na primeira vez. Depois disso, cada página se sustenta sozinha.

Quando travar, ou não souber qual skill cabe, digite [`/poteto-help`](../../skills/poteto-help/SKILL.md) com a pergunta:

```text
/poteto-help which skill should i use to review this branch?
```

Ele responde, entrega um prompt para você enviar, e enlace a skill ou a página do guia de onde a resposta veio. Ele não começa o trabalho, porque uma rodada de pstack gasta tokens de verdade, então você envia o prompt quando estiver pronto. Ele só roda quando você o digita.

## Se você só lembrar de uma coisa

Dê ao agente um objetivo e um jeito de checá-lo, nas suas palavras:

```text
/poteto-mode the export writes duplicate rows when a retry lands mid-run. repro first, then fix and verify.
```

Você não precisa nomear um playbook nem listar skills. "repro first" e um desfecho checável são todo o sinal de roteamento de que `/poteto-mode` precisa. Ele casa o playbook Bug fix, copia os passos para uma lista de tarefas, e chama as skills certas conforme cada passo dispara.

Próximo: [Instale o pstack](./01-setup.md).
