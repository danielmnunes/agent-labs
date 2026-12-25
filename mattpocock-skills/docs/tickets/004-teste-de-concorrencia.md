# 004: Teste de concorrência

**Status:** Done
**Blocked by:** 001-disponibilidade-e-reserva
**Parent:** [01-reserva-ingressos](../specs/01-reserva-ingressos.md)

## Contexto

O decremento atômico só vale se resistir à corrida real. Este ticket prova, com
threads virtuais e transações de verdade, que 20 pedidos simultâneos sobre 5
ingressos nunca vendem a mais.

## Escopo

- Teste de integração: lote com exatamente 5 ingressos disponíveis.
- 20 threads virtuais (`Executors.newVirtualThreadPerTaskExecutor()`)
  reservando 1 ingresso cada, com largada sincronizada por `CountDownLatch`.
- Sem `@Transactional` na classe de teste; banco limpo em `@BeforeEach`;
  timeouts generosos em vez de sleeps.
- Asserções sobre sucessos, conflitos, disponibilidade final e soma das reservas.

## Acceptance criteria

- [x] CA-18: exatamente 5 chamadas respondem `201` e 15 respondem `409`.
- [x] CA-19: ao fim da corrida, `available_quantity == 0`, nunca negativa, e
      `Σ quantity(ACTIVE) == 5`.
- [x] CA-20: a suíte inteira (existente + nova) passa em pelo menos duas
      execuções limpas e consecutivas de `clean test`.
