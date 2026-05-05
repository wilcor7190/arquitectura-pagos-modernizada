# 05 — Roadmap de Migración (24 meses)

## Vista general

| Trimestre | Foco | Hitos clave |
|---|---|---|
| T1 (mes 0-3) | Fundaciones cloud | Landing zone, EKS, MSK, CI/CD, observabilidad |
| T2 (mes 3-6) | Ola 1: capacidades soporte | Notifications, Catalog, BFF nuevo canal |
| T3 (mes 6-9) | Ola 1 cont. + ACL | Auth, ACL hacia legacy, CDC fase 1 |
| T4 (mes 9-12) | Ola 2: transaccionales medios | Recaudos P2G, Anti-Fraud, Customer360 |
| T5 (mes 12-15) | Ola 2 cont. | Recaudos completo, sandbox externo |
| T6 (mes 15-18) | Ola 3: core pagos | Payments P2P, Ledger inicial |
| T7 (mes 18-21) | Ola 3 cont. | Payments P2B, Settlement, Reconciliation T+0 |
| T8 (mes 21-24) | Decommission | OSB apagado, monolito reducido |

## Criterios de cutover por capacidad

| Criterio | Umbral |
|---|---|
| Cobertura tests E2E | ≥ 90% |
| Shadow comparison | < 0.1% mismatches |
| Latencia paridad | nuevo ≤ legacy +10% |
| Disponibilidad post-cutover (30d) | ≥ SLO |
| Runbooks + on-call | listos |
| Plan rollback | testeado |

## KPIs por fase

| Fase | TPS migrado | TTM | Disponibilidad |
|---|---|---|---|
| T2 | 5% (notif) | 4 sem | 99.9% |
| T4 | 25% | 3 sem | 99.9% |
| T6 | 60% | 2 sem | 99.95% |
| T8 | 100% | < 6 sem | 99.95% |

## Riesgos del roadmap

| Riesgo | Probabilidad | Mitigación |
|---|---|---|
| Demora en core legacy team | Alta | Squad de integración dedicado |
| Incidente productivo en cutover | Media | Canary + rollback < 5 min |
| Skill gap | Media | Programa upskilling + partner cloud |
| Fatiga organizacional | Media | Quick wins visibles cada trimestre |
| Coste mayor al estimado | Media | FinOps weekly + budgets |
