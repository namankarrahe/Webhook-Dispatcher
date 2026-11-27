# Webhook Dispatcher

A reliable, event-driven **multi-tenant webhook dispatcher** built with **Java 21**, **Spring Boot**, **PostgreSQL**, **Apache Kafka**, and **Redis**.

It decouples webhook ingestion from external HTTP delivery using the **Transactional Outbox Pattern**, guaranteeing that accepted events are never lost and are delivered with **idempotency** and **per-tenant rate limiting**.

---

## Why This Project?

Sending webhooks directly inside an API request is fragile: slow downstream servers tie up threads, network blips cause lost events, and bursts can overwhelm tenant endpoints. This service solves those problems with production-grade distributed systems patterns:

- **Zero Lost Events (Transactional Outbox Pattern):** Incoming events and outbox records are saved in PostgreSQL within the same ACID transaction before returning `202 Accepted`.
- **Decoupled Async Delivery (Apache Kafka):** A scheduled outbox poller publishes pending events to a 3-partition Kafka topic (`webhook-dispatch-events`), isolating ingestion from delivery latency.
- **Idempotency Protection (Redis):** Prevents duplicate deliveries using 24-hour Redis deduplication keys and forwards an `Idempotency-Key` HTTP header to target endpoints.
- **Per-Tenant Rate Limiting (Redis):** Enforces configurable requests-per-second limits per tenant before dispatching HTTP requests.
- **High-Throughput Concurrency (Java 21 Virtual Threads):** Configured with Spring Boot virtual threads (`spring.threads.virtual.enabled=true`) for lightweight concurrent I/O.

---

## Architecture

```mermaid
flowchart LR
    Client["Client / Producer"] -->|POST /api/v1/webhooks/ingest| API["IngestionController"]
    API --> DB[("PostgreSQL\n(events + outbox_messages)")]
    Poller["OutboxPollerService\n(every 2s)"] -->|Reads PENDING| DB
    Poller -->|Publishes & marks PUBLISHED| Kafka["Apache Kafka\n(webhook-dispatch-events)"]
    Kafka --> Consumer["KafkaConsumerService"]
    Consumer -->|1. Idempotency & Rate Limit| Redis[("Redis")]
    Consumer -->|2. Lookup tenant config| DB
    Consumer -->|3. HTTP POST + Idempotency-Key| Target["Tenant Webhook URL"]
```

### Request Lifecycle
1. **Ingest:** `IngestionController` receives a `POST /api/v1/webhooks/ingest` request and delegates to `IngestionService`.
2. **Persist Atomically:** `IngestionService` writes both the `Event` and a `PENDING` `OutboxMessage` in a single database transaction.
3. **Poll & Publish:** `OutboxPollerService` polls for `PENDING` outbox messages every 2 seconds, publishes them to Kafka via `KafkaProducerService`, and marks them `PUBLISHED`.
4. **Consume & Dispatch:** `KafkaConsumerService` reads from `webhook-dispatch-events`, checks Redis for duplicate `eventId`s and per-tenant rate limits, fetches the tenant's target URL from `webhook_endpoints`, and dispatches the payload via `RestClient`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 21 (Virtual Threads enabled) |
| **Framework** | Spring Boot (WebMVC, Data JPA, Data Redis, Kafka, RestClient) |
| **Database** | PostgreSQL 15 |
| **Message Broker** | Apache Kafka 4.4.0 |
| **Cache / Rate Limiter** | Redis 7 |
| **Build & Infra** | Maven Wrapper (`mvnw`), Docker Compose |

---

## Project Structure

```text
src/main/java/com/webhook/dispatcher/
├── config/          # Kafka topic (3 partitions) & RestClient configuration
├── controller/      # REST API endpoints (/api/v1/webhooks/ingest)
├── dto/             # Request & Kafka event records
├── entity/          # JPA entities (Event, OutboxMessage, WebhookEndpoint)
├── repository/      # Spring Data JPA repositories
└── service/         # Ingestion, Outbox Poller, Kafka Producer/Consumer, Redis
```

---

## Getting Started

### Prerequisites
- **Java 21**
- **Docker** & **Docker Compose**

### 1. Start Infrastructure Services
Start PostgreSQL, Redis, and Apache Kafka using Docker Compose:

```bash
docker compose up -d
```

### 2. Run the Application
On Linux/macOS:
```bash
./mvnw spring-boot:run
```

On Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```

The application will start on `http://localhost:8080` and automatically create the database tables via Hibernate (`ddl-auto: update`).

### 3. Register a Tenant Webhook Endpoint
Insert a tenant configuration into the `webhook_endpoints` table in PostgreSQL (database: `webhook_engine`, user: `admin`, password: `rootpassword`):

```sql
INSERT INTO webhook_endpoints (id, tenant_id, tenant_url, secret_key, rate_limit_per_second, created_at)
VALUES (
    gen_random_uuid(),
    'tenant-123',
    'https://webhook.site/your-unique-url',
    'my-secret-key',
    10,
    NOW()
);
```

### 4. Send a Test Webhook Event
```bash
curl -X POST http://localhost:8080/api/v1/webhooks/ingest \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "tenant-123",
    "eventType": "order.created",
    "data": {
      "orderId": "ORD-9876",
      "amount": 49.99,
      "currency": "USD"
    }
  }'
```

Expected response:
```text
202 Accepted
Webhook trigger accepted and queued for dispatch.
```
