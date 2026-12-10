# Tools Payments API

API REST de pagamentos de cartão de crédito para o Tools Java Challenge. Ela cria (autoriza) pagamentos, estorna (cancela) e consulta transações, seguindo o contrato JSON do enunciado.

O projeto usa Java 21 e Spring Boot 3, com a lógica de negócio isolada do framework (Clean Architecture / Ports & Adapters), validação em dois níveis, tratamento de erros centralizado, logs com `traceId` e 34 testes automatizados.

## O que a API faz

- **Pagamento:** cria a transação e devolve NSU, código de autorização e status.
- **Estorno:** consulta por ID e devolve a transação com `status = CANCELADO`.
- **Consulta:** lista todas as transações ou busca uma por ID, no mesmo formato do retorno de pagamento.

O enunciado diz que não é preciso persistir em banco, então os dados ficam em memória. Explico essa escolha mais adiante.

## Stack

- Java 21
- Spring Boot 3.3.5 (Spring Web)
- Bean Validation / Hibernate Validator
- springdoc-openapi (Swagger UI)
- Maven com wrapper (`./mvnw`)
- JUnit 5, Mockito, AssertJ e MockMvc
- SLF4J + Logback

## Arquitetura

Segui Clean Architecture / Ports & Adapters. A regra principal é que as dependências apontam para dentro, em direção ao domínio. As regras de negócio não conhecem Spring, banco, JSON nem HTTP.

```
                    +---------------------------------------------------+
                    |                   INFRASTRUCTURE                   |
                    |   web (controller, DTOs, mapper, exceptions)       |
                    |   persistence (in-memory), authorization, config   |
                    |                                                   |
        HTTP  --->  |   +-------------------------------------------+   |
                    |   |               APPLICATION                 |   |
                    |   |   port/in (use cases)                     |   |
                    |   |   usecase (services)                      |   |
                    |   |   port (GeradorAutorizacao)               |   |
                    |   |                                           |   |
                    |   |   +-----------------------------------+   |   |
                    |   |   |              DOMAIN               |   |   |
                    |   |   |  model / enums / exceptions       |   |   |
                    |   |   |  port (TransacaoRepository)       |   |   |
                    |   |   +-----------------------------------+   |   |
                    |   +-------------------------------------------+   |
                    +---------------------------------------------------+
```

Camadas:

- `domain`: entidades, objetos de valor, enums, exceções e as portas (interfaces). Não depende de nada externo.
- `application`: casos de uso que orquestram o domínio (criar, estornar, consultar).
- `infrastructure`: adaptadores, ou seja, controllers, DTOs, mapper, persistência em memória, geração de autorização, handler de erros e configuração do Swagger.

Portas:

- **Saída:** `domain.port.TransacaoRepository` (definida pelo domínio, implementada por `InMemoryTransacaoRepository`) e `application.port.GeradorAutorizacao` (implementada por `RandomGeradorAutorizacao`).
- **Entrada:** `application.port.in.*UseCase`, implementadas pelos `*Service`. O controller depende dessas interfaces, não das classes concretas.

## Estrutura de pacotes

```
src/main/java/com/tools/payments
├── PaymentsApplication.java
├── domain
│   ├── model        (Transacao, Descricao, FormaPagamento)
│   ├── enums        (StatusTransacao, TipoPagamento)
│   ├── exception    (DomainException e exceções específicas)
│   └── port         (TransacaoRepository)
├── application
│   ├── command      (CriarPagamentoCommand)
│   ├── port
│   │   ├── GeradorAutorizacao.java
│   │   └── in       (Criar/Estornar/ConsultarPagamentoUseCase)
│   └── usecase      (Criar/Estornar/ConsultarPagamentoService)
└── infrastructure
    ├── authorization  (RandomGeradorAutorizacao)
    ├── persistence    (InMemoryTransacaoRepository)
    ├── config         (OpenApiConfig)
    └── web
        ├── PagamentoController.java
        ├── dto        (request/response)
        ├── mapper     (PagamentoMapper)
        ├── exception  (ApiError, GlobalExceptionHandler, RequisicaoInvalidaException)
        └── filter     (TraceIdFilter)
```

