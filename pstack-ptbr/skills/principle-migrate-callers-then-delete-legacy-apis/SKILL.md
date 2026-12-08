---
name: principle-migrate-callers-then-delete-legacy-apis
description: "Aplique ao introduzir uma API interna nova enquanto chamadores antigos ainda existem. Migre os chamadores e apague a API antiga na mesma onda, em vez de preservar camadas de compatibilidade."
disable-model-invocation: true
---

# Migre os chamadores e depois apague as APIs legadas

- Atualize os testes para afirmar o contrato novo, e apague os testes que só protegem detalhes de implementação de antes do refactor

**Quando isto se aplica:**
- Nenhum usuário externo depende de compatibilidade retroativa
- O projeto aguenta mudanças quebradoras coordenadas
- A API nova faz parte de uma simplificação ou de uma iniciativa de refactor
