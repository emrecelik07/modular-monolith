# 🏦 Core Banking Platform

A modern, cloud-native backend banking application showcasing enterprise Java development, Event-Driven Architecture, and Microservice-ready modularity. 

This project simulates a fully-fledged financial system handling user creation, secure account management, transactional boundaries, and asynchronous notifications.

---

## 🏗 Architecture & Design
This application is built as a **Modular Monolith**, purposely designed to be quickly and seamlessly split into separate microservices. It utilizes a centralized API Gateway, an IAM (Identity and Access Management) provider, event queues, and isolated Spring Boot modules.

### Key Architectural Patterns
* **Event-Driven Architecture**: Asynchronous domain events (e.g., `CustomerCreatedEvent`, `TransferCompletedEvent`) are dispatched to RabbitMQ and consumed by isolated services (like Notification), preventing bottlenecks.
* **Separation of Concerns**: DTO mapping and database entity structures are strictly segregated securely. A shared `common-contracts` module defines the language across the boundaries.
* **Idempotency & Pessimistic Locking**: Core financial transactions (`transfer`, `withdraw`) employ Database row-level locks to completely eradicate concurrency bugs, race conditions, and deadlocks in dual-account transfers.
* **API Gateway Pattern**: A single entry point controls all incoming traffic, shielding the inner workings of the internal banking API and centralizing routing.
* **Zero-Trust Security**: Secured by Keycloak. Each module operates as an OAuth2 Resource Server that cryptographically evaluates JWT bearer tokens for ownership and authenticity before exposing resources.

---

## 💻 Tech Stack
* **Language & Framework**: Java 21+ / Spring Boot 3.2+
* **Security**: Spring Security, OAuth2 Resource Server, Keycloak (OIDC)
* **Databases**: PostgreSQL (Production), H2 (In-Memory for Integration Tests)
* **Message Broker**: RabbitMQ
* **Persistence & Pagination**: Spring Data JPA, Hibernate, Spring Pagination
* **Tooling**: Maven, Docker & Docker Compose, Swagger/OpenAPI

---

## 📦 Project Structure

```text
demo-monolith/
├── api-gateway/            # Spring Cloud Gateway routing & edge security
├── banking-service/        # Core domain: Accounts, Customers, Transactions
├── notification-service/   # Asynchronous listener catching Domain Events
├── common-contracts/       # Shared Domain Events and standardized DTOs
└── keycloak-config/        # Pre-configured Realm exports for easy setup
```

---

## 🚀 Features at a Glance
| Domain | Capabilities |
| --- | --- |
| **Authentication** | Bearer token JWT introspection, Role checks, isolated Internal Endpoints. |
| **Customers** | Synchronized with Keycloak IDs, active/closed statuses, robust validation. |
| **Accounts** | Checkings & Deposit accounts, deterministic IBAN/Account Number generation. |
| **Transactions** | ACID-compliant intra-bank transfers, isolated Deposits and Withdrawals. |
| **Scaling** | All endpoints returning collections return a metadata-rich `PagedResponse<T>` to streamline frontend queries without memory overload. |

---

## 🛠 Getting Started

### 1. Boot up the Infrastructure
The application relies on PostgreSQL, Keycloak, and RabbitMQ. A handy docker-compose file is configured to spin these up instantly.
```bash
docker-compose up -d
```
*(Note: Keycloak will automatically load the initialized `corebanking-demo` realm on startup).*

### 2. Compile and Test
Run a full clean and compile, ensuring the monolithic safety-net integration tests pass:
```bash
./mvnw clean test
```

### 3. Start the Modules
You can boot each service via your IDE or conventionally using Maven:
```bash
./mvnw spring-boot:run -pl api-gateway
./mvnw spring-boot:run -pl banking-service
./mvnw spring-boot:run -pl notification-service
```

### 4. Exploring the API
When running, Swagger UI is available for interactive endpoint exploration:
* **Banking Service**: `http://localhost:8081/swagger-ui.html`

To make calls via the Gateway locally, route traffic to `http://localhost:8080/api/v1/...` and supply the Keycloak Access Token snippet in the `Authorization` header.

---

## 🔮 Next Steps (Road to Microservices)
This project is deliberately structured to bridge the gap into full-scale Microservices. 
Upcoming migrations include:
* **Dockerizing the Java services** so `docker-compose` can run the gateway and services together.
* **Adding Service Discovery** (Netflix Eureka) to remove hardcoded `localhost` routing.
* **Centralizing Configuration** via Spring Cloud Config Server.
* **Implementing Circuit Breakers** (Resilience4j) within internal clients to ensure graceful degradation.