## Modelo de domínio

- `Transacao`: raiz de agregado e entidade, com identidade pelo `id`. É imutável e concentra a regra de estorno. Só permite estornar se o status for `AUTORIZADO`; se já estiver `CANCELADO`, lança `TransacaoJaCanceladaException`; se estiver `NEGADO`, lança `TransacaoNaoAutorizadaException`.
- `Descricao`: objeto de valor imutável com valor, data/hora, estabelecimento, NSU, código de autorização e status. O método `cancelar()` tem visibilidade de pacote, então só a `Transacao` consegue disparar o cancelamento.
- `FormaPagamento`: objeto de valor imutável com tipo e parcelas. Garante que `parcelas` seja um inteiro maior que zero.
- `StatusTransacao`: `AUTORIZADO`, `NEGADO` e `CANCELADO`.
- `TipoPagamento`: `AVISTA`, `PARCELADO_LOJA` e `PARCELADO_EMISSOR`, com conversão do texto do contrato, inclusive `"PARCELADO LOJA"` que tem espaço.

As exceções de negócio estendem `DomainException`: `TransacaoNaoEncontradaException`, `TransacaoJaExistenteException`, `TransacaoJaCanceladaException`, `TransacaoNaoAutorizadaException`, `TipoPagamentoInvalidoException` e `ParcelasInvalidasException`.

## Decisões e o porquê

### Por que Clean Architecture / Ports & Adapters

O desafio valoriza padrões de projeto e o enunciado sugere pensar em algo reaproveitável. Isolar o domínio me dá três benefícios concretos: testar regra de negócio sem subir Spring nem banco, trocar persistência sem mexer nas regras e deixar clara a fronteira entre negócio e infraestrutura.

### Domínio sem anotações de framework

O pacote `domain` não importa Spring, JPA nem Jackson. Assim consigo instanciar e testar as regras direto, com `new Transacao(...)`, sem contexto. Spring e banco são detalhes de infraestrutura, então não fazem sentido no núcleo do negócio.

### Entidade de domínio e a ausência de `@Entity`

Existem dois conceitos diferentes que costumam se misturar. Entidade de domínio é um objeto com identidade, e a `Transacao` é uma delas (o `equals`/`hashCode` é pelo `id`). Já `@Entity` é anotação de persistência do JPA. Como não há banco, ela não existe aqui.

Se houvesse banco, o caminho em Clean seria não sujar o domínio: criar uma `TransacaoJpaEntity` com `@Entity` na infraestrutura, um repositório Spring Data e um mapper entre a entidade JPA e o modelo de domínio.

### Por que memória e não banco/H2

O enunciado é explícito ao dizer que não há necessidade de banco. Seguindo essa orientação, usei um `ConcurrentHashMap` atrás da porta `TransacaoRepository`. É simples, thread-safe e não adiciona dependência.

A unicidade do `id` é garantida de forma atômica com `putIfAbsent` (método `salvarSeAusente` da porta), em vez de um "existe?" seguido de "salvar", que teria corrida entre requisições concorrentes com o mesmo `id`. Em banco, o equivalente seria uma constraint `UNIQUE`/`PRIMARY KEY` com tratamento do erro de duplicidade.

H2 exigiria JPA/Hibernate, mapeamentos, schema e mais configuração para resolver algo que não foi pedido. Além disso, H2 em memória também perde os dados ao reiniciar, então o ganho real seria só de aparência. Como a persistência está atrás de uma porta, migrar para JPA/PostgreSQL depois é uma mudança localizada na infraestrutura, sem tocar no domínio.

### Validação em dois níveis

São responsabilidades diferentes, não duplicação:

- **Entrada (formato):** os DTOs usam Bean Validation (`@NotBlank`, `@Pattern`, `@Valid`) para barrar dados inválidos do cliente com `400` e mensagem por campo. É onde valido formato de cartão e de data.
- **Invariantes (negócio):** os construtores do domínio garantem que nunca exista um objeto inválido, venha ele de onde vier. Exemplos: valor maior que zero, NSU obrigatório quando a transação está autorizada, parcelas maior que zero.

