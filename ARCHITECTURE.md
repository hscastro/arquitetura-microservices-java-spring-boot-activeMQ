# Documentação Arquitetural - Microsserviços com Mensageria

## 1. Visão Geral da Arquitetura

Esta aplicação implementa um padrão de **microsserviços desacoplados via mensageria assíncrona**, simulando cenários corporativos de empresas financeiras e de seguros.

### Componentes Principais

```
┌─────────────────────────────────────────────────────────────────┐
│                    CLIENTE (HTTP REST)                          │
│                 POST /orders (JSON Payload)                     │
└────────────────────────────┬────────────────────────────────────┘
                             │
                ┌────────────▼────────────┐
                │   ORDER SERVICE        │
                │  (Spring Boot 3.4)     │
                │  ┌──────────────────┐  │
                │  │ Controller       │  │
                │  │ Service          │  │
                │  │ Repository       │  │
                │  └──────────────────┘  │
                │  ┌──────────────────┐  │
                │  │ H2 Database      │  │
                │  │ (Orders Table)   │  │
                │  └──────────────────┘  │
                └─────────────┬───────────┘
                              │
                   JSON Event │ (ORDER.CREATED)
                              │
                ┌─────────────▼────────────┐
                │   ACTIVEMQ QUEUE        │
                │ (Broker de Mensagens)   │
                │ ┌────────────────────┐  │
                │ │ ORDER.CREATED      │  │
                │ │ (Event Stream)     │  │
                │ └────────────────────┘  │
                └─────────────┬────────────┘
                              │
                   JSON Event │ (Consumido)
                              │
                ┌─────────────▼───────────────┐
                │ PAYMENT SERVICE             │
                │ (Spring Boot 3.4)           │
                │ ┌────────────────────────┐  │
                │ │ JMS Listener           │  │
                │ │ Service                │  │
                │ │ Repository             │  │
                │ └────────────────────────┘  │
                │ ┌────────────────────────┐  │
                │ │ H2 Database            │  │
                │ │ (Payment Events Table) │  │
                │ └────────────────────────┘  │
                └─────────────────────────────┘
```

## 2. Padrões de Design Utilizados

### 2.1 Event-Driven Architecture
- **Order Service** atua como **Event Producer**
- **Payment Service** atua como **Event Consumer**
- Desacoplamento total entre os serviços via fila JMS

### 2.2 Request/Reply via Message Queue
- Fluxo unidirecional: Order → Queue → Payment
- Sem dependência direta entre os serviços
- Resiliente a falhas: se Payment Service cai, eventos são retidos na fila

### 2.3 Database per Service
- Cada serviço possui seu próprio H2 Database
- Nenhum acesso direto ao banco de outro serviço
- Garante autonomia e evita acoplamento de dados

## 3. Fluxo de Integração Detalhado

### Passo 1: Cliente Submete Pedido
```bash
POST /orders HTTP/1.1
Content-Type: application/json

{
  "customerName": "João Silva",
  "product": "Seguro Residencial",
  "amount": 1250.50
}
```

### Passo 2: Order Service Processa
1. **OrderController** recebe requisição
2. **OrderService** valida dados
3. Salva **Order** em H2 Database com status `CREATED`
4. Retorna HTTP 201 com ID do pedido

### Passo 3: Order Service Publica Evento
```json
{
  "orderId": 1,
  "customerName": "João Silva",
  "product": "Seguro Residencial",
  "amount": 1250.50,
  "status": "CREATED"
}
```
Publicado na fila `ORDER.CREATED` via **MQProducer**

### Passo 4: ActiveMQ Entrega Mensagem
- Broker armazena evento na fila persistentemente
- Subscribers conectados recebem notificação
- Retry automático se entrega falhar

### Passo 5: Payment Service Consome Evento
1. **@JmsListener** dispara para cada mensagem em `ORDER.CREATED`
2. **MQConsumer** parseia JSON
3. **PaymentService** processa pagamento (simulado)
4. Salva **PaymentEvent** em seu H2 Database
5. Registra sucesso no log

## 4. Modelo de Dados

### Order (order-service)
```sql
CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_name VARCHAR(255) NOT NULL,
  product VARCHAR(255) NOT NULL,
  amount DECIMAL(15,2) NOT NULL,
  status VARCHAR(50) NOT NULL,
  created_at TIMESTAMP NOT NULL
);
```

