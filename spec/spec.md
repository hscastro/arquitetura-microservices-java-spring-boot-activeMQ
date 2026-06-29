Criar uma arquitetura para um projeto de microsserviços em Java com Spring Boot, h2, docker e IBM MQ. 

1. A integração de evento entre os serviços. 
2. Um microserviço deve publicar eventos para um consumidor. 
3. Deve ter também os logs da aplicação. 
4. Deve haver também a configuração do IBM MQ. 
5. Gerar o zip dos projetos separados.

Essa arquitetura deve ser um excelente exemplo de um cenário corporativo. Abaixo está uma proposta semelhante ao que é encontrado em bancos, seguradoras e grandes empresas que utilizam IBM MQ.

Tecnologias
Java 21
Spring Boot 3.5.x
Spring Web
Spring JMS
IBM MQ JMS
Spring Data JPA
H2
Docker
Docker Compose
Lombok
Logback
Maven

Estrutura do projeto

order-service
│
├── controller
│     OrderController.java
│
├── service
│     OrderService.java
│
├── entity
│     Order.java
│
├── repository
│     OrderRepository.java
│
├── dto
│     OrderRequest.java
│
├── mq
│     MQProducer.java
│
├── config
│     MQConfig.java
│     LogConfig.java
│
├── resources
│     application.yml
│     logback-spring.xml
│
└── OrderServiceApplication.java

pom.xml
Dockerfile
README.md

IBM MQ
Queue
ORDER.CREATED

Docker
Será criado um docker-compose
docker-compose.yml

Logs
Todos os microsserviços possuirão

logs/
order-service.log
payment-service.log