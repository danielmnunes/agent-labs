# 003: Expiração de reservas

**Status:** Done
**Blocked by:** 001-disponibilidade-e-reserva
**Parent:** [01-reserva-ingressos](../specs/01-reserva-ingressos.md)

## Contexto

Uma reserva esquecida não pode segurar ingresso para sempre. A varredura de
expiração devolve ao lote a quantidade de toda reserva `ACTIVE` vencida, sem
nunca devolver duas vezes a mesma reserva.

## Escopo

- Método de serviço que varre reservas `ACTIVE` com `expiresAt <= agora` e as
  marca `EXPIRED`, devolvendo a quantidade de cada uma ao lote.
- Transição condicional de status para que execuções concorrentes não estornem a
  mesma reserva duas vezes.
- Sem `@Scheduled`: o agendamento fica para depois; a varredura é exposta como
  serviço.
- Testes cobrindo a varredura, a idempotência e o invariante de estoque.

## Acceptance criteria

- [x] CA-15: a varredura marca `EXPIRED` toda reserva `ACTIVE` com
      `expiresAt <= agora` e devolve a quantidade de cada uma ao lote.
- [x] CA-16: a varredura é idempotente (segunda execução não devolve nada) e não
      altera reservas `CANCELLED` nem `CONFIRMED`.
- [x] CA-17: após a varredura, `Σ quantity(ACTIVE) + available_quantity =
      total_quantity` do lote.
