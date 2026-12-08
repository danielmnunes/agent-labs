---
name: no-prose
description: "Audite prosa sem estrutura voltada a agentes, substitua regras imponíveis por código, tipos, lints e testes, e pode o texto restante por ablação cega. Use para /no-prose."
disable-model-invocation: true
---

# Sem prosa

Audite texto sem estrutura voltado a agentes no escopo, substitua regras imponíveis por código executável, tipos, lints ou testes, e mantenha só a prosa que prova o valor sob ablação cega.

O escopo padrão é a raiz do repositório, ou os diretórios e arquivos que quem chamou nomeia.

## 1. Inventarie e classifique

Liste todo arquivo sem estrutura voltado a agentes no escopo, inclusive `AGENTS.md`, `CLAUDE.md`, `.cursor/rules/**`, `.cursor/skills/**`, e docs de arquitetura ou de spec. Para auditorias de vários arquivos, registre o tamanho em bytes de cada arquivo e o total de bytes antes e depois das edições. Classifique cada afirmação individual, não só arquivos inteiros, em reafirma código ou tipos, imponível de forma mecânica, ou chamada de julgamento irredutível.

## 2. Imponha primeiro e apague prosa morta

Aplique a skill **principle-encode-lessons-in-structure** antes de ablar qualquer prosa.

1. Apague afirmações que reafirmam código, tipos, scripts de pacote, ou regras que um linter ou checagem de compilador existente já impõe.
2. Converta as afirmações restantes imponíveis de forma mecânica no escopo em tipos, APIs tipadas, lints cuja mensagem de erro nomeia o substituto, ou testes. Verifique que cada checagem nova falha numa violação real, depois apague por completo a prosa substituída. Nunca deixe prosa duplicada ao lado da checagem.
3. Nunca apague uma regra operacional, de runtime ou de segurança com base num esboço especulativo de código que você não inspecionou nem editou. Mantenha cercas operacionais, de risco e de política até existir código real que impõe e passa na verificação.
4. Encolha arquivos raiz sempre ligados, como `AGENTS.md` e `CLAUDE.md`, aos sobreviventes concisos que checagens não pegam. Mantenha chamadas de julgamento específicas da tarefa em skills sob demanda ou regras com escopo de caminho, em vez de movê-las para arquivos raiz sempre ligados.

Se zero prosa sobrevive ao passo 2, ou se você está revisando um único arquivo curto cujos únicos sobreviventes são cercas operacionais ou de política concisas e não codificáveis, pare aqui e responda de forma concisa sem acrescentar uma seção de ablação nem cerimônia de contagem de bytes. Quando quem chamou só pediu uma auditoria e arquivos podados através de vários docs, feche com um ponteiro breve de próximo passo para o passo 3 da prosa sobrevivente, em vez de encher a resposta com um plano não rodado.

## 3. Rode um eval de ablação cega na prosa sobrevivente

Siga o [playbook Eval](../poteto-mode/playbooks/eval.md) da skill **poteto-mode** para higiene de cegamento e de nota sempre que restar prosa sobrevivente a justificar.

1. Escolha 1 ou 2 tarefas reais representativas do repositório, cada uma com uma rubrica objetiva e testes automatizados de estresse ou de sonda.
2. Pré-registre a regra de poda antes de rodar qualquer braço. Por exemplo, derrube o conjunto de texto maior a menos que a mediana dele vença o conjunto menor por pelo menos 2 pontos sem regressões de sonda.
3. Rode 3 réplicas isoladas e novas por condição em commits limpos que diferem só no texto sob teste:
   - A condição A tem as instruções e skills atuais completas.
   - A condição B tem só instruções de domínio.
   - A condição C tem só instruções raiz mínimas, com zero skills e zero docs extras.
4. Audite o transcript cru de toda rodada em busca de aberturas reais de arquivo e vazamentos. Distinga arquivos que o agente de fato abriu de arquivos que só estavam no system prompt, e sinalize qualquer leitura entre condições de histórico do git, branches irmãs ou outras rodadas.
5. Gradue só diffs cegos e artefatos construídos. Tire nomes de branch, SHAs de commit e notas de agente antes de graduar. Pontue com testes de sonda automatizados mais um modelo juiz separado de outro vendor, contrabalançando a ordem para comparações pareadas.

## 4. Reporte, pode pela regra e codifique falhas

1. Reporte o placar através das condições A, B e C com medianas, variação das réplicas, taxas de aprovação das sondas, e tamanhos em bytes antes e depois.
2. Liste todo doc e skill que nunca foi aberto, todo vazamento ou defeito de cegamento encontrado em transcripts ou artefatos, e todo caso em que texto extra ajudou ou atrapalhou.
3. Apague todo doc, regra ou skill que falha a regra de poda pré-registrada. Nunca racionalize manter prosa que não atingiu a barra.
4. Converta todo modo de falha recorrente visto através das réplicas num teste, tipo ou lint, em vez de acrescentar prosa nova.
