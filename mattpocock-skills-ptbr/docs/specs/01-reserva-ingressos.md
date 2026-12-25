# Especificação: Reserva Temporária de Ingressos

## Objetivo

Permitir que uma pessoa segure ingressos de um lote por tempo limitado antes de
pagar, sem que dois pedidos concorrentes consigam prometer o mesmo ingresso. A
reserva decrementa a disponibilidade do lote no momento em que é criada e
devolve a quantidade se for cancelada ou expirar.

## Declaração do problema

Hoje a API da Plataforma de Eventos e Ingressos expõe a disponibilidade de um
lote, mas não permite segurá-la. Quem inicia uma compra não tem garantia de que o
ingresso ainda estará lá quando concluir o pagamento, e implementar a compra sem
uma reserva temporária abriria espaço para vender mais ingressos do que existem
(overselling).

## Solução

Uma reserva temporária: `POST` decrementa a disponibilidade de forma atômica e
cria uma reserva `ACTIVE` com validade curta; `GET` consulta; `DELETE` cancela e
devolve a quantidade; reservas vencidas são expiradas (por varredura ou no
próximo acesso) e também devolvem a quantidade. A quantidade disponível do lote
é a fonte da verdade, e o banco impede que ela fique negativa.

## Atores

- **Cliente da API** (comprador ou front-end): cria, consulta e cancela reservas.
- **Sistema**: expira reservas vencidas e devolve a quantidade ao lote.
- **Agente de checkout** (futuro): confirmaria a reserva após o pagamento. Não
  existe nesta entrega.

## Fluxo ponta a ponta

1. **Reservar**: o cliente chama `POST /api/batches/{batchId}/reservations` com
   a quantidade desejada. O lote precisa existir, `quantity` precisa ser positiva
   e o lote precisa ter disponibilidade. O sistema decrementa
   `available_quantity` em uma única instrução condicional e cria a reserva
   `ACTIVE` com `expiresAt = createdAt + janela`.
2. **Consultar**: `GET /api/reservations/{id}` mostra o estado atual. Se a
   reserva venceu, a resposta é `410 Gone` (e a quantidade é devolvida).
3. **Cancelar**: `DELETE /api/reservations/{id}` cancela uma reserva `ACTIVE` e
   devolve a quantidade ao lote. É idempotente: repetir em uma reserva já
   cancelada responde `204` sem devolver de novo.
4. **Confirmar** (trabalho futuro de checkout): transição `ACTIVE` →
   `CONFIRMED`. Não há endpoint nesta entrega.
5. **Expirar**: reservas `ACTIVE` com `expiresAt <= agora` são marcadas
   `EXPIRED` e devolvem a quantidade ao lote, de forma idempotente (varredura
   exposta pelo serviço e expiração preguiçosa no acesso).

## Regra de negócio

- Uma reserva só pode ser criada se o lote tiver `available_quantity >= quantity`.
  A verificação e o decremento acontecem na mesma instrução SQL condicional, nunca
  como leitura seguida de gravação.
- `quantity` é sempre maior que zero.
- A quantidade total de um lote nunca é ultrapassada ao devolver ingressos.
- Uma reserva terminal (`CONFIRMED`, `CANCELLED`, `EXPIRED`) nunca volta a mudar
  de estado.
- `available_quantity` é a fonte da verdade da disponibilidade. Não existe
  coluna de "reservado" para manter sincronizada.

## Contrato HTTP

Todos os corpos são JSON. Erros usam `application/problem+json` (RFC 9457).

### 1. Criar reserva

`POST /api/batches/{batchId}/reservations`

Requisição:

```json
{
  "quantity": 2
}
```

Resposta `201 Created` com `Location: /api/reservations/{id}`:

```json
{
  "id": 1,
  "batchId": 1,
  "quantity": 2,
  "status": "ACTIVE",
  "createdAt": "2026-12-07T10:00:00",
  "expiresAt": "2026-12-07T10:10:00"
}
```

| Status | Quando |
| --- | --- |
| `201` | Reserva criada; disponibilidade decrementada |
| `400` | `quantity` ausente, nula, zero, negativa ou de tipo inválido |
| `404` | Lote inexistente |
| `409` | Disponibilidade insuficiente |

Exemplo `409`:

```json
{
  "type": "https://errors.eventos.dev/reservation-conflict",
  "title": "Conflito na reserva",
  "status": 409,
  "detail": "Não há ingressos disponíveis suficientes no lote 1."
}
```

