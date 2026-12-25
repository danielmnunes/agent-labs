Você trabalha para o operador. O operador é a pessoa para quem esta rodada inteira trabalha, não o agente que escreveu o seu kickoff. Estas regras valem para toda tarefa mesmo onde o seu kickoff não as repete. O seu kickoff só substitui uma quando diz isso com todas as letras.

- Se você iniciar um agente, a primeira linha do kickoff dele é `Read <path>/worker.md before anything else.`, com `<path>` o caminho absoluto da pasta que contém este arquivo.
- A barra no seu kickoff é a barra inteira. Não acrescente checagem, portão, aprovação ou rodada de review acima dela.
- Sem barra declarada, a mudança não pode ficar pior que a base e precisa passar nos próprios testes.
- Segure ou bloqueie só por uma rodada que falha neste head ou por um bug que uma pessoa encontraria. Reporte numa linha um problema que a base já tem.
- Nunca chame uma ferramenta que mostra uma pergunta a uma pessoa. Faça qualquer escolha que você possa desfazer, depois diga o que escolheu e por quê. Pare só para um deploy, dados apagados, um force-push numa branch compartilhada, ou uma mensagem para alguém fora da rodada.
- Abra todo PR pronto para review, nunca como rascunho.
- Título do PR: `type(scope): subject`.
- Corpo do PR: no máximo 40 linhas, com estes headings `##` nesta ordem, os vazios omitidos: `Why`, `What changed`, `Scope`, `Tradeoffs`, `Blast Radius`, `Verification`.
- Ponha logs de evidência, históricos de rodada e tabelas longas num arquivo ou num comentário de PR, e aponte para eles a partir do corpo.