### PaymentEvent (payment-service)
```sql
CREATE TABLE payment_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  customer_name VARCHAR(255),
  product VARCHAR(255),
  amount DECIMAL(15,2),
  status VARCHAR(50),
  processed_at TIMESTAMP
);
```

## 5. Configurações Spring Boot

### Order Service (application.yml)
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:ordersdb
  jpa:
    hibernate:
      ddl-auto: update
  activemq:
    broker-url: tcp://localhost:61616
```

### Payment Service (application.yml)
```yaml
server:
  port: 8090

spring:
  datasource:
    url: jdbc:h2:mem:paymentsdb
  jpa:
    hibernate:
      ddl-auto: update
  activemq:
    broker-url: tcp://localhost:61616
```

## 6. Tratamento de Erros

### Cenários Cobertos

1. **Payment Service indisponível**
   - Eventos permanecem na fila ActiveMQ
   - Processamento retomado quando serviço voltar

2. **Falha ao enviar evento**
   - Try/Catch em **MQProducer**
   - Log de erro em order-service.log
   - Cliente pode reenviar requisição

3. **Dados inválidos no evento**
   - Validação em **MQConsumer**
   - Log de erro: "Dados incompletos..."
   - Mensagem não processada

4. **Conexão com banco de dados**
   - H2 em memória: não há falha
   - Em produção: adicionar Connection Pool (HikariCP)

## 7. Logging e Observabilidade

### Logback Configuration
```xml
<configuration>
  <appender name="FILE" class="RollingFileAppender">
    <file>/app/logs/order-service.log</file>
    <rollingPolicy class="TimeBasedRollingPolicy">
      <fileNamePattern>/app/logs/order-service.%d{yyyy-MM-dd}.log</fileNamePattern>
    </rollingPolicy>
  </appender>
</configuration>
```

### Eventos Registrados

**Order Service:**
```
INFO  Recebendo novo pedido para cliente Maria Silva
INFO  Pedido criado com ID 1 e evento enviado para ORDER.CREATED
```

**Payment Service:**
```
INFO  Evento ORDER.CREATED recebido: {"orderId":1,...}
INFO  Pagamento processado com sucesso para pedido 1
```

## 8. Escalabilidade

### Cenários de Crescimento

1. **Múltiplos Consumidores**
   - Adicionar mais instâncias de Payment Service
   - ActiveMQ distribui eventos entre consumers
   - Load balancing automático

2. **Fila com Backpressure**
   - Se Payment Service lento, eventos acumulam
   - Ativar outro consumer automaticamente
   - Processamento paralelo de eventos

3. **Migração para IBM MQ**
   - Trocar `spring-boot-starter-activemq` por MQ JMS driver
   - Atualizar URL do broker em application.yml
   - Código da aplicação mantém compatibilidade

## 9. Segurança (Recomendações Produção)

- [ ] SSL/TLS para comunicação JMS
- [ ] Autenticação e autorização de usuários
- [ ] Rate limiting nos endpoints REST
- [ ] Criptografia de dados em repouso
- [ ] Auditoria de todas as transações
- [ ] Secrets management para credenciais
- [ ] API Gateway para roteamento

## 10. Monitoramento Recomendado

Em produção, integrar com:

- **Prometheus**: Coleta de métricas
- **Grafana**: Visualização de dashboards
- **ELK Stack**: Agregação de logs (Elasticsearch, Logstash, Kibana)
- **Jaeger**: Distributed tracing
- **New Relic / DataDog**: APM (Application Performance Monitoring)

## 11. Métricas Chave

```
order_service_requests_total     # Total de requisições
order_service_requests_duration  # Latência de requisições
mq_events_published_total        # Eventos publicados
mq_events_consumed_total         # Eventos processados
mq_queue_depth                   # Tamanho da fila (backlog)
payment_processing_duration      # Tempo de processamento
database_connection_pool_size    # Conexões ativas
```

## 12. Deployemnt em Kubernetes

### Manifest de Exemplo

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: order-service
spec:
  replicas: 3
  template:
    spec:
      containers:
      - name: order-service
        image: my-registry/order-service:1.0
        env:
        - name: SPRING_ACTIVEMQ_BROKER_URL
          value: tcp://activemq:61616
        ports:
        - containerPort: 8080
        livenessProbe:
          httpGet:
            path: /health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
```

---

**Autor**: Exemplo de Arquitetura Corporativa
**Data**: 2024
**Versão**: 1.0
