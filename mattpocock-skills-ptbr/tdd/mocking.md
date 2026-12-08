# Quando Fazer Mock

Faça mock apenas nas **fronteiras do sistema**:

- APIs externas (pagamento, email, etc.)
- Bancos de dados (às vezes - prefira um DB de teste)
- Tempo/aleatoriedade
- Sistema de arquivos (às vezes)

Não faça mock de:

- Suas próprias classes/modules
- Colaboradores internos
- Qualquer coisa que você controla

## Projetando para Facilidade de Mock

Nas fronteiras do sistema, projete interfaces fáceis de mockar:

**1. Use injeção de dependência**

Passe dependências externas em vez de criá-las internamente:

```typescript
// Easy to mock
function processPayment(order, paymentClient) {
  return paymentClient.charge(order.total);
}

// Hard to mock
function processPayment(order) {
  const client = new StripeClient(process.env.STRIPE_KEY);
  return client.charge(order.total);
}
```

**2. Prefira interfaces em estilo SDK a fetchers genéricos**

Crie funções específicas para cada operação externa em vez de uma função genérica com lógica condicional:

```typescript
// GOOD: Each function is independently mockable
const api = {
  getUser: (id) => fetch(`/users/${id}`),
  getOrders: (userId) => fetch(`/users/${userId}/orders`),
  createOrder: (data) => fetch('/orders', { method: 'POST', body: data }),
};

// BAD: Mocking requires conditional logic inside the mock
const api = {
  fetch: (endpoint, options) => fetch(endpoint, options),
};
```

A abordagem SDK significa:
- Cada mock retorna um formato específico
- Sem lógica condicional na configuração do teste
- Mais fácil ver quais endpoints um teste exercita
- Segurança de tipo por endpoint