Na prática, o DTO é a primeira barreira e o domínio é a garantia final. Qualquer outro chamador, como um job ou uma fila, também fica protegido.

### Exceções e status HTTP

O `GlobalExceptionHandler` (`@RestControllerAdvice`) converte as exceções em um corpo de erro padrão (`ApiError`), sempre com o `traceId`:

| Exceção | HTTP |
|---|---|
| `TransacaoNaoEncontradaException` | `404` |
| `TransacaoJaExistenteException` / `TransacaoJaCanceladaException` | `409` |
| `TransacaoNaoAutorizadaException` / `TipoPagamentoInvalidoException` / `ParcelasInvalidasException` | `422` |
| `MethodArgumentNotValidException` (Bean Validation) | `400` com lista de campos |
| `RequisicaoInvalidaException` (valor/data não parseável) | `400` |
| `HttpMessageNotReadableException` | `400` |
| `NoResourceFoundException` | `404` |
| `HttpRequestMethodNotSupportedException` | `405` |
| `HttpMediaTypeNotSupportedException` | `415` |
| Qualquer outra `Exception` | `500`, sem expor detalhes internos |

### Rastreabilidade

O `TraceIdFilter` lê o cabeçalho `X-Trace-Id` ou gera um `UUID`, coloca no MDC, devolve no header da resposta e o Logback imprime em todas as linhas de log. Cada camada registra entrada/saída em `INFO` e problemas em `WARN`/`ERROR`, o que permite acompanhar uma requisição de ponta a ponta.

### Mapper manual no lugar de MapStruct

O mapeamento aqui não é cópia de campo por campo. Envolve converter texto em `BigDecimal`, texto em `LocalDateTime` com padrão e texto em enum com valor que tem espaço. Com MapStruct eu ainda escreveria métodos customizados e configuraria annotation processing, com pouco ganho para quatro DTOs. O `PagamentoMapper` explícito é simples de ler e testar. MapStruct passaria a valer a pena se a API crescesse bastante.

### Detalhes de modelagem

- Dinheiro como `BigDecimal` no domínio, nunca `double`. Na resposta vira string com duas casas, como `"500.50"`, para casar com o contrato.
- `id` como `String`. O `id` é um identificador (a identidade da transação), não um valor numérico com que eu vá fazer cálculo. Manter como texto preserva zeros à esquerda e prefixos, casa direto com o contrato (`"id": "100023568900001"`) e evita perda de precisão de número grande quando o JSON é lido por clientes como o JavaScript, que não representam com segurança inteiros acima de 2^53. A alternativa seria `Long`, mas isso amarraria o modelo a um formato específico e obrigaria conversão. Como o enunciado só exige que o `id` seja único, não imponho formato: ele é obrigatório e a unicidade é garantida no caso de uso.
- `parcelas` como `String`, porque o contrato manda `"1"`. O DTO valida o formato e o domínio converte para inteiro e exige que seja positivo.
- `tipo` como enum com valor textual, para representar `"PARCELADO LOJA"` sem gambiarra.
- Data com `ResolverStyle.STRICT`, então `31/02/2021` é rejeitada com `400` em vez de virar `28/02` silenciosamente.

### Geração de NSU e código de autorização

O `GeradorAutorizacao` abstrai essa geração (NSU com 10 dígitos e código com 9, via `SecureRandom`). Isso mantém os casos de uso determinísticos nos testes (basta mockar a porta) e permite trocar a estratégia sem mexer nas regras.

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| `POST` | `/api/pagamentos` | Cria e autoriza um pagamento | `201` |
| `POST` | `/api/pagamentos/{id}/estorno` | Estorna um pagamento autorizado | `200` |
| `GET` | `/api/pagamentos/{id}` | Consulta um pagamento por ID | `200` |
| `GET` | `/api/pagamentos` | Lista todos os pagamentos | `200` |

