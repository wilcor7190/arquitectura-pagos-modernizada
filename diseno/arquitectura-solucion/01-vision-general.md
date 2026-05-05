# 01 — Visión General

## Estilo arquitectónico

**Microservicios cloud-native event-driven** orquestados sobre Kubernetes, con DDD estratégico, comunicación híbrida (sync REST/gRPC para query crítica + async eventos Kafka), CQRS donde haya asimetría lectura/escritura, y Saga orquestada para transacciones distribuidas.

Ver [ADR-001](../../decisiones/ADR-001-estilo-arquitectonico.md).

## Principios rectores

| # | Principio | Implicación |
|---|---|---|
| P1 | Bounded contexts alineados con capacidades de negocio | Un servicio = una responsabilidad |
| P2 | Database per service | Sin BD compartida |
| P3 | API-first | Contratos OpenAPI/AsyncAPI versionados |
| P4 | Cloud-native | 12-factor, stateless, immutable infra |
| P5 | Observabilidad por defecto | OTel + RED + USE |
| P6 | Seguridad zero-trust | mTLS interno, IAM least privilege |
| P7 | Idempotencia obligatoria | Idempotency-Key en escrituras |
| P8 | Failure as design | Retries + circuit breakers + bulkheads |
| P9 | Strangler Fig | Convivencia con legacy 24+ meses |
| P10 | FinOps continuo | Tagging + budgets + anomaly detection |

## Capas lógicas

```
┌────────────────────────────────────────────────────────────────┐
│ Edge: CloudFront + WAF + Shield                                │
├────────────────────────────────────────────────────────────────┤
│ API: API Gateway (público) + Service Mesh (interno)            │
├────────────────────────────────────────────────────────────────┤
│ BFF: Channel-BFF (móvil, web, B2B)                             │
├────────────────────────────────────────────────────────────────┤
│ Core de dominios (microservicios EKS)                          │
│  Payments | Recaudos | Accounts-ACL | Ledger | Anti-Fraud      │
│  Notifications | Settlement | Reconciliation | Catalog | Auth  │
├────────────────────────────────────────────────────────────────┤
│ Plataforma asíncrona: MSK (Kafka) + EventBridge                │
├────────────────────────────────────────────────────────────────┤
│ Datos: Aurora PG | DynamoDB | Redis | S3 | OpenSearch          │
├────────────────────────────────────────────────────────────────┤
│ Integración legacy: ACL + DMS/Debezium CDC + OSB-bridge        │
└────────────────────────────────────────────────────────────────┘
```

## Pilares Well-Architected mapeados

| Pilar | Cómo lo aborda la arquitectura |
|---|---|
| Operational Excellence | GitOps + IaC + observabilidad OTel + runbooks |
| Security | Zero-trust + KMS + WAF + mTLS + IRSA + Secrets Manager |
| Reliability | Multi-AZ, multi-región DR, circuit breaker, retries, idempotencia |
| Performance | EKS + Karpenter + Aurora I/O Optim + Redis + CQRS |
| Cost Optimization | Spot + Savings Plans + Graviton + S3 lifecycle |
| Sustainability | Graviton (-60% energía) + right-sizing + Spot |