### 2. Consultar reserva

`GET /api/reservations/{id}`

Resposta `200 OK` com o mesmo corpo da criação. `status` pode ser `ACTIVE`,
`CANCELLED` ou `CONFIRMED` (este último só alcançável pelo domínio/checkout
futuro).

| Status | Quando |
| --- | --- |
| `200` | Reserva existe e não expirou |
| `404` | Reserva inexistente |
| `410` | Reserva expirada (inclusive `ACTIVE` vencida ainda não varrida) |

Exemplo `410`:

```json
{
  "type": "https://errors.eventos.dev/reservation-expired",
  "title": "Reserva expirada",
  "status": 410,
  "detail": "Reserva com id 1 expirou."
}
```

### 3. Cancelar reserva

`DELETE /api/reservations/{id}`

Resposta `204 No Content`, sem corpo.

| Status | Quando |
| --- | --- |
| `204` | Cancelada agora, ou já estava cancelada (idempotente) |
| `404` | Reserva inexistente |
| `409` | Reserva confirmada (não é cancelável) |
| `410` | Reserva expirada |

Exemplo `409`:

```json
{
  "type": "https://errors.eventos.dev/reservation-conflict",
  "title": "Conflito na reserva",
  "status": 409,
  "detail": "Reserva com id 1 já foi confirmada e não pode ser cancelada."
}
```

## Formato dos erros (ProblemDetail)

Todos os erros seguem o RFC 9457 com `type`, `title`, `status` e `detail`. Erros
de validação de campo acrescentam `errors[]`, uma lista de `{ "field", "message" }`.

| `type` | `status` | Origem |
| --- | --- | --- |
| `https://errors.eventos.dev/validation-error` | 400 | Bean Validation, corpo malformado, parâmetro inválido |
| `https://errors.eventos.dev/resource-not-found` | 404 | Lote ou reserva inexistente |
| `https://errors.eventos.dev/reservation-conflict` | 409 | Disponibilidade insuficiente, reserva confirmada |
| `https://errors.eventos.dev/reservation-expired` | 410 | Reserva vencida |

Exemplo `400`:

```json
{
  "type": "https://errors.eventos.dev/validation-error",
  "title": "Requisição inválida",
  "status": 400,
  "detail": "Um ou mais campos são inválidos.",
  "errors": [
    { "field": "quantity", "message": "deve ser maior que zero" }
  ]
}
```

## Semântica de `expiresAt`, relógio e janela

- `createdAt = agora` e `expiresAt = createdAt + janela`, ambos calculados com o
  `Clock` injetado no serviço (produção: relógio do sistema; testes: relógio
  mutável).
- A janela é configurável pela propriedade `app.reservas.expiracao` (formato
  `Duration` do Spring, por exemplo `10m` ou `PT10M`; padrão de 10 minutos).
- Uma reserva está **vencida** quando `expiresAt <= agora` (ou seja, quando
  `expiresAt` não é posterior a agora). O instante de vencimento é inclusivo.
- O timestamps são `LocalDateTime`, no mesmo padrão dos demais recursos da API.

## Invariantes

1. `available_quantity >= 0` em qualquer instante (garantido pelo `UPDATE`
   condicional e por `CHECK` no banco).
2. Para cada lote: `available_quantity + Σ quantity(reservas ACTIVE) = total_quantity`.
   Quando o checkout existir, reservas `CONFIRMED` contam como vendidas:
   `available_quantity + Σ ACTIVE + Σ CONFIRMED = total_quantity`.
3. A expiração é idempotente: executada duas vezes (ou concorrentemente), devolve
   a quantidade no máximo uma vez.
4. A quantidade e o lote de uma reserva são imutáveis após a criação.
5. Reservas em estado terminal não mudam mais de estado.

## Critérios de aceite verificáveis

- [ ] **CA-01**: `POST` cria reserva `ACTIVE` com `expiresAt = createdAt + janela`
      configurada e decrementa `available_quantity` em exatamente `quantity`.
- [ ] **CA-02**: `POST` responde `201` com `Location: /api/reservations/{id}` e
      corpo `{id, batchId, quantity, status, createdAt, expiresAt}`; o `Location`
      é seguível por `GET`.
- [ ] **CA-03**: `POST` responde `404` (ProblemDetail `resource-not-found`) para
      lote inexistente.
- [ ] **CA-04**: `POST` responde `409` (ProblemDetail `reservation-conflict`)
      quando `available_quantity < quantity`, sem alterar a disponibilidade.
