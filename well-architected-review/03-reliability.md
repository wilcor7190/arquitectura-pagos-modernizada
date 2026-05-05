# Pilar 3 — Reliability

## Score: 5 / 5

## Fortalezas

- Multi-AZ por defecto en EKS, Aurora, MSK, Redis.
- DR Pilot Light multi-región con Aurora Global DB y DDB Global Tables (RPO < 1s).
- Idempotencia + Outbox + Saga orquestada.
- Circuit breakers, retries, bulkheads con Resilience4j.
- HPA + Karpenter sub-60s.
- Game days trimestrales.
- SLOs con error budgets y burn-rate alerts.

## Hallazgos menores

| # | Hallazgo | Severidad |
|---|---|---|
| REL-01 | DAT-04: backup restore validation no automatizado | Media |
| REL-02 | APP-02: outbox sin backoff exponencial | Media |
| REL-03 | APP-03: saga sin timeout explícito por paso | Media |

## Cobertura por escenario

| Escenario | Estrategia |
|---|---|
| Falla de pod | Auto-restart, HPA |
| Falla de AZ | spread + Multi-AZ Aurora/MSK/Redis |
| Falla regional | Pilot Light → 30 min |
| Pico de carga | Karpenter + Spot + Aurora I/O Optimized |
| Dep externa lenta | timeouts + circuit breaker + fallback |
| Mensaje dead letter | DLQ + reprocesamiento manual |
| Errores datos | Outbox + Inbox + idempotencia |

## Score 5 justificación

Cubre todos los modos de falla típicos con automatización. Mejorar las 3 brechas medias eleva la robustez sin cambiar la nota.
