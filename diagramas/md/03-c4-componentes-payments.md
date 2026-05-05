# Diagrama 03 — C4 Componentes (payments-service)

```mermaid
flowchart LR
    subgraph PaymentsSvc["payments-service (Spring Boot 3.x / Java 21)"]
        direction TB
        REST[REST Controller<br/>OpenAPI 3.1]
        GRPC[gRPC Server<br/>internal]
        APP[Application Layer<br/>Use Cases / Saga Orchestrator]
        DOM[Domain Layer<br/>Aggregates: Transaction<br/>Domain Events]
        IDEM[Idempotency Filter]
        REPO[Repositories JPA]
        OUT[Outbox Publisher]
        ACL_C[Accounts ACL Client<br/>Resilience4j]
        FRAUD_C[Anti-Fraud gRPC Client]
        K_PRD[Kafka Producer]
        OBS[OpenTelemetry Agent]
    end

    REST --> IDEM --> APP
    GRPC --> APP
    APP --> DOM
    APP --> REPO
    APP --> ACL_C
    APP --> FRAUD_C
    DOM --> OUT
    OUT --> K_PRD
    REPO --> AURORA[(Aurora PG)]
    K_PRD --> MSK[(MSK)]
    ACL_C --> ACL[accounts-acl]
    FRAUD_C --> FRAUD[anti-fraud-service]
    OBS -.traces/metrics/logs.-> OTEL[OTel Collector]
```

## Capas (arquitectura hexagonal)

| Capa | Responsabilidad |
|---|---|
| REST/gRPC | Adaptadores de entrada (driving) |
| Idempotency | Filtro que valida `Idempotency-Key` y previene doble cobro |
| Application | Casos de uso, orquestación de saga, transacciones |
| Domain | Lógica pura, agregados, eventos, invariantes |
| Repositories | Adaptadores de salida (driven) — JPA + outbox |
| Clients | Adaptadores hacia otros servicios (Resilience4j) |
| Outbox | Garantiza publicación at-least-once de eventos |

## Política de errores

- 4xx por validación de dominio (RFC 7807).
- 5xx solo por fallos infraestructura.
- Saga compensa automáticamente si paso intermedio falla > 3 reintentos.
