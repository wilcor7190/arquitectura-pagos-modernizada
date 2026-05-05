# ADR-017: Estrategia de Despliegue — Canary con Argo Rollouts (default)

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Plataforma, SRE Lead
- **Pilares Well-Architected impactados:** Reliability, Operational Excellence

## Contexto

Servicios críticos requieren cero downtime y rollback automático ante anomalías.

## Opciones consideradas

1. **Rolling update** (default Kubernetes) — simple, sin métricas.
2. **Blue/Green** — switch atómico, doble capacidad.
3. **Canary con Argo Rollouts + analysis** — progresivo, métricas, auto-rollback.

## Decisión

- **Canary** por defecto en servicios productivos críticos.
- **Blue/Green** cuando el cambio implica schema o estado.
- **Rolling** en servicios soporte y dev/qa.

## Consecuencias

### Positivas
- Auto-rollback ante regresión de p99/error rate.
- Promoción progresiva 10/30/50/100%.

### Negativas / Trade-offs
- Curva Argo Rollouts.
- Requiere métricas de calidad listas.

## Validación
- 0 incidentes P1 atribuidos a despliegue en 6 meses.
- Tiempo de rollback < 5 min.

## Referencias
- Argo Rollouts docs.
