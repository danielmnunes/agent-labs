# Plataformas de observability

> Levantado em 2026-10, sem garantia de estar atualizado. Use para se orientar e pesquise as opções atuais por conta própria: produtos, preços, limites e betas mudam rápido.

Orientação para preencher o slot de observability platform, ou decidir por um "nenhuma" deliberado. Os tipos se dividem pelo **que o humano precisa ver dentro de uma run**: o log dela, o trace do agente (cada chamada de modelo e chamada de ferramenta como um span) ou esse trace unido ao restante do sistema do usuário. Autogerenciado vs SaaS corta transversalmente os três últimos tipos. Quando uma run deve agir com base no que a plataforma vê, faça da plataforma um ticket source: um monitor registra o ticket e uma run o lê.

## Como os runners se conectam

Todo tipo recebe dados por um de cinco hooks. Nomeie o hook junto com o produto ao preencher o slot.

- **Harness OTel**: o harness do agente exporta OpenTelemetry por conta própria. Claude Code e o Claude Agent SDK usam `CLAUDE_CODE_ENABLE_TELEMETRY=1` mais variáveis `OTEL_*`, com prompts e saída de ferramentas como opt-in; a Codex CLI aceita um bloco `[otel]` em `config.toml`. ([Claude Agent SDK](https://code.claude.com/docs/en/agent-sdk/observability), [Claude Code](https://code.claude.com/docs/en/monitoring-usage), [config do Codex](https://developers.openai.com/codex/config-advanced))
- **Platform push**: a plataforma de modelo envia traces por você, como fazem os Claude Managed Agents para um destino OTLP definido no Claude Console. ([docs do Claude](https://platform.claude.com/docs/en/manage-claude/opentelemetry/api))
- **SDK wrapper**: uma chamada no código do runner, como `configure_claude_agent_sdk()` do LangSmith.
- **Hook plugin**: um hook do Claude Code lê a transcrição da sessão a cada Stop e a envia, como no plugin do Langfuse para Claude Code.
- **Gateway**: a URL base de modelo do runner aponta para um proxy de logging. Zero código no runner, e ele vê apenas chamadas de modelo: chamadas de ferramentas dentro do harness ficam invisíveis.

OpenTelemetry é o fio comum: harness OTel e platform push chegam a qualquer backend OTLP. As convenções semânticas GenAI (`invoke_agent`, `chat`, spans `execute_tool`) ainda estão se estabilizando, então espere que os nomes dos spans mudem. ([OTel GenAI agent spans](https://opentelemetry.io/docs/specs/semconv/gen-ai/gen-ai-agent-spans))

## Tipo 1: Nenhuma (o produto de runner ou orchestrator já mostra o suficiente)

**O que é**: o humano lê cada run onde o runner ou o orchestrator já a mostra: a página de run do CI, o dashboard do sandbox, a transcrição do agente salva como artefato da run. Nenhum hook a construir, tão autogerenciada quanto o runner, e incluída no custo dele.

**Quando uma factory a escolhe**: poucas runs por dia, um humano observando, e a pergunta é "falhou, e o que imprimiu?". A maioria das factories começa aqui e cresce quando precisa de busca entre runs, um resumo de tokens ou custo por run, ou retenção maior do que a do runner.

**Pontos de partida**: [logs de run do GitHub Actions](https://docs.github.com/en/organizations/managing-organization-settings/configuring-the-retention-period-for-github-actions-artifacts-and-logs-in-your-organization), [logs e métricas do sandbox E2B](https://e2b.dev/docs), [telemetria do sandbox Daytona](https://www.daytona.io/docs/en/observability/otel-collection/), [traces do OpenAI Agents SDK](https://openai.github.io/openai-agents-python/tracing/). Produtos de sandbox frequentemente encaminham os mesmos dados via OTLP, que é o caminho para o Tipo 2.

**Verifique**: dias de retenção por produto de runner; alguns sandboxes guardam muito pouco (Daytona: 3 dias, em 2026-10).

## Tipo 2: Plataforma de tracing de LLM e agentes

**O que é**: um backend construído em torno do trace do agente: cada run como uma árvore de chamadas de modelo e chamadas de ferramentas, com custo de tokens, prompts e sessões, geralmente com evals e datasets por cima.

**Quando uma factory a escolhe**: o humano pergunta "por que o agente fez isso?" em muitas runs; uma run de retro ou um humano compara runs; o gasto com tokens precisa de um resumo por run. Autogerenciar uma opção open-source mantém as transcrições internamente.

**Traços do tipo**: aceita harness OTel, SDK wrapper ou hook plugin, frequentemente também platform push. Cobrança por volume, e runs de agente são ricas em spans (um span por chamada de ferramenta), então faça orçamento por run em vez de por requisição.

**Pontos de partida**: [Langfuse](https://langfuse.com/pricing) e [Arize Phoenix](https://phoenix.arize.com) (open source, autogerenciáveis), [LangSmith](https://www.langchain.com/pricing-langsmith), [Braintrust](https://www.braintrust.dev/pricing).

**Verifique**: limites do nível gratuito, a unidade de cobrança (trace, span, unidade ou GB; o Braintrust mudou para GB em 2026-03), qual nível libera autogerenciamento e a propriedade atual.

## Tipo 3: Backend geral de APM e logs

**O que é**: a stack de observability já existente do usuário (logs, métricas, traces distribuídos de cada serviço), com uma visão de agente ou LLM acrescentada.

**Quando uma factory a escolhe**: a equipe já paga por uma; as runs precisam se juntar aos traces do próprio app (o Agent SDK propaga `TRACEPARENT`, então uma run é aninhada no trace de quem a chamou); ou um monitor como ticket source já lê dela.

**Traços do tipo**: o harness OTel vai direto para o endpoint OTLP do fornecedor. Preço por GB, evento ou host, então o volume de uma factory é arredondamento numa fatura existente e surpresa numa nova.

**Pontos de partida**: [Datadog Agent Observability](https://www.datadoghq.com/product/llm-observability/), [Grafana Cloud](https://grafana.com/pricing/), [Honeycomb](https://www.honeycomb.io/pricing), [SigNoz](https://signoz.io/pricing/) (open source).

**Verifique**: se a visão de agente é GA ou preview, quais harnesses têm guia de configuração e os volumes do nível gratuito.

## Tipo 4: Gateway de LLM com logging de requisições

**O que é**: um proxy entre o runner e o provedor de modelo que registra cada requisição e resposta, com roteamento, chaves, orçamentos e cache junto.

**Quando uma factory a escolhe**: o usuário quer limites de gasto por run ou um cofre de chaves único para vários runners, e o logging vem junto; ou o harness não tem exportação própria. Ele vê apenas chamadas de modelo, então combine com o Tipo 2 ou 3 para chamadas de ferramentas.

**Pontos de partida**: [LiteLLM Proxy](https://docs.litellm.ai/docs/proxy/logging) (open source, encaminha logs para Langfuse ou OTel), [Portkey](https://portkey.ai/pricing).

**Verifique**: preço por requisição no SaaS e se o produto ainda é desenvolvido ativamente (o Helicone entrou em modo de manutenção após uma aquisição, em 2026-10).

## Pesquisando mais

Verifique cada candidato contra as perguntas que decidem este slot:

1. **O runner ou o orchestrator já mostram o suficiente?** Compare o que o humano precisa (busca entre runs, custo por run, retenção) com o que a página de run ou o dashboard do sandbox oferece. Sim aqui significa um "nenhuma" deliberado.
2. **Como o harness do agente exporta traces?** Descubra qual dos cinco hooks ele suporta e qual o produto aceita. Confirme que chamadas de ferramentas chegam como spans e se prompts e saída de ferramentas exigem opt-in.
3. **É autogerenciável?** Licença, qual nível permite e sobre o que roda. Decisivo quando as transcrições precisam ficar internamente.
4. **Como é o custo?** A unidade de cobrança, o nível gratuito e uma estimativa por run com um span por chamada de ferramenta, multiplicado pelas runs por dia.
5. **Quanto tempo dura a retenção?** Dias guardados em cada nível, contra até quando o humano olha quando uma run dá errado.

**Onde as respostas moram**: a página de preços do fornecedor (unidades, níveis, retenção); a doc de integração do fornecedor para o harness específico; as próprias docs de monitoramento do harness (o que ele exporta, quais flags são beta); as convenções semânticas GenAI do OpenTelemetry; o repo do produto para licença e atividade de release; o changelog ou blog do fornecedor para mudanças de propriedade.

**O que fica desatualizado mais rápido**: limites e preços do nível gratuito; flags de beta e preview (exportação de traces do Claude Code, platform push do Console, visões de agente dos fornecedores); propriedade e status de manutenção; unidades de cobrança; dias de retenção; nomes de spans GenAI.