### Requisição de criação

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": "500.50",
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": "1"
    }
  }
}
```

### Resposta de pagamento

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": "500.50",
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão",
      "nsu": "0463134160",
      "codigoAutorizacao": "774438866",
      "status": "AUTORIZADO"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": "1"
    }
  }
}
```

O estorno devolve a mesma estrutura com `"status": "CANCELADO"`. A listagem devolve um array desses objetos.

### Exemplo de erro

```json
{
  "timestamp": "2021-05-01T18:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação de dados.",
  "path": "/api/pagamentos",
  "traceId": "6f1ffb16-84c3-487b-b5c5-5314b465c0b8",
  "campos": [
    { "campo": "transacao.cartao", "mensagem": "O cartão deve seguir o formato 4444********1234." }
  ]
}
```

## Como rodar

Precisa de Java 21. Não precisa ter Maven instalado, o wrapper resolve.

```bash
# rodando direto
./mvnw spring-boot:run

# ou empacotando
./mvnw clean package
java -jar target/tools-payments-api-1.0.0.jar
```

A API sobe em `http://localhost:8080`.

Com a aplicação rodando, a documentação fica em:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Exemplos com curl

A aplicação sobe sem dados, então o primeiro passo é criar um pagamento. O exemplo abaixo cria e, em seguida, consulta, lista e estorna a mesma transação.

```bash
# 1) criar (use o "id" do JSON para as próximas chamadas)
curl -X POST http://localhost:8080/api/pagamentos \
  -H "Content-Type: application/json" \
  -d '{
    "transacao": {
      "cartao": "4444********1234",
      "id": "100023568900001",
      "descricao": {
        "valor": "500.50",
        "dataHora": "01/05/2021 18:30:00",
        "estabelecimento": "PetShop Mundo cão"
      },
      "formaPagamento": { "tipo": "AVISTA", "parcelas": "1" }
    }
  }'

# 2) consultar por id
curl http://localhost:8080/api/pagamentos/100023568900001

# 3) listar
curl http://localhost:8080/api/pagamentos

# 4) estornar
curl -X POST http://localhost:8080/api/pagamentos/100023568900001/estorno
```

Para acompanhar o `traceId` de uma requisição, basta enviar o header:

```bash
curl -H "X-Trace-Id: meu-trace-123" http://localhost:8080/api/pagamentos
```

## Testes

```bash
./mvnw test
```

São 34 testes, divididos por camada:

- Domínio: enums, objetos de valor, entidade e regras de estorno.
- Aplicação: casos de uso com Mockito.
- Web: `@WebMvcTest` com MockMvc cobrindo `201`, `200`, `400`, `404` e `415`.
- Contexto: um `@SpringBootTest` para garantir que tudo sobe e injeta corretamente.

## O que ficou de fora (e por quê)

- Sem banco de dados, conforme o enunciado. A persistência em memória está atrás de uma porta.
- Sem dados de exemplo (seed): a base inicia vazia. Para testar consulta e estorno, crie primeiro via `POST` (veja [Exemplos com curl](#exemplos-com-curl)).
- Sem autenticação/autorização, não foi pedido.
- Sem paginação, o volume do escopo é pequeno.
- Sem idempotência: unicidade do `id` não é idempotência. Repetir um `POST` com o mesmo `id` retorna `409`, não a mesma resposta que a primeira chamada. Se houvesse cenário de retry, o caminho de produção seria um header `Idempotency-Key` tratado na borda (fora do domínio), não reaproveitar o `id` do recurso.
- Sem MapStruct nem Lombok, para manter o código explícito.
- A autorização é simulada, porque o enunciado não define critério para `AUTORIZADO`/`NEGADO`. A criação gera NSU e código e autoriza. A regra está isolada para receber critérios reais depois, como antifraude ou limite.

## Possíveis evoluções

- Trocar o repositório em memória por um adapter JPA/PostgreSQL, sem tocar no domínio.
- Adicionar idempotency-key e paginação na listagem.
- Implementar regras reais de autorização.
- Incluir métricas e tracing distribuído.
- Configurar uma pipeline de CI com build e testes.

## Autor

Diego Nogueira, para o Tools Java Challenge [B].
