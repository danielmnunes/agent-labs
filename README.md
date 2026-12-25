# agent-labs

Laboratórios e tutoriais em português sobre desenvolvimento com agentes de IA.

| Pasta | Conteúdo | Por onde começar |
| :--- | :--- | :--- |
| [`mattpocock-skills-ptbr/`](mattpocock-skills-ptbr/) | Tradução PT-BR das 40 skills do Matt Pocock, aplicação laboratório em Java 25 / Spring Boot 4.2 e tutorial | [README](mattpocock-skills-ptbr/README.md) |
| [`pstack-learn/`](pstack-learn/) | Plugin pstack, sua tradução PT-BR, aplicação Java e tutorial | [TUTORIAL](pstack-learn/TUTORIAL.md) |
| [`egm-learn/`](egm-learn/) | Tutorial do Elephant-Goldfish Model (EGM) com agy CLI, Java 25, Spring Boot 4.2 e Gradle | [README](egm-learn/README.md) |

## Como usar

Cada pasta é um projeto independente. Onde a documentação de um projeto fala em
"raiz do repositório" (ou "raiz do monorepo"), entenda a pasta do projeto: entre
nela e abra ali o terminal, o agente ou o editor.

```bash
git clone https://github.com/danielmnunes/agent-labs.git
cd agent-labs/egm-learn   # ou mattpocock-skills-ptbr, ou pstack-learn
```

A tag `lab-start` marca o estado inicial do laboratório do `egm-learn`.

## Licenças

Não há uma licença única: vale o arquivo `LICENSE` de cada pasta, onde houver.
O pstack é de Lauren Tan, sob licença MIT
([`pstack-learn/pstack-ptbr/LICENSE`](pstack-learn/pstack-ptbr/LICENSE)).

## Origem

Este repositório reúne os antigos `mattpocock-skills-ptbr`, `pstack-learn` e
`egm-learn`, com o histórico de cada um preservado.
