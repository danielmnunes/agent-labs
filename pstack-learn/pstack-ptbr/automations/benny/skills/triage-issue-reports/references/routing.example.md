# Exemplo de mapa de roteamento

Copie este arquivo para fora de `.cursor/automations/benny/`, por exemplo para `.cursor/benny/routing.md`, e substitua cada marcador. Aponte `routing.map_path` para a cópia. Atualizações do pacote não podem sobrescrevê-la.

A skill de triagem trata isto como dado. Uma rota precisa de evidência vinda do relato ou do rastreio da causa. Só a correspondência de palavra-chave não basta.

```yaml
routes:
  - name: "billing-example"
    match:
      product_areas:
        - "billing-area-placeholder"
      code_paths:
        - "billing-code-path-placeholder"
      error_signatures:
        - "billing-error-placeholder"
    destination:
      slack_channel: "billing-channel-placeholder"
      tracker_team: "billing-team-placeholder"
    owners:
      - "billing-owner-placeholder"
    allow_feature_owner_ping: false

  - name: "desktop-example"
    match:
      product_areas:
        - "desktop-area-placeholder"
      code_paths:
        - "desktop-code-path-placeholder"
      error_signatures:
        - "desktop-error-placeholder"
    destination:
      slack_channel: "desktop-channel-placeholder"
      tracker_team: "desktop-team-placeholder"
    owners:
      - "desktop-owner-placeholder"
    allow_feature_owner_ping: false

fallback:
  destination: ""
  owners: []
  allow_feature_owner_ping: false

ping_policy:
  default: "off"
  allow:
    - "configured-feature-owner"
    - "confirmed-regression-author"
  deny:
    - "broad-on-call-group"
    - "unverified-owner"
```

## Regras

- Deixe `fallback.destination` vazio, a menos que um time aceite todos os relatos sem correspondência.
- Use áreas de produto, caminhos de código e assinaturas de erro estáveis.
- Não inclua dados privados em uma cópia pública.
- Não cole IDs brutos de usuário ou canal em um exemplo que será publicado.
- Mantenha os pings de dono de funcionalidade desligados até o time de destino concordar.
- Um redirecionamento diz a quem relatou para onde ir. A automação nunca faz crosspost.
