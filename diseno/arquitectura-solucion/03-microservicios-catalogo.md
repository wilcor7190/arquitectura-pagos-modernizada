# 03 — Catálogo de Microservicios

## Tabla maestra

| Servicio | Stack | Persistencia | Trigger | TPS objetivo |
|---|---|---|---|---|
| channel-bff-mobile | Node.js NestJS | Redis (sesión) | HTTPS | 1500 |
| channel-bff-web | Node.js NestJS | Redis | HTTPS | 800 |
| channel-bff-b2b | Java 21 Spring | Redis | HTTPS + mTLS | 300 |
| payments-service | Java 21 Spring Boot | Aurora PG | REST + Kafka | 2000 |
| recaudos-service | Java 21 Spring Boot | Aurora PG | REST + Kafka | 600 |
| anti-fraud-service | Python FastAPI | DynamoDB + Redis | gRPC | 2000 |
| accounts-acl | Java 21 Spring | (sin DB propia) | SOAP→legacy | 2500 |
| ledger-service | Java 21 Spring | Aurora PG (append-only) | Kafka | 4000 events/s |
| settlement-service | Java 21 Spring | Aurora PG | Kafka + cron | 200 |
| reconciliation-service | Java 21 Spring | DynamoDB + S3 | Kafka streams | 4000 events/s |
| notifications-service | Node.js NestJS | DynamoDB | SNS/SQS | 1500 |
| auth-service | Java 21 Spring | Aurora PG | REST | 1000 |
| catalog-service | Java 21 Spring | Aurora PG + Redis | REST | 800 |
| compliance-service | Python FastAPI | DynamoDB | gRPC | 500 |
| customer360-service | Node.js NestJS | OpenSearch + Redis | REST + CDC | 1000 |
| ai-assistant-service | Python FastAPI | OpenSearch (vectores) | REST | 50 |
| mcp-server | Python FastAPI | (stateless) | stdio/HTTP | 20 |

## Responsabilidades clave

### payments-service
- Orquesta saga de pago (validar → score → reservar → ledger).
- Aplica idempotencia (Idempotency-Key + tabla de tokens).
- Publica `payments.transaction.{created,authorized,settled,reversed}`.

### accounts-acl
- Único punto de contacto con legacy.
- Traduce SOAP→DTO limpio. Aplica circuit breaker, bulkhead, timeout 1s.
- Cachea catálogos estáticos en Redis (TTL 5 min).

### ledger-service
- Tabla `journal_entry` append-only (sin update/delete).
- Hash chain para integridad (SHA-256 cada N entries).
- Snapshots periódicos a S3 con Object Lock (WORM).

### anti-fraud-service
- Modelo XGBoost servido vía SageMaker endpoint.
- Feature store en Redis (latencia < 5 ms).
- Fallback a reglas si modelo lento (timeout 50ms).

## Convenciones de API

- REST: OpenAPI 3.1, versionado en URL (`/v1/payments`).
- Eventos: AsyncAPI 3.0, schema Avro registrado en Schema Registry.
- Errores: RFC 7807 Problem Details.
- Headers obligatorios: `X-Trace-Id`, `Idempotency-Key` (escrituras), `X-Request-Source`.

## Tamaño de equipo recomendado

- 2-pizza team por servicio (4-7 ingenieros).
- Total estimado: ~60 ingenieros distribuidos en 6 squads.
