# ADR-009: Estrategia DR/BCP — Pilot Light Multi-Región

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Cloud, BCP Officer, FinOps
- **Pilares Well-Architected impactados:** Reliability, Cost Optimization

## Contexto

Plataforma core de pagos requiere RTO 30 min / RPO 5 min. Multi-Site Active-Active es costoso; backup-restore no cumple RTO.

## Drivers

- RTO 30 min (regional), RPO 5 min.
- Costo DR < 25% del costo prod.
- Pruebas trimestrales realistas.

## Opciones consideradas

1. **Backup & Restore** — RTO horas; no cumple.
2. **Pilot Light** — datos replicados, compute mínimo en DR.
3. **Warm Standby** — réplica a escala reducida activa.
4. **Multi-Site Active-Active** — cero RTO, costo doble, complejidad.

## Decisión

**Elegimos Pilot Light**: Aurora Global DB + DDB Global Tables + S3 CRR + EKS DR mínimo + ECR replication, escalando bajo demanda en failover (Karpenter).

## Consecuencias

### Positivas
- Cumple RTO 30 min con margen.
- Costo DR ~15-20% del prod.
- Datos siempre actualizados (RPO < 1 s en DBs).

### Negativas / Trade-offs
- Compute escala en failover → ~5-10 min de scale-up adicional.
- Requiere automatización rigurosa (runbooks + scripts).

## Comparación

| Criterio | Backup&Restore | Pilot Light | Warm Standby | Active-Active |
|---|---|---|---|---|
| RTO | horas | 15-30 min | 5-10 min | <1 min |
| RPO | horas | <1 min | <1 min | 0 |
| Costo DR (% prod) | 5% | 15-20% | 50% | 100%+ |
| Complejidad | Baja | Media | Media-Alta | Muy Alta |

## Validación

- DR drill trimestral cumple RTO/RPO.
- Documentación runbook actualizada cada drill.

## Referencias
- AWS Disaster Recovery Whitepaper.
