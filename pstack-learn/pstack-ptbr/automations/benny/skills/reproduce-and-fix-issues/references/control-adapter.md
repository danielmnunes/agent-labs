# Contrato do adaptador de controle

O Benny não sabe iniciar nem operar todo app. O usuário precisa configurar uma skill ou um adaptador de controle que implemente este contrato para o app de destino.

Defina o nome da skill em `control.skill_name`.

Defina o caminho do mapa de funcionalidades preenchido, voltado ao usuário, em `control.feature_map_path`. Copie e preencha [`feature-map.example.md`](./feature-map.example.md) fora de `.cursor/automations/benny/` em vez de editar o exemplo copiado.

Se a skill, o mapa de funcionalidades ou uma capacidade obrigatória estiver ausente, ambígua ou incompleta, o trabalho de reprodução e fix deve falhar fechado.

## Capacidades obrigatórias

### Subir

Inicie a revisão do app pedida no ambiente de teste pedido.

Entrada:

- Repositório e revisão
- Modo de build ou de inicialização
- Requisitos de workspace, conta, fixture e estado da funcionalidade
- Diretório de artefatos
- Caminho do mapa de funcionalidades preenchido

Retorno:

- Identificador da sessão
- Como o adaptador confirmou o app e o ambiente corretos
- Marcadores estáveis do app
- Detalhes do processo ou alvo em execução necessários às chamadas seguintes
- Qualquer capacidade ausente

O adaptador precisa distinguir o app de destino de uma janela, um shell ou uma instância de produção parecidos.

### Operar a UI

Execute ações reais de usuário:

- Clicar
- Digitar
- Pressionar teclas
- Rolar
- Arrastar
- Redimensionar
- Navegar pelos controles do app

Prefira roles, labels e seletores estáveis. Use coordenadas somente depois de um screenshot recente.

Retorne cada ação e a mudança de estado observada.

Não defina estado interno, não chame métodos ocultos do app, não escreva direto no armazenamento nem injete mudanças no DOM para criar o sintoma.

### Operar funcionalidades e estados mapeados

Leia a seção relevante do mapa antes de operar o app.

O adaptador precisa oferecer meios de:

- Navegar por toda funcionalidade mapeada pelo caminho visível ao usuário.
- Invocar os nomes de ação do adaptador listados para a funcionalidade.
- Interagir com os estados default, hover, focus-visible, active, disabled, loading, empty, error, selected, open, expanded e os específicos da funcionalidade, quando se aplicarem.
- Preparar um estado por meio de dados de fixture seguros, permissões, flags, respostas de serviço ou controles de teste suportados.
- Redefinir a funcionalidade para uma segunda tentativa de reprodução independente.
- Capturar o screenshot, o vídeo e a conferência somente leitura indicados no mapa.

Use roles, nomes acessíveis, relações ARIA, marcadores estáveis de componente e atributos de dados nomeados pelo propósito. Nunca use classes CSS ou StyleX geradas, hashes dinâmicos, índices de filhos nem posição frágil no DOM.

Preparar uma precondição não é permissão para injetar o sintoma relatado. A reprodução em si ainda precisa vir de interação real de usuário.

### Inspecionar estado

Leia o estado para confirmar o que a UI mostra.

Exemplos:

- Árvore de acessibilidade
- DOM ou hierarquia de views
- Estado do processo
- Logs locais
- Status de requisições de rede
- Estado de debug exposto pelo app

A inspeção é somente leitura. Se uma consulta altera o estado, ela pertence a `operar a UI` e precisa representar uma ação real de usuário.

### Screenshot

Capture o estado atual do app em um caminho pedido.

Retorne:

- Caminho do arquivo
- Horário da captura
- Marcador do app ou título da janela
- Descrição curta do que deve estar visível

O screenshot precisa mostrar o suficiente da moldura do app para provar que o app correto está sendo testado.

### Gravação

Inicie e pare uma gravação de tela em torno do caminho completo de reprodução.

Retorne:

- Caminho do arquivo
- Horários de início e fim
- Janela ou região capturada
- Se áudio ou sobreposições sensíveis foram omitidos

A gravação precisa mostrar o estado final discriminante, não apenas o setup ou uma tela de carregamento.

### Limpeza

Pare os processos e sessões criados pelo adaptador.

Remova o que for descartável:

- Perfis de navegador ou de app
- Workspaces temporários
- Contas de teste ou fixtures, quando criadas pelo adaptador
- Portas de debug e túneis
- Capturas que passaram da janela de retenção

Retorne o que foi parado, removido, mantido ou deixado para uma pessoa.

A limpeza não pode apagar trabalho do usuário.

## Comportamento do adaptador

O adaptador precisa:

- Reportar as capacidades antes de a reprodução começar.
- Reportar quais seções do mapa consegue operar e quais estão bloqueadas.
- Usar as mesmas entradas de ambiente nos builds de baseline e corrigido.
- Expor falhas de inicialização como falhas.
- Limitar as retentativas.
- Manter segredos fora de logs e artefatos.
- Manter as capturas fora do repositório.
- Suportar um estado novo ou redefinido entre as duas tentativas de reprodução.
- Evitar mudanças em produção, a menos que o usuário tenha configurado explicitamente uma ação de teste segura.

## Tradução de ambiente

Antes de declarar um bloqueio de ambiente, reformule o defeito sem substantivos específicos de plataforma e pergunte se o mesmo comportamento pode ser testado com segurança no ambiente disponível.

Exemplos:

- Um navegador citado pelo nome pode significar qualquer navegador externo.
- Uma tecla citada pode significar o atalho configurado.
- Um host remoto citado pode significar um destino remoto lento ou desconectado.

Use uma tentativa traduzida somente quando ela testar o mesmo comportamento subjacente. Rotule-a como evidência traduzida. Não a chame de reprodução exata quando o ambiente ausente fizer parte do defeito.

Prompts de hardware, diálogos de permissão do sistema operacional, APIs exclusivas de dispositivo e estados de conta indisponíveis podem ser bloqueios reais.

## Checagem de setup

Antes de habilitar a automação de reprodução, rode uma checagem inofensiva do adaptador:

1. Suba o app.
2. Confirme o marcador estável do app.
3. Carregue uma seção preenchida do mapa de funcionalidades.
4. Navegue até essa funcionalidade pelo caminho do usuário.
5. Exercite um estado descartável por ações mapeadas do adaptador.
6. Inspecione o estado resultante.
7. Capture um screenshot.
8. Grave um clipe curto.
9. Limpe.

Habilite o trabalho de reprodução somente quando os nove passos tiverem sucesso sem nenhuma postagem no canal de origem do Slack.
