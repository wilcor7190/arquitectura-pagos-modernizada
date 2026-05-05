# ADR-004: Polyglot Persistence — DB por servicio según patrón de acceso

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Arquitectura, Líder Datos
- **Pilares Well-Architected impactados:** Performance Efficiency, Cost Optimization, Reliability

## Contexto

Cada servicio tiene patrones de acceso distintos: pagos (ACID + relaciones), fraude (lookup sub-10ms), customer360 (búsqueda + agregación), notificaciones (key-value, TTL), ledger (append-only inmutable).

## Drivers

- p99 < 600 ms E2E.
- Costos optimizados por workload.
- Escalabilidad independiente.
- Ningún servicio comparte schema con otro.

## Opciones consideradas

1. **Single Aurora PG** — simple, pero un solo perfil de carga.
2. **Polyglot persistence** — motor por caso de uso.
3. **NoSQL universal (DynamoDB)** — escala, pero pierde relacional/joins.

## Decisión

**Elegimos Opción 2** — polyglot:

| Servicio | Motor |
|---|---|
| payments / recaudos / ledger / catalog / auth | Aurora PostgreSQL (Multi-AZ) |
| anti-fraud / notifications / reconciliation | DynamoDB |
| Cache (sesión, fraud features, catalog) | ElastiCache Redis |
| customer360 / ai-assistant | OpenSearch (incl. vector) |
| Archivado / snapshots / logs | S3 + Glacier |

## Consecuencias

### Positivas
- Cada motor optimizado para su patrón.
- Costos alineados al uso (DynamoDB on-demand para spikes, RI Aurora para baseline).
- Escalado independiente.

### Negativas / Trade-offs
- Operación más compleja (varios motores).
- Equipos deben conocer cada uno.

### Neutras
- Backups y DR diferenciados.

## Comparación

| Criterio | Single Aurora | Polyglot | DynamoDB only |
|---|---|---|---|
| Performance variada | Limitada | Óptima | Óptima |
| Costo total | Medio-Alto | Optimizado | Variable |
| Complejidad ops | Baja | Media-Alta | Media |
| Vendor lock-in | Bajo | Medio | Alto |

## Validación

- Latencias por motor: PG p99 < 10 ms (queries indexadas), DynamoDB p99 < 5 ms, Redis p99 < 1 ms.
- Costo BD < 35% del total cloud.

## Referencias

- AWS Database Freedom whitepaper.
- Polyglot Persistence — Fowler.
