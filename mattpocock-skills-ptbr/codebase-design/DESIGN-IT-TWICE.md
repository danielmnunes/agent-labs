# Projete Duas Vezes (Design It Twice)

Quando o usuário quiser explorar interfaces alternativas para um candidato de deepening escolhido, use este padrão de subagentes paralelos. Baseado em "Design It Twice" (Ousterhout): sua primeira ideia provavelmente não é a melhor.

Usa o vocabulário em [SKILL.md](SKILL.md): **module**, **interface**, **seam**, **adapter**, **leverage**.

## Processo

### 1. Enquadre o espaço do problema

Antes de disparar subagentes, escreva uma explicação voltada ao usuário do espaço do problema para o candidato escolhido:

- As restrições que qualquer nova interface precisaria satisfazer
- As dependências de que ela dependeria, e em qual categoria elas se encaixam (veja [DEEPENING.md](DEEPENING.md))
- Um esboço de código ilustrativo e aproximado para fundamentar as restrições, não uma proposta, apenas uma forma de concretizar as restrições

Mostre isso ao usuário, depois prossiga imediatamente para o Passo 2. O usuário lê e pensa enquanto os subagentes trabalham em paralelo.

### 2. Dispare subagentes

Dispare 3+ subagentes em paralelo, cada um com uma janela de contexto nova. Cada um deve produzir uma interface **radicalmente diferente** para o módulo aprofundado.

Dê a cada subagente um briefing técnico separado (caminhos de arquivo, detalhes de acoplamento, categoria de dependência de [DEEPENING.md](DEEPENING.md), o que fica atrás da seam). O briefing é independente da explicação do espaço do problema voltada ao usuário do Passo 1. Dê a cada agente uma restrição de design diferente:

- Agente 1: "Minimize a interface: mire em 1–3 entry points no máximo. Maximize o leverage por entry point."
- Agente 2: "Maximize a flexibilidade: suporte muitos casos de uso e extensão."
- Agente 3: "Otimize para o chamador mais comum: torne o caso padrão trivial."
- Agente 4 (se aplicável): "Projete em torno de ports & adapters para dependências cross-seam."

Inclua tanto o vocabulário de [SKILL.md](SKILL.md) quanto o vocabulário de GLOSSARY.md no briefing para que cada subagente nomeie as coisas de forma consistente com a linguagem de arquitetura e a linguagem de domínio do projeto.

Cada subagente produz:

1. Interface (tipos, métodos, parâmetros, mais invariantes, ordem, modos de erro)
2. Exemplo de uso mostrando como chamadores a utilizam
3. O que a implementação esconde atrás da seam
4. Estratégia de dependências e adapters (veja [DEEPENING.md](DEEPENING.md))
5. Trade-offs: onde o leverage é alto, onde é fraco

### 3. Apresente e compare

Apresente os designs sequencialmente para que o usuário absorva cada um, depois compare-os em prosa. Contraste por **depth** (leverage na interface), **locality** (onde a mudança se concentra) e **posicionamento de seam**.

Depois de comparar, dê sua própria recomendação: qual design você acha mais forte e por quê. Se elementos de designs diferentes combinariam bem, proponha um híbrido. Seja opinativo: o usuário quer uma leitura forte, não um menu.
