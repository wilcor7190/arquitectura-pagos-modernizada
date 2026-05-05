# 04 — KPIs Objetivo

## SLOs por capacidad

| Capacidad | Métrica | Actual | Objetivo | Pilar WA |
|---|---|---|---|---|
| Pagos online | Disponibilidad | 99.5% | 99.95% | Reliability |
| Pagos online | Latencia p99 | 1.8 s | 600 ms | Performance |
| Pagos online | TPS pico sostenible | 600 | 2000 | Performance |
| Recaudos | Disponibilidad | 99.5% | 99.9% | Reliability |
| Recaudos | Latencia p95 | 2.2 s | 800 ms | Performance |
| Conciliación | Frecuencia | T+1 batch | T+0 streaming | Operational |
| API Gateway | Throughput | n/a | 5000 req/s | Performance |
| Eventos Kafka | Latencia end-to-end | n/a | < 200 ms p99 | Performance |

## Continuidad de negocio

| Métrica | Valor |
|---|---|
| RTO (regional) | 30 min |
| RPO (regional) | 5 min |
| RTO (zonal) | 5 min |
| RPO (zonal) | 0 (Multi-AZ síncrono) |
| Estrategia DR | Pilot Light en región secundaria |
| Pruebas DR | Trimestrales (game day) |

## KPIs de ingeniería (DORA)

| Métrica | Actual | Objetivo |
|---|---|---|
| Deployment Frequency | 1/mes | Diaria |
| Lead Time for Changes | 4-6 semanas | < 1 día |
| Change Failure Rate | 18% | < 5% |
| MTTR | 4h 20min | < 30 min |

## KPIs de seguridad

| Métrica | Objetivo |
|---|---|
| Mean Time to Patch (Crítica) | < 24h |
| Mean Time to Patch (Alta) | < 7d |
| Cobertura SAST | 100% PRs |
| Cobertura SCA (deps) | 100% builds |
| Secretos en código | 0 |
| Cobertura mTLS interno | 100% |
| Rotación de keys KMS | 90 días |

## KPIs de costo

| Métrica | Objetivo |
|---|---|
| Costo por transacción | < $0.0008 |
| % Spot/Savings Plans | ≥ 60% compute |
| Cost anomaly detection | activo |
| Tagging cobertura | 100% recursos |

## KPIs de sostenibilidad

| Métrica | Objetivo |
|---|---|
| Utilización CPU promedio | 50-70% |
| Imágenes ARM (Graviton) | ≥ 50% workloads |
| Datos archivados a Glacier | ≥ 80% > 90 días |

## SLIs de observabilidad

- 100% requests con `traceId` propagado.
- 100% errores con stack + contexto estructurado.
- Métricas RED (Rate, Errors, Duration) por servicio.
- Alertas con severity P1/P2/P3, runbook obligatorio.
