---
name: principle-guard-the-context-window
description: "Aplique quando o contexto estiver enchendo: saídas grandes, arquivos longos, leituras repetidas, planejamento de fan-out. Mande o volume para subagentes. Mantenha resumos na thread principal, e os payloads crus fora dela."
disable-model-invocation: true
---

# Proteja a janela de contexto

**Por quê:** Estouro de contexto degrada a qualidade do raciocínio, cria artefatos de compressão e trava o progresso.

**Padrão:**
- **Dimensione as fases e limite o escopo.** Limite arquivos por fase, defina orçamentos de turnos, conte o custo dos mecanismos.
