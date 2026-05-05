# ADR-011: Migración Legacy — Strangler Fig + ACL + CDC

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Cloud, Líder Core Bancario, CTO
- **Pilares Well-Architected impactados:** Reliability, Operational Excellence

## Contexto

Monolito Java + Oracle + OSB tiene 11 años, lógica crítica entrelazada. Reescritura big-bang es inviable: alto riesgo de incidente productivo y bloqueo del negocio.

## Drivers

- Coexistencia mínimo 24 meses.
- 0 downtime para clientes durante migración.
- Capacidad de rollback en cualquier paso.
- Validación con shadow traffic antes del cutover.

## Opciones consideradas

1. **Big-bang** — riesgo extremo, descartado.
2. **Strangler Fig + ACL + CDC** — migración gradual.
3. **Replatform sin reescribir** — solo cambia infra, no resuelve deuda.
4. **Encapsulate Legacy as a Service** — solo expone API; no resuelve escala.

## Decisión

**Elegimos Strangler Fig** con tres pilares:
- **Façade** (API Gateway + feature flags) enruta progresivamente.
- **ACL** (`accounts-acl`) aísla el modelo legacy.
- **CDC** (Debezium) alimenta vistas modernas sin tocar al legacy.

## Consecuencias

### Positivas
- Riesgo controlado, rollback inmediato.
- Negocio sigue operando durante migración.
- Equipos modernos no se acoplan al legacy.

### Negativas / Trade-offs
- Convivencia 24 meses con dos plataformas.
- Costo dual durante migración.
- Esfuerzo de coordinación alto.

## Comparación

| Criterio | Big-bang | Strangler | Replatform |
|---|---|---|---|
| Riesgo | Muy Alto | Bajo | Bajo |
| TTM | 18-24m | gradual | rápido |
| Costo dual | No | Sí (24m) | Sí breve |
| Beneficios | All-or-nothing | Incremental | Limitados |

## Validación

- Shadow comparison < 0.1% mismatches en cada cutover.
- 0 incidentes P1 atribuibles a migración.
- Decommission final OSB en mes 24.

## Referencias
- Fowler, "StranglerFigApplication"
