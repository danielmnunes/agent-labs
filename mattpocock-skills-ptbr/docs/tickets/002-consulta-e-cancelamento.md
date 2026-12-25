# 002: Consulta e cancelamento

**Status:** Done
**Blocked by:** 001-disponibilidade-e-reserva
**Parent:** [01-reserva-ingressos](../specs/01-reserva-ingressos.md)

## Contexto

Com a reserva criada, o cliente precisa consultar o que segurou e desistir sem
perder os ingressos. O cancelamento devolve a quantidade ao lote e precisa ser
idempotente, porque redes e usuários repetem chamadas.

## Escopo

- `GET /api/reservations/{id}` com `200`, `404` e `410`.
- `DELETE /api/reservations/{id}` com `204`, `404`, `409` e `410`.
- Expiração preguiçosa no acesso: reserva `ACTIVE` vencida é expirada e devolve a
  quantidade uma única vez antes de responder `410`.
- Testes de integração via `MockMvc` para os caminhos felizes e de erro.

## Acceptance criteria

- [x] CA-08: `GET` responde `200` com o corpo da reserva para reserva existente e
      não expirada (`ACTIVE`, `CANCELLED` ou `CONFIRMED`).
- [x] CA-09: `GET` responde `404` (ProblemDetail) para reserva inexistente.
- [x] CA-10: `GET` responde `410` (ProblemDetail `reservation-expired`) para
      reserva expirada, inclusive `ACTIVE` vencida ainda não varrida.
- [x] CA-11: `DELETE` responde `204`, marca a reserva `CANCELLED` e devolve
      `quantity` ao lote.
- [x] CA-12: `DELETE` é idempotente: a segunda chamada também responde `204` e
      não devolve a quantidade de novo.
- [x] CA-13: `DELETE` responde `410` para expirada, `404` para inexistente e
      `409` para confirmada.
- [x] CA-14: consultar ou cancelar uma reserva vencida devolve a quantidade no
      máximo uma vez (expiração preguiçosa idempotente).
