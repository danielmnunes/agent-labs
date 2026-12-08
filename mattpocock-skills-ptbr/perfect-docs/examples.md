# Exemplos

Os docs são cheios de código. Todo exemplo é conciso: mostra o problema que resolve e nada mais.

## Folds

Linhas que não são o ponto (imports, setup, tipos que o leitor já conhece) são dobradas, não excluídas. O leitor vê o foco e pode expandir o restante. O exemplo completo, folds incluídos, é o que a checagem de exemplos compila.

## A checagem de exemplos

Todo bloco de código é checado em CI pelo próprio compilador ou type checker do projeto, contra o código-fonte atual. Um rename no código então quebra o build dos docs, não o leitor.

Um bloco de código satisfaz a checagem de uma de duas formas:

- **Checado no lugar**: a ferramenta de docs extrai o bloco e o checa.
- **Incluído de um arquivo**: o bloco é uma região de um arquivo real do repo que já é checado ou testado.

Checar é o requisito; executar é um bônus. Um exemplo que também executa, estilo doctest, é bem-vindo.

Os únicos blocos que a checagem pula são blocos marcados explicitamente como não código: comandos de shell, saída de programa, pseudo-código. A marca é explícita em cada bloco.
