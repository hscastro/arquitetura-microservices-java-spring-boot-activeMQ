# Microservices IBM MQ / ActiveMQ Example

Este repositório contém uma arquitetura de microsserviços em Java Spring Boot integrados via fila de mensagens (ActiveMQ), simulando um cenário corporativo typical de bancos e seguradoras.

## Componentes

- **order-service**: Recebe pedidos e publica eventos `ORDER.CREATED` na fila ActiveMQ
- **payment-service**: Consome eventos `ORDER.CREATED` e processa pagamentos simulados
- **ActiveMQ**: Broker de mensagens JMS para integração entre serviços

## Tecnologias

- Java 21
- Spring Boot 3.4.x
- Spring Web & REST
- Spring JMS (ActiveMQ)
- Spring Data JPA
- H2 Database (em memória)
- Docker / Docker Compose
- Lombok
- Logback (logging)
- Maven

## Arquitetura

```
┌─────────────────┐                    ┌──────────────────┐
│  Order Service  │──(ORDER.CREATED)──▶│ Payment Service  │
│  (Porta 8080)   │      JMS Queue     │  (Porta 8090)    │
└─────────────────┘                    └──────────────────┘
        │                                       │
        ▼                                       ▼
    ┌─────────┐                           ┌─────────┐
    │ H2 (BD) │                           │ H2 (BD) │
    └─────────┘                           └─────────┘
        
        ▲─────────────────────────────────────────────▲
        │        ┌──────────────────┐                 │
        └────────│   ActiveMQ       │─────────────────┘
                 │  (Porta 61616)   │
                 │ (Admin: 8161)    │
                 └──────────────────┘
```

## Instruções de Uso

### 1. Compilar os Projetos

```bash
mvn -pl order-service,payment-service -am clean package
```

### 2. Iniciar com Docker Compose

```bash
# Iniciar todos os serviços
docker-compose up --build

# Ou use o script:
./start.sh
```

### 3. Parar os Serviços

```bash
docker-compose down

# Ou use o script:
./stop.sh
```

## Endpoints

### Order Service

**Criar um novo pedido:**
```bash
curl -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerName":"Maria Silva",
    "product":"Seguro Residencial",
    "amount":1250.50
  }'
```

**Resposta:**
```json
{
  "id": 1,
  "customerName": "Maria Silva",
  "product": "Seguro Residencial",
  "amount": 1250.50,
  "status": "CREATED",
  "createdAt": "2024-06-27T22:45:30"
}
```

### Payment Service

Consome automaticamente eventos da fila `ORDER.CREATED` e processa pagamentos. Não possui endpoints REST diretos; opera como listener JMS.

## Logs

Os logs de ambos os serviços são gravados em arquivos:

```
./logs/order-service.log
./logs/payment-service.log
```

**Ver logs em tempo real:**
```bash
./logs.sh order      # Order Service
./logs.sh payment    # Payment Service
```

## Acessar ActiveMQ Admin

Acesse a console de administração do ActiveMQ em:

```
http://localhost:8161
```

Credenciais padrão:
- Usuário: `admin`
- Senha: `admin`

## Fluxo de Integração

1. **Order Service** recebe uma requisição POST com dados do pedido
2. Salva o pedido no H2 Database local
3. Publica um evento JSON na fila `ORDER.CREATED` via ActiveMQ
4. **Payment Service** recebe o evento da fila via `@JmsListener`
5. Processa o pagamento (simulado) e salva no seu H2 Database
6. Ambos os serviços registram eventos nos logs

## Estructura do Projeto

```
microservices-ibmmq-example/
├── order-service/
│   ├── src/main/java/com/example/orderservice/
│   │   ├── OrderServiceApplication.java
│   │   ├── controller/OrderController.java
│   │   ├── service/OrderService.java
│   │   ├── entity/Order.java
│   │   ├── repository/OrderRepository.java
│   │   ├── dto/OrderRequest.java
│   │   └── mq/MQProducer.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── logback-spring.xml
│   └── pom.xml
│
├── payment-service/
│   ├── src/main/java/com/example/paymentservice/
│   │   ├── PaymentServiceApplication.java
│   │   ├── service/PaymentService.java
│   │   ├── entity/PaymentEvent.java
│   │   ├── repository/PaymentEventRepository.java
│   │   └── mq/MQConsumer.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── logback-spring.xml
│   └── pom.xml
│
├── pom.xml (agregador)
├── docker-compose.yml
├── Dockerfile (base para ambos os serviços)
├── start.sh
├── stop.sh
├── logs.sh
└── README.md
```

## Exemplo Real: Fluxo Completo

### 1. Iniciar os serviços
```bash
./start.sh
```

### 2. Aguardar que todos os containers iniciem (circa 30 segundos)

### 3. Criar um pedido
```bash
curl -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerName":"João Santos",
    "product":"Seguro Carro",
    "amount":2500.00
  }'
```

### 4. Verificar os logs
```bash
tail -f ./logs/order-service.log
# em outro terminal:
tail -f ./logs/payment-service.log
```

Você verá mensagens como:
```
2024-06-27 22:50:15 INFO [http-nio-8080-exec-1] com.example.orderservice.controller.OrderController - Recebendo novo pedido para cliente João Santos
2024-06-27 22:50:15 INFO [http-nio-8080-exec-1] com.example.orderservice.service.OrderService - Evento ORDER.CREATED enviado
2024-06-27 22:50:15 INFO [ActiveMQ Transport: tcp://localhost:61616@6] com.example.paymentservice.mq.MQConsumer - Evento ORDER.CREATED recebido
2024-06-27 22:50:15 INFO [ActiveMQ Transport: tcp://localhost:61616@6] com.example.paymentservice.service.PaymentService - Pagamento processado com sucesso para pedido 1
```

## Considerações de Produção

Para um ambiente corporativo real, adicione:

- **Tratamento de erros**: Circuit breaker, retry policies, DLQ (Dead Letter Queue)
- **Segurança**: OAuth2, RBAC, criptografia de credenciais
- **Observabilidade**: Prometheus, ELK Stack, Jaeger tracing
- **Resiliência**: Rate limiting, timeout policies, bulkheads
- **Testes**: Unit tests, integration tests, contract tests
- **CI/CD**: Pipeline GitLab/GitHub Actions
- **Persistência**: Banco de dados corporativo (PostgreSQL, Oracle)
- **IBM MQ**: Substituir ActiveMQ por IBM MQ para produção corporativa

## Autores

Este exemplo foi desenvolvido para demonstrar práticas recomendadas em arquitetura de microsserviços com mensageria assíncrona.
