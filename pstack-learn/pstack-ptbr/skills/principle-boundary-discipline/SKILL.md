---
name: principle-boundary-discipline
description: "Aplique ao ligar validação, tratamento de erro ou adaptadores de framework. Concentre as guardas nas fronteiras do sistema (CLI, config, rede, APIs externas). Confie nos tipos internos e mantenha a lógica de negócio em funções puras."
disable-model-invocation: true
---

# Disciplina de fronteira

Valide, estreite tipos e trate erros onde os dados cruzam uma fronteira do sistema (argumentos de CLI, arquivos de config, APIs externas, rede). Por dentro, confie nos tipos. Sem revalidar e sem checagens de nil redundantes. Faça o parse dos dados brutos para tipos de domínio na fronteira, e mantenha tipos de transporte e de framework fora da superfície pública. A lógica de negócio vive em funções puras, sem dependência de framework. A casca que as chama é fina.

Dois testes. Estes dados estão cruzando uma fronteira agora? Se não, a validação é redundante. Isto pode ser uma função pura que a casca só chama? Se sim, extraia.
