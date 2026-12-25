# 001: Disponibilidade e reserva

**Status:** Done
**Blocked by:** None (can start immediately)
**Parent:** [01-reserva-ingressos](../specs/01-reserva-ingressos.md)

## Contexto

O lote de ingressos já expõe `available_quantity`, mas nada a decrementa. Esta é
a fatia que cria a reserva temporária e protege a disponibilidade contra
overselling, a base de todas as demais.

## Escopo

- Migration da tabela `reservations` (lote, quantidade, status, criação,
  expiração, índices e constraints).
- Entidade de domínio `Reserva` com invariantes e transições de estado.
- Decremento atômico de `available_quantity` no repositório do lote, com
  conflito quando não há quantidade suficiente.
- Serviço de reserva com `Clock` injetável e janela configurável.
- `POST /api/batches/{batchId}/reservations` com `Location` e corpo de resposta.

## Acceptance criteria

- [x] CA-01: `POST` cria reserva `ACTIVE` com `expiresAt = createdAt + janela` e
      decrementa `available_quantity` em exatamente `quantity`.
- [x] CA-02: `POST` responde `201` com `Location: /api/reservations/{id}` e corpo
      `{id, batchId, quantity, status, createdAt, expiresAt}`; o `Location` é
      seguível por `GET`.
- [x] CA-03: `POST` responde `404` (ProblemDetail `resource-not-found`) para lote
      inexistente.
- [x] CA-04: `POST` responde `409` (ProblemDetail `reservation-conflict`) quando
      `available_quantity < quantity`, sem alterar a disponibilidade.
- [x] CA-05: `POST` responde `400` com `errors[]` contendo `quantity` quando ela
      está ausente ou não é positiva.
- [x] CA-06: o decremento é um único `UPDATE` condicional; nenhuma reserva
      concorrente consegue deixar `available_quantity` negativa.
- [x] CA-07: invariantes de domínio da `Reserva` validadas: `quantity > 0`,
      `expiresAt > createdAt`, transições `ACTIVE → CONFIRMED/CANCELLED/EXPIRED`
      e estados terminais imutáveis.
