# 04 — Estrategia de Despliegue

Ver [ADR-017](../../decisiones/ADR-017-estrategia-despliegue.md).

## Patrones por servicio

| Patrón | Cuándo | Servicios |
|---|---|---|
| **Canary (progressive)** | servicios críticos transaccionales | payments, recaudos, ledger |
| **Blue/Green** | cambios de schema o riesgo alto | aurora migrations, settlement |
| **Rolling Update** | servicios soporte | notifications, catalog, customer360 |
| **Shadow** | comparar nuevo vs legacy | durante Strangler Fig cutover |

## Argo Rollouts

- **Canary 10% → 30% → 50% → 100%** con análisis automatizado.
- **AnalysisTemplate** chequea: error rate, latencia p99, success rate.
- **Auto-rollback** si alguna métrica supera umbral 5 min.
- **Pause manual** opcional entre pasos.

## Métricas de promoción

| Métrica | Umbral | Source |
|---|---|---|
| Error rate | < 0.5% | Prometheus |
| Latencia p99 | < SLO + 10% | Prometheus |
| Success rate | > 99.5% | Prometheus |
| Saturation CPU | < 80% | Prometheus |

## Feature flags (LaunchDarkly o AppConfig)

- Decoupling deploy ↔ release.
- Activación por usuario, %, geo, plan.
- Kill switch para incidentes.

## Database migrations

- Estrategia **expand-contract**:
  1. Expand: agregar columnas/tablas backwards-compatible.
  2. Deploy app dual-read/dual-write.
  3. Backfill datos.
  4. Switch lectura a nuevo schema.
  5. Contract: eliminar lo viejo en release posterior.
- Tools: Flyway / Liquibase, ejecutadas como Job pre-deploy.

## Rollback

- Rollback aplicación: git revert + ArgoCD sync (< 5 min).
- Rollback schema: requiere expand-contract correcto (nunca destructive sin window).
- Rollback infra: terraform apply versión anterior.
