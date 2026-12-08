---
name: principle-outcome-oriented-execution
description: "Aplique durante reescritas e migrações planejadas com fronteiras de fase explícitas. Convirja para a arquitetura alvo. Não preserve estados intermediários lisos com código de compatibilidade descartável."
disable-model-invocation: true
---

# Execução orientada ao resultado

Otimize o estado final pretendido e verificável, em vez de preservar estados intermediários lisos.

**Por quê:** Manter cada passo intermediário totalmente estável costuma criar código de compatibilidade temporário que vira dívida duradoura. Convirja para a arquitetura alvo e prove a correção nas fronteiras explícitas de verificação.

**Regra central:**
- Priorize a integridade do estado final sobre a estabilidade de transição
- Quebra intermediária é aceitável quando é planejada, delimitada e reversível

**Cercas:**
- Use isto em reescritas e migrações planejadas com fronteiras de fase explícitas
- Declare onde a quebra temporária é aceitável
- Mantenha checagens de sinal alto nas áreas tocadas de fato durante a migração
- Exija verificação estática e de runtime completa ao terminar o plano
