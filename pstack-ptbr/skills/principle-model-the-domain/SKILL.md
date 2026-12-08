---
name: principle-model-the-domain
description: "Aplique ao escrever lógica com estado, ou quando o código ramifica muito ou repete uma suposição de forma através de arquivos."
disable-model-invocation: true
---

# Modele o domínio

Codifique o domínio numa estrutura de dados em vez de espalhá-lo em condicionais. A estrutura certa torna estados inválidos irrepresentáveis e apaga ramos.

Prefira uma máquina de estados a booleanos ou checagens de fase espalhados, um modelo tipado a parâmetros soltos, um map, registry ou união discriminada a ramificações espalhadas por arquivos, um reducer a mutações ad hoc, e um índice, fila ou coleção normalizada onde o padrão de acesso pedir.

Não force. Mantenha código sem graça quando a forma é clara, local e improvável de crescer, e desconfie de uma abstração que acrescenta indireção sem remover ramos ou estados inválidos.

O sinal de que você pulou isto: uma funcionalidade que cresce uma cadeia de if/else em mais um ramo, ou um segundo booleano que precisa ficar em sincronia com o primeiro.
