# Reserva temporária com decremento atômico de disponibilidade

As reservas de ingressos são garantidas por um `UPDATE` condicional direto em `ticket_batches.available_quantity`, eliminando overselling sem lock pessimista ou fila assíncrona. O vencimento é controlado por timestamp com expiração preguiçosa e varredura idempotente via transição condicional de status.

## Contexto

Um lote de ingressos tem `available_quantity`, que hoje só é consultada. A
feature de reserva temporária precisa segurar ingressos por alguns minutos sem
permitir venda a mais (overselling): várias pessoas podem pedir o mesmo lote ao
mesmo tempo, e a soma das reservas ativas mais o disponível não pode passar da
quantidade total. A decisão precisa ser durável porque muda o schema, o
comportamento da disponibilidade e a forma como qualquer código futuro
(confirmação/checkout) interage com o lote.

## Decisão

A reserva é criada com um decremento atômico e condicional direto na linha do
lote:

```sql
UPDATE ticket_batches
SET available_quantity = available_quantity - :quantidade
WHERE id = :loteId AND available_quantity >= :quantidade
```

Se o UPDATE afetar zero linhas, não havia estoque suficiente e a resposta é
`409 Conflict`. A reserva nasce `ACTIVE` com `created_at` e
`expires_at = created_at + janela configurável`, calculados com um `Clock`
injetável. A expiração é registrada por timestamp (`expires_at`) e devolve a
quantidade ao lote de forma idempotente: a transição de status é um UPDATE
condicional (`... WHERE id = :id AND status = 'ACTIVE'`), então apenas uma
execução concorrente estorna a quantidade, e só quem ainda está `ACTIVE` é
estornado. Não há lock aplicacional nem entidade de lock no caminho da reserva:
o próprio banco serializa as atualizações da linha do lote.

## Alternativas consideradas

- **Lock pessimista (`SELECT ... FOR UPDATE` no lote).** Corrige o overselling,
  mas mantém a linha do lote travada durante toda a transação, incluindo I/O de
  validação e insert, e convida a deadlocks quando mais de um lote entra na
  transação. O UPDATE condicional obtém a mesma garantia com uma única
  instrução e sem lock explícito no código da aplicação.
- **Fila serializada por lote.** Um único consumidor por lote eliminaria a
  corrida, mas adiciona infraestrutura (fila, worker, retry, idempotência) e
  latência para uma operação que o banco resolve em uma instrução. Também
  acoplaria a disponibilidade a um processo assíncrono, difícil de testar e de
  operar neste estágio.
- **Débito só no checkout.** Ler a disponibilidade na consulta e decrementar
  apenas na confirmação permite overselling durante a janela de reserva e piora
  o problema: várias reservas seriam prometidas para o mesmo ingresso. O
  decremento no momento da reserva é justamente o que a reserva temporária
  existe para garantir.

## Consequências

- `ticket_batches.available_quantity` continua sendo a fonte da verdade da
  disponibilidade; não existe coluna redundante de "reservado" para sincronizar.
- Ingressos presos em reservas expiradas só voltam ao lote quando a expiração
  roda (varredura ou expiração preguiçosa no acesso). Um agendador é trabalho
  futuro; sem ele, a devolução depende de uma varredura sob demanda.
- O `Clock` injetável torna a janela de expiração testável sem sleeps.
- A confirmação (checkout) é trabalho futuro: quando existir, uma reserva
  `CONFIRMED` deixa de segurar estoque temporário e vira venda, sem devolver a
  quantidade ao lote.
- Sob concorrência alta, as transações disputam a linha do lote e são
  serializadas pelo banco; o throughput por lote é limitado por isso, o que é
  aceitável nesta escala e explícito no teste de 20 threads virtuais.
- **Desvio deliberado de HTTP-safety no `GET`:** `GET /api/reservations/{id}`
  executa expiração preguiçosa quando encontra uma reserva `ACTIVE` vencida
  (muda o status para `EXPIRED` e devolve o saldo antes de responder `410`).
  Logo, o `GET` realiza escrita em banco e não é estritamente *HTTP-safe* —
  decisão consciente para cumprir CA-10 e CA-14 sem depender de agendador.
