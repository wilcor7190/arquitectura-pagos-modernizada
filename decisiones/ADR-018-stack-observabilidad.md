# ADR-018: Stack Observabilidad — OpenTelemetry + AMP + AMG + CloudWatch + X-Ray

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** SRE Lead, Líder Plataforma
- **Pilares Well-Architected impactados:** Operational Excellence, Reliability

## Contexto

Necesitamos observabilidad consistente y vendor-neutral; debe escalar a billones de eventos.

## Drivers

- Trazabilidad end-to-end con `traceId` propagado.
- SLOs medibles, error budgets.
- MTTR < 30 min.
- Vendor-neutral en lo posible.

## Opciones consideradas

1. **Datadog / New Relic** — todo-en-uno, costo alto a escala.
2. **OpenTelemetry + AWS Managed (AMP, AMG, CW, X-Ray)** — open standards + managed AWS.
3. **Stack abierto self-hosted** (Prom + Grafana + Loki + Tempo) — control, alta carga ops.

## Decisión

**OpenTelemetry** como SDK + **AWS Managed Prometheus + Grafana + CloudWatch + X-Ray** como backends.

## Consecuencias

### Positivas
- Vendor-neutral en SDK.
- Managed = baja carga operativa.
- Costo controlado vs SaaS APM.

### Negativas / Trade-offs
- Cuatro backends que orquestar (mitigado por Grafana como UI única).

## Validación
- 100% requests con traceId.
- Tiempo de troubleshooting medio < 15 min.

## Referencias
- OpenTelemetry docs.
