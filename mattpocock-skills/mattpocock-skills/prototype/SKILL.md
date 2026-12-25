---
name: prototype
description: Construa um protótipo descartável para responder a uma pergunta de design. Use quando o usuário quiser verificar se um modelo de estado ou uma lógica faz sentido, ou explorar como uma UI deveria ser.
---

# Protótipo

Um protótipo é **código descartável que responde a uma pergunta**. A pergunta decide a forma.

## Escolha um ramo

Identifique qual pergunta está sendo respondida, usando o prompt do usuário, o código ao redor ou perguntando, se o usuário estiver por perto:

- **"Esta lógica / modelo de estado faz sentido?"** → leia [LOGIC.md](LOGIC.md).
- **"Como isso deveria parecer?"** → leia [UI.md](UI.md).

Os dois ramos produzem artefatos muito diferentes, então errar nisso desperdiça o protótipo inteiro. Se a pergunta for genuinamente ambígua e o usuário não estiver acessível, escolha por padrão o ramo que melhor corresponde ao código ao redor (um backend module → lógica; uma page ou component → UI) e declare a suposição no topo do protótipo.

## Regras que valem para os dois

1. **Descartável desde o primeiro dia, e claramente marcado como tal.** Coloque o código do protótipo perto de onde ele realmente será usado (ao lado do module ou da page que está prototipando) para que o contexto seja óbvio, mas nomeie-o de forma que um leitor casual veja que é um protótipo, não produção. Para rotas de UI descartáveis, obedeça à convenção de roteamento que o projeto já usa; não invente uma nova estrutura de nível superior.
2. **Trivial de executar.** Um protótipo de UI começa a partir de um único comando no task runner do projeto: `pnpm <name>`, `python <path>`, `bun <path>`, etc. Uma demonstração de lógica é um único arquivo HTML que o usuário abre com duplo clique. De qualquer forma, nenhuma reflexão é necessária para iniciá-lo.
3. **Sem persistência por padrão.** O estado vive em memória. Persistência é aquilo que o protótipo está _verificando_, não algo de que ele deva depender. Se a pergunta envolver explicitamente um banco de dados, use um banco de dados temporário (scratch DB) ou um arquivo local com um nome claro do tipo "PROTOTYPE, wipe me".
4. **Pule o acabamento.** Sem testes, sem tratamento de erros além do necessário para o protótipo ser _executável_, sem abstrações. O ponto é aprender algo rápido.
5. **Mostre o estado.** Depois de cada ação (lógica) ou a cada troca de variante (UI), imprima ou renderize o estado relevante completo para que o usuário veja o que mudou.
6. **Capture ao terminar.** Incorpore qualquer decisão validada ao código real, depois capture o próprio protótipo como **fonte primária**: faça commit dele em uma branch descartável, fora da main, e deixe um ponteiro de contexto para essa branch na issue de implementação. Capture também a resposta (o veredito e a pergunta que ele resolveu) na issue ou em um commit. A branch main mantém apenas a decisão validada.
