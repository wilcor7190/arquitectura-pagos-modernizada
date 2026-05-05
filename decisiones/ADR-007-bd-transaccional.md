# ADR-007: Base de Datos Transaccional — Aurora PostgreSQL

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Datos, Tech Lead Pagos
- **Pilares Well-Architected impactados:** Reliability, Performance Efficiency, Cost Optimization

## Contexto

Necesitamos motor relacional ACID para Payments, Recaudos, Ledger, Settlement, Auth y Catalog. Reemplazo de Oracle EE en cloud.

## Drivers

- ACID + relaciones.
- Multi-AZ + DR multi-región < 1s RPO.
- Reducir licencias Oracle (-70%).
- Compatibilidad PostgreSQL (open).
- Throughput 2000+ TPS write.

## Opciones consideradas

1. **Aurora PostgreSQL** — 99.99% SLA, Global DB, Auto-Scaling Storage.
2. **RDS PostgreSQL** — más barato, sin separación compute/storage.
3. **Oracle on RDS** — mantener, pero sigue caro y cierra puerta.
4. **CockroachDB / YugabyteDB** — distribuido nativo, complejidad alta.

## Decisión

**Elegimos Aurora PostgreSQL** (1 writer + 2 readers Multi-AZ, Aurora Global Database para DR).

## Consecuencias

### Positivas
- 99.99% disponibilidad multi-AZ.
- RPO < 1 s a región DR.
- Storage hasta 128 TB sin downtime.
- Compatibilidad open PG → portabilidad.

### Negativas / Trade-offs
- Costo mayor que RDS PG.
- Algunas extensiones PG no soportadas.

## Comparación

| Criterio | Aurora PG | RDS PG | Oracle RDS | Cockroach |
|---|---|---|---|---|
| Disponibilidad | 99.99% | 99.95% | 99.95% | 99.99% |
| RPO multi-region | <1s | min | min | <1s |
| Costo licencias | $0 | $0 | $$$ | $0 |
| Operación | Baja | Baja | Media | Alta |

## Validación

- 0 incidentes de disponibilidad atribuibles a DB en 6 meses.
- p99 query crítica < 10 ms.

## Referencias
- Aurora PG Best Practices.
