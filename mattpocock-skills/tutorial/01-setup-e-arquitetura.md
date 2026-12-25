# Setup e arquitetura

A [visão geral](00-visao-geral.md) apresentou o projeto. Este capítulo tem outro objetivo: colocar a aplicação para rodar na sua máquina e mostrar onde cada decisão importante mora no código.

Ao terminar, você deve conseguir:

- verificar o JDK e rodar os testes sem instalar o Gradle manualmente;
- subir a aplicação e fazer uma requisição real;
- seguir uma requisição pelas camadas `web`, `service`, `persistence` e `domain`;
- explicar o esquema criado pelo Flyway;
- localizar o contrato de erro e os endpoints atuais;
- saber qual teste protege cada comportamento.

Todos os caminhos deste capítulo são relativos à raiz do monorepo, `C:\Users\danie\dev\matt-skills-ptbr`, salvo indicação contrária. Os comandos começam nessa raiz. A aplicação fica no subdiretório `app\`.

## 1. Pré-requisitos e verificação

Você precisa de apenas duas coisas: PowerShell no Windows e um JDK 25 instalável/detectável pelo Gradle. O Gradle em si vem pelo wrapper do projeto.

### 1.1 Por que o JDK 25 é obrigatório

O arquivo `app\build.gradle.kts` configura uma toolchain do Java:

```kotlin
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}
```

Toolchain significa: mesmo que o JVM que iniciou o Gradle seja outro, a compilação e os testes devem usar Java 25. O wrapper resolve a distribuição do Gradle — hoje `gradle-9.9.3-bin.zip`, declarada em `app\gradle\wrapper\gradle-wrapper.properties` —, mas ele não instala nem embute um JDK.

Este projeto também não configura download automático de JDK: o arquivo `app\settings.gradle.kts` declara apenas `pluginManagement` e o nome do projeto (`eventos`). Não há resolver de toolchains de terceiros ali. Portanto, tenha um JDK 25 instalado em local que o Gradle consiga descobrir: via `JAVA_HOME`, via `java` no `PATH` ou via instalação conhecida no sistema.

### 1.2 Confira a versão

A partir da raiz do monorepo, rode:

```powershell
java -version
(Get-Command java).Source
$env:JAVA_HOME
```

Saída esperada, em forma de exemplo (o número da revisão e o fornecedor variam conforme a distribuição instalada):

```text
openjdk version "25.0.5.1" 2026-11-17 LTS
OpenJDK Runtime Environment Temurin-25.0.5.1+2 (build 25.0.5.1+2-LTS)
OpenJDK 64-Bit Server VM Temurin-25.0.5.1+2 (build 25.0.5.1+2-LTS, mixed mode, sharing)
```

O ponto importante é a versão principal: `25`. Se `java -version` mostrar `17`, `21` ou outra versão, o `PATH` está apontando para um JDK antigo — ou ele aparece antes do JDK 25.

Se houver um JDK antigo no caminho, instale um JDK 25 e ajuste a sessão atual assim:

```powershell
$env:JAVA_HOME = "C:\caminho\para\o\jdk-25"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
```

Substitua o caminho pelo diretório-raiz do seu JDK 25, sem `\bin` no final. Para tornar a mudança permanente, ajuste `JAVA_HOME` e o `PATH` nas variáveis de ambiente do Windows e abra um PowerShell novo. Sem abrir uma sessão nova, o terminal antigo continua enxergando o ambiente anterior.

Na máquina usada para escrever este capítulo, `java -version` reportou um Temurin 25. A sua distribuição pode ser outra; o requisito é a versão 25, não o fornecedor.

### 1.3 Confira o wrapper sem instalar o Gradle

Entre em `app\` e pergunte a versão ao wrapper:

```powershell
Set-Location app
.\gradlew.bat --version
```

Saída esperada, em forma de exemplo:

```text
Gradle 9.9.3

Launcher JVM:  25.0.5.1 (Eclipse Adoptium 25.0.5.1+2-LTS)
Daemon JVM:    C:\caminho\para\o\jdk-25
OS:            Windows 11 10.0 amd64
```

Repare em duas coisas: `Gradle 9.9.3` corresponde ao `distributionUrl` do wrapper, e o JVM indicado é o 25. Esses são valores deste repositório e desta máquina de referência. Se o seu `Launcher JVM` mostrar uma versão diferente, volte ao passo 1.2 antes de compilar.

Você não precisa instalar Gradle pelo sistema, nem chamar um comando `gradle` solto. No Windows, use sempre `.\gradlew.bat`, a partir de `app\`.

## 2. Primeiro build e primeira execução

### 2.1 Rode os testes pela primeira vez

A partir de `app\`, execute:

```powershell
.\gradlew.bat clean test
```

O que esperar:

- `clean` apaga a saída anterior em `app\build\`;
- o Gradle compila o código com a toolchain Java 25;
- a tarefa `test` executa os testes de domínio e os de integração HTTP;
- ao final, em caso de sucesso, o console mostra `BUILD SUCCESSFUL`.

A primeira execução tende a ser a mais lenta: ela pode baixar a distribuição do Gradle e as dependências do Maven Central. As execuções seguintes reaproveitam cache local. Não há um tempo fixo a prometer — ele depende da máquina e da rede. O relatório HTML fica em:

```text
app\build\reports\tests\test\index.html
```

A partir de `app\`, você pode abri-lo com:

```powershell
Start-Process .\build\reports\tests\test\index.html
```

O relatório mostra, por classe de teste, quantos testes rodaram, falhas, testes ignorados e duração. Prefira esse relatório a decorar números: ele é gerado pela sua execução, na sua máquina.

### 2.2 Suba a aplicação

Em um terminal, a partir de `app\`, rode:

```powershell
.\gradlew.bat bootRun
```

A aplicação fica em primeiro plano nesse terminal. O arquivo `app\src\main\resources\application.properties` **não** define `server.port`; portanto vale a porta padrão do Spring Boot: **8080**. A base local é `http://localhost:8080`.

