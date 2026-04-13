# Order Fulfillment Service

Projeto backend realista para portfolio de vaga **Backend Senior** com **Java 17** e **Spring Boot 3**.

## Objetivo

Simular um servico responsavel pelo ciclo de vida de pedidos de uma operacao de e-commerce/logistica, cobrindo:

- criacao de pedidos;
- atualizacao de status operacionais;
- monitoramento de SLA;
- autenticacao e autorizacao via JWT;
- publicacao de eventos de dominio em Kafka;
- observabilidade e testes de integracao.

## Stack

- Java 17
- Spring Boot 3.3
- Spring Web
- Spring Data JPA
- Spring Security + JWT
- PostgreSQL + Flyway
- Kafka
- Spring Actuator + Micrometer + Prometheus
- OpenAPI / Swagger
- JUnit 5 + Mockito + Testcontainers
- Docker Compose
- GitHub Actions

## Arquitetura

O projeto segue separacao em camadas para demonstrar organizacao e maturidade tecnica:

- `api`: controllers, payloads, respostas HTTP e tratamento global de excecoes
- `application`: casos de uso e regras de negocio
- `domain`: entidades e enums do dominio
- `infrastructure`: persistencia e configuracoes de suporte
- `security`: autenticacao, filtro JWT e autorizacao
- `messaging`: publicacao e consumo de eventos
- `monitoring`: metricas customizadas

## Principais capacidades

- API REST para criacao, consulta e atualizacao de pedidos
- Controle de transicao de status com regras de negocio
- Consulta de pedidos com SLA vencido
- Endpoint de autenticacao para emissao de token JWT
- Autorizacao por papeis:
  - `ADMIN` pode criar e atualizar pedidos
  - `OPERATIONS` pode consultar pedidos
- Publicacao de eventos `ORDER_CREATED` e `ORDER_STATUS_UPDATED` no Kafka
- Migrations versionadas com Flyway
- Healthcheck e metricas via Actuator
- Teste de integracao com PostgreSQL e Kafka usando Testcontainers
- Pipeline de CI com build, testes e validacao de imagem Docker

## Endpoints

- `POST /api/auth/token`
- `POST /api/orders`
- `GET /api/orders/{id}`
- `GET /api/orders`
- `PATCH /api/orders/{id}/status`
- `GET /api/orders/slas/overdue`

## Usuarios padrao

- `admin / admin123`
- `operations / operations123`

## Como rodar com Docker Compose

```bash
docker compose up --build
```

Servicos:

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Healthcheck: `http://localhost:8080/actuator/health`
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`
- PostgreSQL: `localhost:5432`
- Kafka: `localhost:9092`

## Como rodar com Maven

Quando Maven estiver disponivel no ambiente:

```bash
mvn clean spring-boot:run
```

## Fluxo de autenticacao

Gerar token:

```http
POST /api/auth/token
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Usar token:

```http
Authorization: Bearer <jwt>
```

## Exemplo de criacao de pedido

```json
{
  "customerId": "CUST-001",
  "destinationZipCode": "04538-132",
  "totalAmount": 799.90,
  "slaDeadline": "2026-04-12T18:00:00"
}
```

## CI/CD

O workflow em `.github/workflows/ci.yml` executa:

- checkout do codigo;
- setup do Java 17;
- `mvn clean verify`;
- build da imagem Docker.

## Testes

- Unitarios para regras do `OrderService`
- Integracao para API autenticada, persistencia em PostgreSQL e publicacao de evento no Kafka

## Proximos incrementos possiveis

- refresh token e revogacao de sessao
- outbox pattern para eventos criticos
- tracing distribuido com OpenTelemetry
- deploy em cloud com IaC
