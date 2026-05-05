# 03 — Plan de Optimización (FinOps)

## Quick wins (mes 1-3)

| Acción | Ahorro est. |
|---|---|
| Tagging completo + Cost Explorer + Budgets | visibilidad (no $) |
| Apagar Dev/QA fines de semana (cron Lambda) | $1.2k/mes |
| S3 Intelligent-Tiering | -25% en S3 caliente |
| Lifecycle a Glacier para objetos > 90d | -50% storage frío |
| RDS Proxy + Aurora I/O Optimized (si I/O > 30%) | variable |
| Right-sizing nodos sub-utilizados | $1.5k/mes |
| Eliminar EBS volumes huérfanos, snapshots > 30d | $300/mes |

## Mid-term (mes 3-9)

| Acción | Ahorro est. |
|---|---|
| Savings Plans Compute 1y (todo Prod) | -25% EC2 (~$3k/mes) |
| RI Aurora 3y (writer + readers) | -45% Aurora (~$2k/mes) |
| Karpenter consolidación + spot 70% | -35% compute |
| Migrar 50% workloads a Graviton (ARM) | -20% compute (~$1.5k/mes) |
| MSK tiered storage | -40% storage MSK |
| CloudFront cache hit ratio > 85% | -30% egress |
| Reduce CloudWatch log retention | -$200/mes |

## Long-term (mes 9-18)

| Acción | Ahorro est. |
|---|---|
| Anomaly detection (AWS Cost Anomaly) | preventivo |
| FinOps reviews mensuales con squads | cultural |
| Auto-shutdown ambientes no-prod | $2-3k/mes |
| Lambda destination + filtering en logs (sampling 10%) | -50% logs |
| Migrar batch a Spot 100% | -70% batch |
| Compute Savings Plans 3y para baseline estable | -47% baseline |

## KPIs FinOps

| KPI | Objetivo |
|---|---|
| % capacity en Spot | ≥ 60% |
| % capacity en Graviton | ≥ 50% |
| % cobertura SP/RI baseline | ≥ 80% |
| Tagging coverage | 100% |
| Anomaly detection | activo, threshold 15% |
| Showback por squad | mensual |
| Costo/tx | < $0.0008 |
| % workloads no-prod apagados off-hours | ≥ 80% |

## Modelo de governance FinOps

- **FinOps weekly**: squads + finance + arquitectura.
- **Budgets** por cuenta y por squad con alertas 80%/100%.
- **Showback dashboard** en QuickSight.
- **Reserved capacity planning** trimestral.
- **Architecture review** obligatorio para servicios > $5k/mes.

## Sostenibilidad (Pilar WA)

| Práctica | Beneficio |
|---|---|
| Graviton (ARM) | -60% energía vs x86 |
| Right-sizing continuo | menor consumo |
| Spot consolidation | mejor utilización flota |
| Region selection (carbono) | priorizar regiones bajas en carbono cuando aplique |
| S3 lifecycle agresivo | menor storage caliente |
| Caching agresivo (CloudFront, Redis) | menos compute repetido |