Enquanto o `bootRun` roda, use um **segundo terminal** para os comandos da próxima seção. Para encerrar a aplicação, volte ao terminal do `bootRun` e pressione `Ctrl+C`.

### 2.3 Requisição real de fumaça

Com a aplicação de pé, no segundo terminal, crie um evento. O JSON abaixo usa exatamente os nomes do DTO `EventoRequest` (`name`, `description`, `startsAt`, `endsAt`, `venue`) e datas no formato aceito pelos testes de integração:

```powershell
$body = @{
    name        = "Spring Summit"
    description = "Conferencia sobre Spring"
    startsAt    = "2026-12-10T20:00:00"
    endsAt      = "2026-12-10T23:00:00"
    venue       = "Centro de Convencoes"
} | ConvertTo-Json

$resposta = Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/events" `
    -ContentType "application/json" `
    -Body $body `
    -ResponseHeadersVariable cabecalhos

$resposta
$cabecalhos.Location
```

Resultado esperado:

- status `201 Created`;
- corpo `EventoResponse` com `id` numérico e os campos enviados;
- header `Location` no padrão `/api/events/<id>`.

Os textos do exemplo foram escritos sem acento de propósito: assim o comando não depende do encoding da sua sessão. O problema de acentos no console é tratado na seção 8.4.

Agora siga o `Location` recebido. Este é o contrato que os testes de integração também verificam:

```powershell
Invoke-RestMethod -Uri ("http://localhost:8080" + $cabecalhos.Location)
Invoke-RestMethod -Uri "http://localhost:8080/api/events"
```

A segunda chamada lista os eventos em ordem crescente de `id` — é a ordenação definida em `EventoService.findAll()` com `Sort.Direction.ASC` sobre `"id"`.

Crie também um lote para o evento criado. Os nomes abaixo são os do DTO `LoteRequest`:

```powershell
$loteBody = @{
    name          = "Lote 1"
    price         = 150.00
    totalQuantity = 100
    saleStart     = "2026-11-01T10:00:00"
    saleEnd       = "2026-12-09T23:59:00"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/events/$($resposta.id)/batches" `
    -ContentType "application/json" `
    -Body $loteBody
```

Na resposta, confira `availableQuantity` igual a `totalQuantity` (100). Isso não é coincidência: ao criar um lote, `Lote` inicializa a quantidade disponível com o total. Esse campo volta na seção 4.3.

Se uma chamada retornar `400` ou `404`, o PowerShell pode lançar exceção em vez de apenas imprimir o corpo. Nesses casos, inspecione o erro do `Invoke-RestMethod`; o corpo `ProblemDetail` está descrito na seção 5.2.

### 2.4 Encerrar e o papel de `--stop`

`Ctrl+C` no terminal do `bootRun` encerra a aplicação. Já `.\gradlew.bat --stop` encerra os **daemons** do Gradle — processos em segundo plano que mantêm cache e compilação quentes entre execuções.

Use `--stop` quando um build parecer travado, quando um daemon estiver segurando arquivos de `app\build\` ou quando você trocar o JDK no meio de uma sessão. Ele não substitui `Ctrl+C` para parar a aplicação: um `bootRun` em primeiro plano é encerrado no seu próprio terminal.

## 3. Arquitetura em camadas

O código principal fica em `app\src\main\java\br\dev\eventos\` e se organiza em quatro pacotes de produção, além da raiz:

```text
br.dev.eventos
  EventosApplication
  web/            controllers, ApiExceptionHandler, dto/
  service/        EventoService, LoteService, ReservaService
  persistence/    EventoRepository, LoteRepository, ReservaRepository
  domain/         Evento, Lote, Reserva, exceções e ValidationError
```

A classe `EventosApplication`, na raiz do pacote, só inicializa o Spring Boot com `@SpringBootApplication`. Tudo o resto é comportamento de negócio ou de transporte.

### 3.1 O fluxo de uma requisição

```mermaid
flowchart TD
    Cliente["Cliente HTTP"] --> Web["web: EventoController / LoteController / ReservaController"]
    Web --> Dto["web.dto: Request/Response"]
    Dto --> Service["service: EventoService / LoteService / ReservaService"]
    Service --> Domain["domain: Evento.create / Lote.create / Reserva.criar"]
    Service --> Persistence["persistence: JpaRepository"]
    Persistence --> Banco[("H2 em memoria")]
    Domain -.->|"exceções de domínio (400/404/409/410)"| Handler["web: ApiExceptionHandler"]
    Web -.->|"MethodArgumentNotValidException"| Handler
    Handler --> Problem["ProblemDetail RFC 9457"]
```

Leia o diagrama junto com um exemplo concreto: `POST /api/events/{eventId}/batches`.

1. `LoteController.create` recebe `eventId` do caminho e um `LoteRequest` anotado com `@Valid`.
2. O controller traduz DTO para parâmetros do serviço: ele não conhece JPA nem regra de negócio.
3. `LoteService.create`, dentro de `@Transactional`, carrega o `Evento` pelo `EventoRepository`. Se o evento não existir, lança `ResourceNotFoundException` antes de qualquer lote.
4. `Lote.create(evento, ...)` valida e normaliza os dados. Só então `LoteRepository.save` persiste o lote.
5. O controller monta `ResponseEntity.created` com `Location` e corpo `LoteResponse.from(lote)`.

Em uma criação de evento, o caminho é o mesmo sem a etapa de carregar o pai: `EventoController` → `EventoService` → `Evento.create` → `EventoRepository`.

Na criação de uma reserva, o caminho é `ReservaController` → `ReservaService.criar` → `decrementarDisponibilidade` no `LoteRepository` (o `UPDATE` condicional) → `Reserva.criar` → `ReservaRepository`. O controller apenas valida o corpo, delega e monta `201` com o `Location`.

O caminho de erro converge para `ApiExceptionHandler`, não espalhado pelos controllers. Exceções de domínio, erros de Bean Validation e erros do próprio Spring MVC viram `ProblemDetail` no mesmo formato.

### 3.2 Pacote por pacote

| Pacote | Responsabilidade | O que nunca deve morar ali |
|---|---|---|
| `web` | Receber HTTP, ligar anotações de mapping, disparar Bean Validation com `@Valid`, montar status e header `Location`, converter para DTOs | Regra de negócio, acesso direto a repositório, SQL/JPA, demarcação de transação |
| `web.dto` | Formato de entrada e saída; constraints de borda nos `Request` e conversão estática `from(...)` nos `Response` | Entidade de domínio vazando na resposta, consulta ao banco, regra entre campos que dependa do estado do negócio |
| `service` | Orquestrar o caso de uso em transação (`@Transactional`/`readOnly`), carregar agregados, decidir existência do recurso e chamar as fábricas de domínio | SQL manual, status HTTP, DTO, montagem de `ProblemDetail` |
| `persistence` | Acesso a dados via Spring Data JPA: `JpaRepository`, consultas derivadas por nome de método e `@Query` de atualização condicional (decremento e devolução de disponibilidade) | Decisão de negócio, exceção de domínio como fluxo normal, conhecimento de HTTP |
| `domain` | Entidades `Evento`, `Lote` e `Reserva` com invariantes nas fábricas `create(...)`/`criar(...)`; `ValidationError`, `DomainValidationException`, `ResourceNotFoundException`, `ReservationConflictException`, `ReservaExpiredException` | Anotação de controller, DTO web, dependência de `service` ou de `persistence` |

Alguns detalhes que o código já deixa explícitos:

- `EventoRepository` é apenas `JpaRepository<Evento, Long>`: as operações de salvar, buscar por id, listar e verificar existência vêm do Spring Data.
- `LoteRepository` acrescenta duas consultas derivadas (`findByEventoIdOrderByIdAsc` e `findByIdAndEventoId`) e duas atualizações com `@Query` nativa: `decrementarDisponibilidade`, condicional no saldo, e `devolverDisponibilidade`, usada no cancelamento e na expiração. O nome do método derivado é a consulta; nas atualizações, o SQL está na anotação.
- `ReservaRepository` tem a consulta `findVencidas` e a atualização condicional `alterarStatusSeAtual`, que devolve quantas linhas mudaram de estado.
- `Evento`, `Lote` e `Reserva` são entidades JPA mapeadas para `events`, `ticket_batches` e `reservations`, mas os construtores são privados e a criação passa pelas fábricas estáticas (`create(...)` em evento e lote, `criar(...)` em reserva), que validam antes de instanciar.
- As exceções de domínio são classes Java comuns em `domain`, sem Spring: `ResourceNotFoundException` carrega a mensagem `"<Recurso> com id ... não encontrad[o|a]"`; `DomainValidationException` carrega a lista de `ValidationError`; `ReservationConflictException` e `ReservaExpiredException` representam os conflitos de estado da reserva.
- `spring.jpa.open-in-view=false` está em `application.properties`. Na prática, o trabalho transacional fica dentro do `service`; a camada web não deve depender de uma sessão JPA aberta durante a serialização.

A divisão é propositalmente simples. `service` não contém SQL porque quem traduz método de repositório em consulta é o Spring Data. `controller` não contém invariante porque a mesma regra precisa valer também quando o caso de uso é chamado fora do HTTP — por exemplo, nos testes de domínio e na reserva, cuja regra de decremento condicional precisa valer em qualquer chamada ao serviço.

## 4. Modelo de dados

O esquema atual nasce de duas migrations versionadas já presentes no repositório:

```text
app\src\main\resources\db\migration\V1__create_events_and_batches.sql
app\src\main\resources\db\migration\V2__create_reservations.sql
```

A `V1` cria `events` e `ticket_batches`; a `V2` cria `reservations`. Este capítulo descreve o esquema completo, incluindo a reserva.

### 4.1 Diagrama entidade-relacionamento

```mermaid
erDiagram
    events {
        bigint id PK
        varchar name
        varchar description
        timestamp starts_at
        timestamp ends_at
        varchar venue
    }
    ticket_batches {
        bigint id PK
        bigint event_id FK
        varchar name
        decimal price
        int total_quantity
        int available_quantity
        timestamp sale_start
        timestamp sale_end
    }
    reservations {
        bigint id PK
        bigint batch_id FK
        int quantity
        varchar status
        timestamp created_at
        timestamp expires_at
    }
    events ||--o{ ticket_batches : "event_id"
    ticket_batches ||--o{ reservations : "batch_id"
```

Um evento tem zero ou muitos lotes. Um lote pertence a exatamente um evento: `event_id` é `NOT NULL` e é chave estrangeira para `events(id)`. Um lote tem zero ou muitas reservas. Uma reserva pertence a exatamente um lote: `batch_id` é `NOT NULL` e é chave estrangeira para `ticket_batches(id)`. No código Java, esses dois lados aparecem como `@ManyToOne` com `fetch = FetchType.LAZY` e `optional = false`: em `Lote.evento` e em `Reserva.lote`. `Evento` não mantém uma coleção de lotes, e `Lote` não mantém uma coleção de reservas; a navegação é sempre do filho para o pai.

Não há cascade nem exclusão em cascata declarados: nenhuma migration define `ON DELETE`, e as entidades não definem cascade. É por isso que os testes de integração limpam primeiro as reservas, depois os lotes e por último os eventos.

Detalhe de tipos: as migrations usam `BIGINT GENERATED BY DEFAULT AS IDENTITY` para os ids, `DECIMAL(12, 2)` para `price`, `VARCHAR(20)` para `status`, tamanhos máximos em `VARCHAR` (`200`, `2000`, `255`) e `TIMESTAMP` para datas e horários. O diagrama omite tamanhos/precisão para manter os nomes legíveis; o SQL é a fonte completa.

### 4.2 O que cada coluna protege

Em `events`:

| Coluna | Regra no banco |
|---|---|
| `id` | Chave primária gerada por identidade |
| `name` | `NOT NULL`, até 200 caracteres |
| `description` | Opcional, até 2000 caracteres |
| `starts_at`, `ends_at` | `NOT NULL`; CHECK garante `starts_at < ends_at` |
| `venue` | Opcional, até 255 caracteres |

Em `ticket_batches`:

| Coluna | Regra no banco |
|---|---|
| `id` | Chave primária gerada por identidade |
| `event_id` | `NOT NULL`, chave estrangeira `fk_ticket_batches_events` |
| `name` | `NOT NULL`, até 200 caracteres |
| `price` | `DECIMAL(12, 2) NOT NULL`, CHECK `price >= 0` |
| `total_quantity` | `NOT NULL`, CHECK `total_quantity > 0` |
| `available_quantity` | `NOT NULL`, CHECK entre 0 e `total_quantity` |
| `sale_start`, `sale_end` | `NOT NULL`, CHECK `sale_start < sale_end` |

Em `reservations`:

| Coluna | Regra no banco |
|---|---|
| `id` | Chave primária gerada por identidade |
| `batch_id` | `NOT NULL`, chave estrangeira `fk_reservations_ticket_batches` |
| `quantity` | `NOT NULL`, CHECK `quantity > 0` |
| `status` | `NOT NULL`, até 20 caracteres, CHECK entre `ACTIVE`, `CONFIRMED`, `CANCELLED` e `EXPIRED` |
| `created_at` | `NOT NULL` |
| `expires_at` | `NOT NULL`, CHECK `expires_at > created_at` |

As migrations também criam índices. A `V1` cria `ix_ticket_batches_event_id` sobre `ticket_batches(event_id)`, que atende a listar os lotes de um evento e buscar um lote dentro do seu evento. A `V2` cria `ix_reservations_batch_id`, `ix_reservations_status` e `ix_reservations_expires_at`, que atendem à busca por lote, à consulta por status e à varredura de vencidas.

Repare que o banco repete parte das regras do domínio: período válido, preço não negativo, total positivo, disponibilidade dentro do intervalo, quantidade de reserva positiva, status conhecido e expiração posterior à criação. Isso é defesa em profundidade. Mesmo que uma chamada futura furasse uma camada, o CHECK ainda rejeitaria o estado inválido — com um erro de integridade, é verdade, por isso as validações de borda e de domínio continuam sendo a primeira linha.

### 4.3 `available_quantity`: a fonte da verdade da disponibilidade

`available_quantity` é a quantidade ainda vendível do lote. O campo é a fonte da verdade da disponibilidade e hoje participa de dois fluxos:

- na criação de um lote, o construtor privado de `Lote` atribui `availableQuantity = totalQuantity`;
- na criação de uma reserva, `ReservaService.criar` chama `LoteRepository.decrementarDisponibilidade`, que executa `UPDATE ticket_batches SET available_quantity = available_quantity - :quantity WHERE id = :batchId AND available_quantity >= :quantity`;
- no cancelamento e na expiração, `devolverDisponibilidade` soma a quantidade de volta ao lote;
- `LoteResponse` expõe `availableQuantity` ao cliente, e os testes conferem o valor depois de cada operação.

O decremento é atômico no sentido literal. A verificação do saldo e a subtração acontecem na mesma instrução SQL, avaliada pelo banco com a linha do lote travada: não há leitura seguida de gravação, que é o padrão que permite duas requisições lerem o mesmo saldo e venderem além do total. O método devolve o número de linhas afetadas; `ReservaService.criar` interpreta zero linhas como "não havia saldo" e responde `409 Conflict` sem criar reserva. O CHECK `available_quantity >= 0` continua sendo a última rede, mas quem impede a corrida é o `WHERE available_quantity >= :quantity` dentro da transação.

A devolução segue a mesma ideia, aplicada ao status da reserva: `alterarStatusSeAtual` muda `ACTIVE` para `CANCELLED` ou `EXPIRED` em um `UPDATE` condicional e informa quantas linhas mudaram. Só quem conseguiu mudar o status devolve a quantidade, então cancelamento e expiração concorrentes não estornam duas vezes. Com reservas ativas, o invariante observável é `available_quantity + Σ quantity(ACTIVE) = total_quantity`.

### 4.4 Flyway, `validate` e H2 zerado

Em `application.properties`:

```properties
spring.flyway.enabled=true
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.url=jdbc:h2:mem:eventos;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=
```

Cada propriedade tem um papel:

- **Flyway habilitado**: na subida, o Flyway aplica as migrations versionadas de `db/migration` em ordem (`V1__create_events_and_batches.sql` e `V2__create_reservations.sql`). O histórico de aplicação é registrado nas tabelas de controle do próprio Flyway.
- **`ddl-auto=validate`**: o Hibernate não cria nem altera tabelas. Ele valida se o mapeamento das entidades (`events`, `ticket_batches`, `reservations`, colunas e tipos) corresponde ao esquema que o Flyway criou. Se você editar a entidade sem migration correspondente (ou vice-versa), a aplicação falha ao iniciar.
- **H2 em memória**: a URL `jdbc:h2:mem:eventos` cria um banco novo a cada processo. `DB_CLOSE_DELAY=-1` mantém esse banco vivo enquanto a aplicação estiver rodando, mesmo entre conexões. Ele não sobrevive ao encerramento: parar o `bootRun` e subir de novo devolve `events`, `ticket_batches` e `reservations` vazios, recriados pelas migrations.

Consequência prática: trate cada subida local como um ambiente limpo. Não espere que o evento criado no smoke test de ontem esteja lá hoje.

## 5. Decisões transversais

Quatro decisões aparecem em `application.properties` e nos pacotes de produção. Entender o porquê delas evita "corrigir" o código na direção errada.

### 5.1 Virtual threads

```properties
spring.threads.virtual.enabled=true
```

Com virtual threads habilitadas, as requisições tratadas pelo servidor web passam a executar em virtual threads em vez de ocuparem uma platform thread dedicada por requisição. Como o trabalho desta aplicação é majoritariamente bloqueante (esperar o banco responder), o ganho prático é poder atender muitas requisições simultâneas sem criar uma thread do sistema operacional para cada uma.

O que isso **não** muda:

- não muda as fronteiras transacionais: quem abre e confirma transação continua sendo o `@Transactional` do `service`;
- não muda o modelo de dados nem elimina corridas: duas virtual threads disputando o mesmo lote continuam disputando o mesmo contador;
- não significa acesso ao banco não bloqueante: a chamada ao JDBC continua bloqueante, só passa a custar muito menos enquanto espera.

Por que isso importa para o teste de concorrência da reserva? Porque ele pode disparar muitas requisições simultâneas sem que o servidor seja o primeiro gargalo por falta de threads. O gargalo passa a ser onde deve ser discutido: pool de conexões, transação e a regra de decremento condicional sobre `available_quantity`. A virtual thread barateia a simultaneidade; quem garante correção continua sendo banco e transação. `ReservaConcorrenciaTest` explora exatamente esse ponto, com 20 threads virtuais.

### 5.2 ProblemDetail (RFC 9457): um formato único de erro

Toda resposta de erro da API sai como `ProblemDetail`, no padrão RFC 9457 e com `Content-Type` compatível com `application/problem+json`. Os campos são:

| Campo | Significado neste projeto |
|---|---|
| `type` | URI do tipo de problema: `https://errors.eventos.dev/validation-error`, `https://errors.eventos.dev/resource-not-found`, `https://errors.eventos.dev/reservation-conflict` ou `https://errors.eventos.dev/reservation-expired` |
| `title` | Título legível: `"Requisição inválida"`, `"Recurso não encontrado"`, `"Conflito na reserva"` ou `"Reserva expirada"` |
| `status` | Código HTTP (`400`, `404`, `405`, ...) |
| `detail` | Mensagem específica do problema |
| `errors[]` | Presente apenas nos erros de validação: lista de `{field, message}` |

Exemplo de um `404` real do contrato, conferido nos testes de integração:

```json
{
  "type": "https://errors.eventos.dev/resource-not-found",
  "title": "Recurso não encontrado",
  "status": 404,
  "detail": "Evento com id 999999 não encontrado"
}
```

Quem produz esse formato é `web\...\ApiExceptionHandler` (`@RestControllerAdvice`), com precedência máxima (`@Order(Ordered.HIGHEST_PRECEDENCE)`). A ordem importa: o próprio comentário da classe explica que ela roda antes do handler automático do Spring Boot para não perder o contrato de `type`, `title` e `errors`.

O handler cobre seis origens, sem deixar exceção de validação escapar em outro formato:

- `DomainValidationException` e `MethodArgumentNotValidException` viram `400` com `errors[]`;
- `HttpMessageNotReadableException` (corpo malformado ou ausente) vira `400` com erro no campo `body`;
- `MethodArgumentTypeMismatchException` (parâmetro, por exemplo de caminho, com tipo inválido) vira `400` com o nome do parâmetro em `errors[]`;
- `ResourceNotFoundException` vira `404` sem `errors[]`;
- `ReservationConflictException` vira `409` com `type` `reservation-conflict`, sem `errors[]`;
- `ReservaExpiredException` vira `410` com `type` `reservation-expired`, sem `errors[]`.

Erros do próprio framework — rota inexistente, método não permitido, tipo de mídia não suportado, parâmetro ausente — também passam pelo mesmo handler. A propriedade abaixo cobre o que nasce dentro do Spring MVC:

```properties
spring.mvc.problemdetails.enabled=true
```

Na prática, o cliente nunca precisa adivinhar o formato: o erro é de validação (`400`, com `errors[]`), de recurso não encontrado (`404`), de conflito de reserva (`409`), de reserva expirada (`410`) ou um erro de requisição do framework convertido para o mesmo envelope. Um detalhe fiel ao código: o `405` (método não permitido) recebe `type` de `validation-error` e `title` `"Método não permitido"`. É o contrato atual, exercitado em `LoteApiIntegrationTest`.

### 5.3 Duas validações: borda e domínio

A pergunta certa não é "por que validar duas vezes?", e sim "o que cada camada protege?". As duas existem porque os pontos de entrada são diferentes.

**Bean Validation na borda** (`web.dto`): `EventoRequest`, `LoteRequest` e `ReservaRequest` são records com anotações como `@NotBlank`, `@Size(max = ...)`, `@NotNull`, `@DecimalMin`, `@Digits`, `@Positive`. Os controllers declaram `@Valid @RequestBody`, então um corpo fora dessas regras nem chega ao `service`. O `MethodArgumentNotValidException` resultante alimenta o `errors[]` do `ProblemDetail`. Essa camada protege o contrato HTTP: forma, presença e limites simples por campo, incluindo os tamanhos que correspondem às colunas do banco.

**Validação no domínio** (`Evento.create`/`Lote.create`/`Reserva.criar`): as fábricas revalidam nome em branco, campos obrigatórios, `price >= 0`, `totalQuantity > 0` e, principalmente, regras que envolvem mais de um campo — `startsAt < endsAt` no evento, `saleStart < saleEnd` no lote e `expiresAt > createdAt` na reserva. Ao contrário de parar no primeiro erro, elas acumulam todos os `ValidationError` e lançam um único `DomainValidationException` com a lista completa. O domínio também normaliza: remove espaços das bordas e converte texto opcional vazio (`description`, `venue`) em `null`. Bean Validation não faz essa normalização.

A sobreposição em regras simples (nome não vazio, preço válido) é intencional. Se um dia outro código chamar o `service` ou a fábrica sem passar pelo HTTP, a invariante continua de pé. E a terceira linha — os CHECKs do SQL — segura o banco mesmo se as duas primeiras falharem.

### 5.4 H2 em memória: vantagem e limite

Vantagem: zero infraestrutura. Você sobe a aplicação e roda todos os testes sem instalar banco, sem usuário, sem arquivo de configuração por ambiente. Para aprender e para teste local, isso é exatamente o necessário.

Limite: o H2 não reproduz todos os detalhes de um banco real usado em produção — dialecto SQL, comportamento de tipos, isolamento, concorrência e mensagens de erro diferem. Um teste verde no H2 prova o comportamento da aplicação contra um banco embutido; não prova que o mesmo SQL se comporta igual em outro banco. Aceite o H2 como ambiente de estudo e de teste rápido, não como garantia de produção. Este repositório, no estado atual, só configura H2.

## 6. Mapa dos endpoints

A tabela abaixo foi lida dos controllers reais: `EventoController` (`/api/events`), `LoteController` (`/api/events/{eventId}/batches`) e `ReservaController` (`/api/batches/{batchId}/reservations` e `/api/reservations/{id}`). Os `GET` retornam `200` implicitamente (o retorno direto do método); os `POST` montam `ResponseEntity.created` explicitamente, com `201`; o `DELETE` monta `204` sem corpo.

| Método | Caminho | Sucesso | Erros principais | Propósito |
|---|---|---|---|---|
| `POST` | `/api/events` | `201` + `Location: /api/events/{id}` | `400` validação | Criar evento (`EventoRequest` → `EventoResponse`) |
| `GET` | `/api/events` | `200` lista | — | Listar eventos em ordem de `id` |
| `GET` | `/api/events/{id}` | `200` evento | `404` se não existir | Buscar um evento |
| `POST` | `/api/events/{eventId}/batches` | `201` + `Location: /api/events/{eventId}/batches/{batchId}` | `400` validação; `404` evento inexistente | Criar lote dentro de um evento |
| `GET` | `/api/events/{eventId}/batches` | `200` lista (pode ser vazia) | `404` evento inexistente | Listar lotes do evento, em ordem de `id` |
| `GET` | `/api/events/{eventId}/batches/{batchId}` | `200` lote | `404` evento inexistente ou lote de outro evento | Buscar um lote dentro do seu evento |
| `POST` | `/api/batches/{batchId}/reservations` | `201` + `Location: /api/reservations/{id}` | `400` validação; `404` lote inexistente; `409` sem disponibilidade | Criar reserva (`ReservaRequest` → `ReservaResponse`) |
| `GET` | `/api/reservations/{id}` | `200` reserva | `404` inexistente; `410` expirada | Consultar reserva; se estiver vencida, expira de forma preguiçosa antes de responder `410` |
| `DELETE` | `/api/reservations/{id}` | `204` sem corpo | `404` inexistente; `409` confirmada; `410` expirada | Cancelar reserva e devolver a quantidade ao lote (idempotente para já cancelada) |

Observações que a tabela sozinha não mostra:

- Listar os lotes de um evento existente sem lotes retorna `200` com lista vazia. Lista vazia não é `404`: `404` significa "o evento pai não existe".
- Buscar um lote pelo id correto, mas sob o evento errado, retorna `404` com detalhe `"Lote com id ... não encontrado"`. A consulta é sempre `findByIdAndEventoId`: o lote só existe dentro do evento informado.
- Reservar em um lote com saldo insuficiente retorna `409` e não altera `available_quantity` nem cria reserva: o `UPDATE` condicional afeta zero linhas e o serviço lança `ReservationConflictException`.
- Repetir o `DELETE` em uma reserva já `CANCELLED` responde `204` de novo, sem devolver a quantidade outra vez. Reserva `CONFIRMED` responde `409`; reserva expirada responde `410`.
- Não há `PUT` nem `PATCH` em nenhum controller. `DELETE` existe apenas para a reserva. Um método não suportado sobre uma rota conhecida, como `PUT /api/events/1/batches`, retorna `405` em `ProblemDetail` — comportamento coberto por teste.
- Rota desconhecida, como `GET /api/rota-inexistente`, retorna `404` em `ProblemDetail` com `type` de recurso não encontrado.

### 6.1 O contrato do header `Location`

Nos três `POST`, o controller responde com `ResponseEntity.created(URI.create(...))`, onde a URI é relativa e usa os ids reais do recurso criado: `/api/events/{id}`, `/api/events/{eventId}/batches/{batchId}` e `/api/reservations/{id}`.

O header `Location` não é enfeite. Ele anuncia onde o cliente pode buscar o recurso que acabou de nascer. Para o contrato ser honesto, esse caminho precisa apontar para um recurso que a própria API serve: um `GET` no `Location` deve retornar `200` com o recurso criado.

Os testes de integração verificam as duas metades desse contrato: conferem o padrão do header com `header().string("Location", ...)` e depois fazem `GET` exatamente no valor recebido, esperando `200`. Se o `Location` apontasse para uma rota inexistente, o `201` até passaria despercebido por um teste raso — mas o cliente que seguisse o header quebraria. É por isso que o teste segue o header, e por isso o seu smoke test da seção 2.3 também seguiu.

## 7. Como ler os testes

Os testes estão espelhados nas camadas, em `app\src\test\java\br\dev\eventos\`:

```text
domain/  EventoTest, LoteTest, ReservaTest
web/     EventoApiIntegrationTest, LoteApiIntegrationTest, ReservaApiIntegrationTest, ReservaConcorrenciaTest
```

### 7.1 Testes de domínio: rápidos, sem Spring

`EventoTest`, `LoteTest` e `ReservaTest` chamam diretamente as fábricas `Evento.create(...)`, `Lote.create(...)` e `Reserva.criar(...)`. Não sobem contexto Spring, não abrem banco e não fazem requisição. Eles protegem:

- a normalização (espaços nas bordas removidos; texto opcional em branco virando `null`);
- cada invariante e o campo exato do erro, via `exception.errors()` extraindo `ValidationError::field`;
- a inicialização de `availableQuantity = totalQuantity` na criação do lote;
- as transições da reserva (`ACTIVE` para `CONFIRMED`, `CANCELLED` ou `EXPIRED`), a rejeição de transições a partir de estados terminais e o vencimento inclusivo em `expiresAt <= agora`.

Como rodam sem framework, são os primeiros a acusar uma quebra de regra. Quando um teste de domínio falha, a invariante do modelo mudou — a discussão é de negócio, não de HTTP.

### 7.2 Testes de integração web: o contrato inteiro

`EventoApiIntegrationTest`, `LoteApiIntegrationTest` e `ReservaApiIntegrationTest` usam `@SpringBootTest` com `@AutoConfigureMockMvc`. Eles sobem o contexto completo — controllers, serviços, JPA, Flyway, H2 — mas exercitam a API pelo `MockMvc`, sem abrir socket na porta 8080. Por isso um teste de integração não disputa a porta com um `bootRun` seu: ele não escuta rede.

Eles protegem o que o teste de domínio não enxerga:

- status corretos (`201`, `200`, `204`, `400`, `404`, `405`, `409`, `410`);
- header `Location` honesto (ver seção 6.1);
- formato `ProblemDetail` completo, incluindo `errors[]` e os tipos `reservation-conflict` e `reservation-expired`;
- regras de borda do Bean Validation nos DTOs;
- a fiação real de transação, persistência e migrations;
- o efeito sobre `available_quantity`: decremento ao reservar, devolução no cancelamento e na expiração preguiçosa, cada um uma única vez.

### 7.3 Por que integração não usa `@Transactional` na classe

As classes de integração deixam um comentário na limpeza do banco, e ele é a regra do projeto:

```java
// Sem @Transactional na classe: cada requisicao atravessa as fronteiras reais de transacao da aplicacao.
// O banco em memoria e limpo antes de cada teste para manter os testes independentes entre si.
```

Se a classe de teste fosse transacional, o teste inteiro rodaria dentro de uma transação que nunca confirma. Isso mascararia justamente o que o teste de integração quer provar: que o `@Transactional` do `service` abre, trabalha e confirma sozinho, e que cada requisição persiste de verdade, inclusive para a requisição seguinte.

Em troca, a limpeza é manual: um `@BeforeEach` chama `deleteAll()` primeiro em `reservaRepository`, depois em `loteRepository` e por último em `eventoRepository` — a ordem importa por causa das chaves estrangeiras. Repare ainda que os testes não presumem um `id` fixo: eles leem o id da resposta ou do `Location` (com `JsonPath.read`). Apagar as linhas não reinicia a sequência de identidade do H2, e um teste que assumisse `id = 1` seria frágil.

### 7.4 Rodar um teste específico

A partir de `app\`:

```powershell
.\gradlew.bat test --tests "*LoteApiIntegrationTest*"
```

E, para um método:

```powershell
.\gradlew.bat test --tests "*LoteApiIntegrationTest.createsBatchWith201AndLocation"
```

O filtro aceita padrão com `*`. Sem filtro, `.\gradlew.bat test` roda domínio e integração juntos. Depois de qualquer execução, o relatório atualizado fica em `app\build\reports\tests\test\index.html`.

### 7.5 O teste de concorrência

`ReservaConcorrenciaTest` é um teste de integração, não de domínio: ele prova a regra de decremento sob disputa real. O cenário é um lote com 5 ingressos e 20 tarefas simultâneas, cada uma tentando `POST` de 1 ingresso:

- o executor é `Executors.newVirtualThreadPerTaskExecutor()`;
- dois `CountDownLatch` sincronizam a largada, para que as 20 requisições comecem juntas, sem `sleep`;
- cada requisição passa pelo `MockMvc` e pelas fronteiras reais de transação do serviço; a classe não usa `@Transactional`;
- os timeouts das esperas são generosos (30 segundos para a largada e 60 para cada resultado).

Ao final, o teste verifica o que a corrida deveria produzir: exatamente 5 respostas `201` e 15 respostas `409`, `availableQuantity` igual a zero e nunca negativa, e 5 reservas `ACTIVE` cuja soma de `quantity` é 5. É a diferença entre "o SQL parece condicional" e "20 chamadas concorrentes não venderam além do estoque". Rodá-lo sozinho:

```powershell
.\gradlew.bat test --tests "*ReservaConcorrenciaTest*"
```

O teste prova o comportamento contra o H2. Como a seção 5.4 observa, isso não é garantia de que outro banco terá o mesmo plano de execução; a garantia de correção vem da instrução condicional, e o teste confirma o efeito observável neste ambiente.

## 8. Problemas comuns

### 8.1 JDK errado

- **Sintoma**: o build falha ao procurar toolchain, ou `java -version` mostra uma versão diferente de 25.
- **Causa**: só há um JDK antigo detectável, ou o `PATH`/`JAVA_HOME` da sessão aponta para ele. O wrapper baixa o Gradle, não o JDK, e este projeto não configura download automático de JDK.
- **Correção**: instale um JDK 25, ajuste `JAVA_HOME` e a ordem do `PATH` (seção 1.2), abra um terminal novo, confirme com `java -version` e, se a troca foi no meio do trabalho, recarregue os daemons com `.\gradlew.bat --stop`.

### 8.2 Porta ocupada

- **Sintoma**: o `bootRun` falha ao iniciar o servidor web com erro de porta já em uso, tipicamente a 8080.
- **Causa**: outra instância da aplicação ou outro programa já está escutando na porta padrão. Lembre que `application.properties` não define `server.port`: 8080 é o padrão do Spring Boot.
- **Correção**: encerre a outra instância com `Ctrl+C` no terminal dela. Para descobrir o dono da porta no PowerShell:

```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen |
    Select-Object LocalPort, OwningProcess
Get-Process -Id <pid>
```

Se preferir manter a outra aplicação de pé, suba esta em outra porta e ajuste as URLs do smoke test:

```powershell
.\gradlew.bat bootRun --args="--server.port=8081"
```

### 8.3 Build travado

- **Sintoma**: `test` ou `bootRun` para de avançar, ou falha com arquivo em uso em `app\build\`.
- **Causa**: daemon do Gradle preso, outro build simultâneo sobre o mesmo `app\`, ou uma primeira execução ainda baixando distribuição e dependências pela rede.
- **Correção**: na primeira execução, aguarde o download terminar — o console avisa. Com um build realmente travado, encerre o terminal, rode `.\gradlew.bat --stop` para derrubar os daemons, feche outros terminais/IDE que estejam usando o mesmo `app\build\` e rode uma única vez: `.\gradlew.bat clean test`. Não apague `.gradle` ou `build` enquanto um processo Gradle estiver ativo.

### 8.4 Encoding do console no Windows

- **Sintoma**: acentos aparecem corrompidos na saída do terminal ou do PowerShell, por exemplo em mensagens com "não", "inválida" ou "Conferência".
- **Causa**: a sessão está em uma codepage legada do Windows, enquanto Java e os arquivos do projeto trabalham em UTF-8. O código está certo; a exibição é que quebra.
- **Correção**: ajuste a sessão atual antes de rodar comandos:

```powershell
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
```

Isso vale para a sessão: um terminal novo pode voltar ao padrão anterior. É também por isso que o smoke test da seção 2.3 evitou acentos no JSON digitado.

### 8.5 Testes aparentemente "passando" por cache

- **Sintoma**: você alterou código, rodou `.\gradlew.bat test` e viu sucesso rápido demais, sem execução nova no relatório.
- **Causa**: o Gradle reaproveitou resultados anteriores quando nada relevante mudou na percepção dele — ou você está olhando um relatório gerado por uma execução antiga.
- **Correção**: force uma execução limpa e confira a data do relatório:

```powershell
.\gradlew.bat clean test
Start-Process .\build\reports\tests\test\index.html
```

`clean` remove `app\build\`, incluindo o relatório velho. Se o relatório mostrar uma data/hora anterior à sua execução, ele não é o relatório dela.

## 9. Antes do próximo capítulo

Você deve conseguir, sem consultar o código:

1. dizer por que `java -version` precisa mostrar 25 antes de qualquer build;
2. subir a aplicação, criar um evento, seguir o `Location`, criar um lote e reservar ingressos;
3. apontar onde moram a regra de período válido, a consulta ao banco e o formato do erro;
4. explicar como `available_quantity` é decrementado de forma condicional e por que cancelamento e expiração devolvem a quantidade no máximo uma vez.

Com esse mapa em mãos, o capítulo 02 percorre o fluxo completo de uma operação ponta a ponta, com o tempo de cada camada.
