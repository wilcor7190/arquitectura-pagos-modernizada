# 02 — SLOs y Error Budgets

## SLOs por servicio crítico

| Servicio | SLI | SLO | Window |
|---|---|---|---|
| payments-service | success rate (200/2xx) | 99.95% | 30 días |
| payments-service | p99 latencia | < 600 ms | 30 días |
| recaudos-service | success rate | 99.9% | 30 días |
| recaudos-service | p99 latencia | < 800 ms | 30 días |
| anti-fraud-service | p99 latencia | < 80 ms | 30 días |
| accounts-acl | success rate | 99.5% | 30 días |
| ledger-service | event processing lag | < 200 ms | 30 días |
| API Gateway | success rate | 99.95% | 30 días |

## Error budgets

| Servicio | Budget mensual | Significado |
|---|---|---|
| payments 99.95% | 21.6 min | si se consume → freeze releases riesgosos |
| recaudos 99.9% | 43.2 min | idem |
| API GW 99.95% | 21.6 min | idem |

## Política de error budget

- **>50% restante**: feature dev normal.
- **20-50% restante**: priorizar deuda y reliability.
- **<20%**: freeze de releases excepto fix.
- **<0% (excedido)**: post-mortem obligatorio + SRE control de releases.

## Métricas como código

- Definidas en YAML versionado.
- Aplicadas vía Terraform a Prometheus + Grafana.
- Cambios en SLO requieren approval producto + SRE.

## Burn rate alerts

| Severidad | Burn rate | Acción |
|---|---|---|
| Page (P1) | 14.4× (1h window consumiría 2% budget) | despertar on-call |
| Ticket (P2) | 6× (6h window) | crear incidente |
| Notice (P3) | 3× (1d window) | informar squad |

## Reportes

- Semanal: dashboard de SLOs por squad.
- Mensual: review con producto + arquitectura.
- Trimestral: ajuste SLOs basado en datos reales.
