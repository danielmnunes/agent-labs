---
name: principle-minimize-reader-load
description: "Aplique ao revisar ou dar forma a código difícil de rastrear. Conte as camadas entre a pergunta e a resposta, e o estado oculto na cabeça de quem lê. Achate wrappers de um só chamador e encolha o escopo mutável."
disable-model-invocation: true
---

# Minimize a carga de quem lê

A carga de quem lê é o trabalho que uma pessoa precisa fazer para entender o código. Ela tem dois eixos independentes: camadas a rastrear entre a pergunta e a resposta, e estado oculto ou mutável para guardar na cabeça. Proteja os dois.

- Achate camadas que só encaminham: wrappers com um chamador, adaptadores sem uma segunda implementação, métodos que só repassam. Coloque-os inline.
- Encolha o escopo do estado: retornos em vez de mutações, locais em vez de campos, campos em vez de estado de módulo, estado de módulo em vez de globais. Derive em vez de sincronizar.
- Nomeie uma invariante uma vez na fronteira, não em cada consumidor.

O teste: uma pessoa nova consegue responder "de onde vem X?" e "o que pode mudar X?" em menos de 30 segundos? Se não, corte camadas ou corte estado.
