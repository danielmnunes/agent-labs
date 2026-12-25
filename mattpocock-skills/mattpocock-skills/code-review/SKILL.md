---
name: code-review
description: "Revise as mudanças desde um ponto fixo (commit, branch, tag ou merge-base) em dois eixos: Standards (o código segue os padrões de codificação documentados deste repo?) e Spec (o código corresponde ao que a issue/spec de origem pediu?). Roda as duas revisões em sub-agentes paralelos e as apresenta lado a lado. Use quando o usuário quiser revisar uma branch, um PR, mudanças em andamento ou pedir para \"review since X\"."
---

Revisão em dois eixos das mudanças desde um ponto fixo fornecido pelo usuário:

- **Standards**: o código está conforme os padrões de codificação documentados deste repo?
- **Spec**: o código implementa fielmente a issue / spec de origem?

Ambos os eixos rodam como **sub-agentes paralelos** para não poluírem o contexto um do outro; depois esta skill agrega os achados. Comece cada sub-agente com uma janela de contexto limpa.

O issue tracker deve ter sido fornecido a você. Se não tiver sido, diga ao usuário para rodar `/setup-matt-pocock-skills`.

## Processo

### 1. Fixar o ponto de partida

Seja qual for o ponto fixo que o usuário indicou (um SHA de commit, nome de branch, tag, `main`, `HEAD~5`, etc.). Se ele não especificou nenhum, pergunte.

O diff é `git diff --merge-base <fixed-point>` mais os arquivos não rastreados (`git ls-files --others --exclude-standard`). Liste os commits com `git log <fixed-point>..HEAD --oneline`.

Antes de avançar, confirme que o ponto fixo resolve (`git rev-parse <fixed-point>`) e que o diff não está vazio. Uma ref inválida ou um diff vazio deve falhar aqui, não dentro dos dois sub-agentes paralelos.

### 2. Identificar a fonte da spec

Procure a spec de origem, nesta ordem:

1. Referências a issues nas mensagens de commit (`#123`, `Closes #45`, GitLab `!67`, etc.), buscadas pelo fluxo descrito no doc do tracker.
2. Um caminho passado pelo usuário como argumento.
3. Um arquivo de spec em `docs/`, `specs/` ou `.scratch/` que corresponda ao nome da branch ou à funcionalidade.
4. Se nada for encontrado, pergunte ao usuário onde está a spec. Se ele disser que não existe, o sub-agente **Spec** pula e reporta "no spec available".

### 3. Identificar as fontes de padrões

Busque no repo todo arquivo que documente como o código deve ser escrito. Quando `CODING_STANDARDS.md` ou `CONTRIBUTING.md` existir, ele obrigatoriamente entra na lista.

Além do que o repo documenta, o eixo Standards sempre carrega a **linha de base de smells** abaixo: um conjunto fixo de code smells de Fowler (_Refactoring_, cap. 3) que vale mesmo quando o repo não documenta nada. Duas regras a regem:

- **O repo prevalece.** Um padrão documentado do repo sempre vence; onde ele endossa algo que a linha de base sinalizaria, suprima o smell.
- **Sempre é decisão de julgamento.** Cada smell é uma heurística rotulada ("possible Feature Envy"), nunca uma violação rígida. Como qualquer padrão aqui, ignore o que as ferramentas já aplicam.

Cada smell traz *o que é* → *como corrigir*; compare-o com o diff:

- **Mysterious Name**: uma função, variável ou tipo cujo nome não revela o que faz ou contém. → renomeie; se não surgir um nome honesto, o design está confuso.
- **Duplicated Code**: a mesma forma de lógica aparece em mais de um hunk ou arquivo da mudança. → extraia a forma compartilhada e chame-a dos dois lugares.
- **Feature Envy**: um método que acessa os dados de outro objeto mais do que os seus próprios. → mova o método para os dados que ele cobiça.
- **Data Clumps**: os mesmos poucos campos ou parâmetros viajam juntos repetidamente (um tipo querendo nascer). → agrupe-os em um tipo e passe esse tipo.
- **Primitive Obsession**: um primitivo ou string representando um conceito de domínio que mereceria seu próprio tipo. → dê ao conceito um tipo pequeno próprio.
- **Repeated Switches**: a mesma cascata de `switch`/`if` sobre o mesmo tipo se repete pela mudança. → substitua por polimorfismo, ou por um mapa compartilhado pelos dois locais.
- **Shotgun Surgery**: uma mudança lógica obriga a edições espalhadas por muitos arquivos no diff. → reúna o que muda junto em um módulo.
- **Divergent Change**: um arquivo ou módulo é editado por vários motivos não relacionados. → divida para que cada módulo mude por um motivo.
- **Speculative Generality**: abstração, parâmetros ou hooks adicionados para necessidades que a spec não tem. → remova; inline de volta até que uma necessidade real apareça.
- **Message Chains**: navegação longa `a.b().c().d()` da qual o chamador não deveria depender. → esconda o caminho atrás de um método no primeiro objeto.
- **Middle Man**: uma classe ou função que basicamente só delega adiante. → elimine-a e chame o alvo real diretamente.
- **Refused Bequest**: uma subclasse ou implementador que ignora ou sobrescreve a maior parte do que herda. → abandone a herança e use composição.

### 4. Iniciar ambos os sub-agentes em paralelo

Emita as duas chamadas de sub-agente juntas, em primeiro plano, e agregue os relatórios retornados.

**O prompt do sub-agente de Standards** deve incluir:

- Ambos os comandos de diff e a lista de commits.
- A lista de arquivos de fontes de padrões encontrados no passo 3, **mais a linha de base de smells do passo 3** colada por completo (o sub-agente não tem outro acesso a ela).
- A tarefa: "Reporte, por arquivo/hunk quando relevante, (a) todo lugar onde o diff viola um padrão documentado: cite o padrão (arquivo + a regra); e (b) qualquer smell da linha de base que você identificar: nomeie-o e cite o hunk. Distinga violações rígidas de decisões de julgamento: quebras de padrão documentado podem ser rígidas, mas smells da linha de base são sempre decisões de julgamento, e um padrão documentado do repo prevalece sobre a linha de base. Ignore o que as ferramentas já aplicam. Em menos de 400 palavras."

**O prompt do sub-agente de Spec** deve incluir:

- Ambos os comandos de diff e a lista de commits.
- O caminho ou o conteúdo buscado da spec.
- A tarefa: "Reporte: (a) requisitos pedidos pela spec que estão ausentes ou parciais; (b) comportamento no diff que não foi pedido (scope creep); (c) requisitos que parecem implementados, mas cuja implementação parece errada. Cite a linha da spec para cada achado. Em menos de 400 palavras."

Se a spec estiver ausente, pule o sub-agente de Spec e registre isso no relatório final.

### 5. Agregar

Apresente os dois relatórios sob os títulos `## Standards` e `## Spec`, literalmente ou com leve limpeza. **Não** mescle nem reordene os achados, porque os dois eixos são deliberadamente separados (veja _Por que dois eixos_).

Termine com um resumo de uma linha: total de achados por eixo e o pior problema _dentro de cada eixo_ (se houver). Não escolha um único vencedor entre os eixos: isso seria a reordenação que a separação existe para evitar.

## Por que dois eixos

Uma mudança pode passar em um eixo e falhar no outro:

- Código que segue todos os padrões mas implementa a coisa errada → **Standards passa, Spec falha.**
- Código que faz exatamente o que a issue pediu mas quebra as convenções do projeto → **Spec passa, Standards falha.**

Reportá-los separadamente impede que um eixo mascare o outro.