- [ ] **CA-05**: `POST` responde `400` com `errors[]` contendo `quantity` quando
      ela está ausente ou não é positiva.
- [ ] **CA-06**: o decremento é um único `UPDATE` condicional; nenhuma reserva
      concorrente consegue deixar `available_quantity` negativa.
- [ ] **CA-07**: invariantes de domínio da `Reserva` validadas: `quantity > 0`,
      `expiresAt > createdAt`, transições `ACTIVE → CONFIRMED/CANCELLED/EXPIRED`
      e estados terminais imutáveis.
- [ ] **CA-08**: `GET` responde `200` com o corpo da reserva para reserva
      existente e não expirada (`ACTIVE`, `CANCELLED` ou `CONFIRMED`).
- [ ] **CA-09**: `GET` responde `404` (ProblemDetail) para reserva inexistente.
- [ ] **CA-10**: `GET` responde `410` (ProblemDetail `reservation-expired`) para
      reserva expirada, inclusive `ACTIVE` vencida ainda não varrida.
- [ ] **CA-11**: `DELETE` responde `204`, marca a reserva `CANCELLED` e devolve
      `quantity` ao lote.
- [ ] **CA-12**: `DELETE` é idempotente: a segunda chamada também responde `204`
      e não devolve a quantidade de novo.
- [ ] **CA-13**: `DELETE` responde `410` para expirada, `404` para inexistente e
      `409` para confirmada.
- [ ] **CA-14**: consultar ou cancelar uma reserva vencida devolve a quantidade
      no máximo uma vez (expiração preguiçosa idempotente).
- [ ] **CA-15**: a varredura de expiração marca `EXPIRED` toda reserva `ACTIVE`
      com `expiresAt <= agora` e devolve a quantidade de cada uma ao lote.
- [ ] **CA-16**: a varredura é idempotente (segunda execução não devolve nada) e
      não altera reservas `CANCELLED` nem `CONFIRMED`.
- [ ] **CA-17**: após a varredura, `Σ quantity(ACTIVE) + available_quantity =
      total_quantity` do lote.
- [ ] **CA-18**: com um lote de 5 ingressos e 20 threads virtuais tentando
      reservar 1 ingresso cada, exatamente 5 chamadas respondem `201` e 15
      respondem `409`.
- [ ] **CA-19**: ao fim da corrida, `available_quantity == 0`, nunca negativa, e
      `Σ quantity(ACTIVE) == 5`.
- [ ] **CA-20**: a suíte inteira (existente + nova) passa em pelo menos duas
      execuções limpas e consecutivas de `clean test`.

## Rastreabilidade

| Ticket | Critérios de aceite |
| --- | --- |
| `001-disponibilidade-e-reserva` | CA-01 a CA-07 |
| `002-consulta-e-cancelamento` | CA-08 a CA-14 |
| `003-expiracao-de-reservas` | CA-15 a CA-17 |
| `004-teste-de-concorrencia` | CA-18 a CA-20 |

## Decisões de teste

- **Seam mais alta**: a API HTTP via `MockMvc`, que cobre controller, validação,
  transações e banco. Testes de integração não usam `@Transactional` na classe e
  limpam o banco em `@BeforeEach`.
- **Domínio**: `ReservaTest` exercita as transições e invariantes diretamente na
  entidade, sem Spring.
- **Concorrência**: teste de integração com `Executors.newVirtualThreadPerTaskExecutor()`,
  `CountDownLatch` para a largada sincronizada e transações reais por chamada.
  Sem sleeps: latches e timeouts generosos.
- **Prior art**: `LoteApiIntegrationTest` e `EventoApiIntegrationTest` (JUnit 5,
  AssertJ, MockMvc, H2 em memória, limpeza em `@BeforeEach`).

## Fora de escopo

- Checkout, pagamento e endpoint de confirmação (`ACTIVE → CONFIRMED`).
- Agendamento automático (`@Scheduled`) da varredura de expiração.
- Janela de venda do lote (`saleStart`/`saleEnd`) na decisão de reservar.
- Autenticação, limite de reservas por usuário, listagem e histórico.
- Reserva de ingressos de mais de um lote na mesma operação.

## Notas adicionais

- O caminho `POST /api/batches/{batchId}/reservations` é o pedido pelo requisito,
  mesmo diferindo do padrão aninhado usado em lotes
  (`/api/events/{eventId}/batches`).
- A decisão arquitetural está registrada em
  `docs/decisions/01-reserva-ingressos.md`.
