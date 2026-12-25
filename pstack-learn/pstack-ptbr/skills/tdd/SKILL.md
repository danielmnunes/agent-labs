---
name: tdd
description: "Use só quando a pessoa pedir explicitamente TDD, um teste que falha ou um teste de regressão, OU quando o bug tem um alvo de teste local barato e óbvio. Pule quando o caminho de teste for pouco claro, caro, pesado de integração ou não pedido."
disable-model-invocation: true
---

# Correção de bug com TDD

Ao corrigir um bug com um caminho de teste claro e barato, torne o comportamento quebrado executável antes de mudar o código de produção. O objetivo é um teste de regressão focado que falha antes da correção e passa depois dela.

Não force um teste quando ele seria impraticável. Se o teste disponível exigisse um setup amplo de harness, mocks frágeis, infraestrutura lenta de ponta a ponta, estado que só existe em produção, passos de reprodução vagos ou uma grande troca de fixtures sem relação, pule o teste novo e use a verificação útil mais próxima.

## Fluxo

1. **Entenda o bug.** Identifique o comportamento pretendido, o comportamento atual, o caminho afetado e a menor reprodução observável.
2. **Escolha a checagem executável mais estreita.** Prefira o teste de unidade, componente, integração ou regressão mais próximo já usado para esse codepath. Se nenhum caminho prático de teste for óbvio, não crie um do zero só para satisfazer o fluxo.
3. **Escreva o teste que falha primeiro.** Acrescente o menor teste focado que teria pego o bug. O teste deve codificar o comportamento pretendido, não espelhar a implementação atual.
4. **Rode o teste novo antes de corrigir.** Confirme que ele falha pelo motivo pretendido. Se passa, ou falha por um motivo sem relação, corrija o teste ou a reprodução antes de editar a implementação.
5. **Corrija o bug.** Faça a menor mudança de produção que satisfaz o comportamento pretendido e preserva os contratos vizinhos.
6. **Rode de novo o teste de regressão.** Confirme que o teste agora passa.

## Se um teste que falha for impraticável

Use a checagem de regressão executável mais próxima: um script direcionado, um comando de reprodução manual, automação de browser, comparação de snapshot, asserção de log ou uma checagem de integração focada.

Prefira nenhum teste novo a um teste ruim. Um teste ruim é o que testa sobretudo mocks, codifica detalhes da implementação atual, depende de tempo ou de estado global sem relação, precisa de infraestrutura cara para uma correção pequena, ou seria apagado logo depois de provar a correção.

## Cercas

- Não mude testes só para casar com uma implementação errada.
- Não afrouxe asserções existentes a menos que o comportamento esperado tenha mudado de verdade e o motivo esteja claro.
- Mantenha o teste de regressão focado no bug. Evite troca ampla de fixtures ou expansão de cobertura sem relação.
- Se o bug é instável, torne o teste determinístico onde for possível e documente o sinal que está sendo travado.
- Se o bug expõe uma classe mais ampla de falhas, primeiro pouse o caminho de regressão focado, depois considere cobertura irmã adicional.

## Resposta final

Reporte a evidência, não só o desfecho:

- Nomeie o teste ou a checagem executável que falhava antes, e a falha que produziu.
- Nomeie a rodada que passou depois e qualquer validação vizinha feita.
- Se a evidência de falha-antes não pôde ser demonstrada, diga por quê e descreva a checagem de regressão mais próxima usada no lugar.
