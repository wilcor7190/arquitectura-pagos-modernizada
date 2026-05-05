# Pilar 4 — Performance Efficiency

## Score: 4 / 5

## Fortalezas

- EKS + Karpenter para escalado sub-60s.
- Aurora I/O Optimized para tráfico transaccional.
- Redis para sub-10ms en feature store fraud y catalogs.
- gRPC interno (HTTP/2 binario, multiplexing).
- CQRS para Customer360 (lectura optimizada).
- CloudFront con TTL agresivo en estáticos.
- HPA + Karpenter consolidación.

## Métricas objetivo

| Métrica | Objetivo | Capacidad arquitectura |
|---|---|---|
| TPS pico | 1500-2000 | 4000+ con Aurora r6g.2xl |
| Latencia p99 E2E | < 600 ms | demostrable en POC |
| Lag Kafka | < 200 ms | con MSK 3-AZ + producer batching |
| Cache hit ratio | > 85% | configurable |

## Hallazgos

| # | Hallazgo | Severidad |
|---|---|---|
| PERF-01 | Sin pruebas de carga continuas en CI | Media |
| PERF-02 | Sin baseline de costos por TPS | Baja |
| PERF-03 | Lectura de catálogo sin cache en algunos flujos | Media |

## Remediaciones

| Acción | Esfuerzo | Plazo |
|---|---|---|
| k6 + Locust en CI nightly contra Dev | M | T2 |
| Establecer baseline costo/TPS y dashboard | S | T1 |
| Audit completo de hot paths para cache | S | T2 |

## Score 4 justificación

Sólido en arquitectura. Para 5: pruebas continuas y observabilidad de cuellos de botella en producción real.
