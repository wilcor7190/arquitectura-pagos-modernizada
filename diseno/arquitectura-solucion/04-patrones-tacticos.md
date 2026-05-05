# 04 — Patrones Tácticos

## Patrones de transacción distribuida

| Patrón | Uso | Ejemplo |
|---|---|---|
| **Saga orquestada** | Pago E2E con compensación explícita | CU-01: Payments orquesta Anti-Fraud → ACL → Ledger; revierte en error |
| **Saga coreografiada** | Notificaciones, reconciliación | Eventos publicados sin orquestador central |
| **Outbox** | Garantizar publicación de eventos | Tabla `outbox_event` + Debezium → Kafka |
| **Inbox** | Idempotencia de consumidores | Tabla `processed_event` antes de aplicar |
| **CQRS** | Lectura ≠ escritura | Customer360, balance |
| **Event Sourcing** | Ledger contable | journal_entry inmutable, replay |

Ver [ADR-002](../../decisiones/ADR-002-transacciones-distribuidas.md).

## Patrones de resiliencia

| Patrón | Implementación |
|---|---|
| Circuit Breaker | Resilience4j (Java) / Polly equivalente (Node) |
| Retry con backoff | exponential + jitter, máx 3 intentos |
| Timeout | Por operación: < 1s sync, < 30s saga |
| Bulkhead | Thread pool aislado por dependencia |
| Rate limiter | Token bucket en API Gateway + Redis |
| Fallback | Datos cacheados o degradación graceful |
| Dead Letter Queue | SQS DLQ para mensajes no procesables |

## Patrones de integración

| Patrón | Uso |
|---|---|
| **API Gateway** | Edge único para canales |
| **BFF** | Adaptador por canal (móvil, web, B2B) |
| **Anti-Corruption Layer** | Aislar legacy SOAP/Oracle |
| **Strangler Fig** | Migración gradual del monolito |
| **Pub/Sub** | Fan-out de eventos de dominio |
| **CDC (Change Data Capture)** | Debezium sobre Oracle redo logs → Kafka |

## Patrones de datos

| Patrón | Uso |
|---|---|
| Database per service | Aislamiento de schema |
| Read Models proyectados | CQRS para lectura optimizada |
| Materialized Views | Customer360, dashboards |
| Snapshot + Event Replay | Ledger reconstrucción |
| Tokenización | PAN reemplazado por token (PCI scope reduction) |

## Patrones operacionales

| Patrón | Implementación |
|---|---|
| Health checks | `/healthz` (liveness), `/readyz` (readiness) |
| Graceful shutdown | SIGTERM → drain → close |
| Feature flags | LaunchDarkly o AWS AppConfig |
| Canary / Blue-Green | Argo Rollouts + ALB weighting |
| Chaos engineering | AWS FIS, mensual |

Ver [ADR-003](../../decisiones/ADR-003-comunicacion-servicios.md).
