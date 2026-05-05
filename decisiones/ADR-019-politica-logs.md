# ADR-019: Política de Logs — JSON estructurado + retención por categoría

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** SRE Lead, Compliance Officer
- **Pilares Well-Architected impactados:** Operational Excellence, Security, Cost Optimization

## Contexto

Logs eran archivos planos en WLS sin correlación. Necesitamos logs estructurados, correlación E2E, retención por categoría y cumplimiento.

## Drivers

- Búsqueda y correlación rápida.
- Cumplimiento 7 años para auditoría.
- Costo de logs no exceda 8% del bill.
- No PII / PAN en logs.

## Decisión

- **Formato**: JSON estructurado (1 objeto por línea).
- **Campos obligatorios**: `timestamp` (ISO 8601 UTC), `level`, `service`, `version`, `traceId`, `spanId`, `message`. Opcionales: `userId`, `transactionId`, `customerSegment`, etc.
- **Niveles**: ERROR, WARN, INFO, DEBUG (DEBUG off en prod por default).
- **Retención**:
  - Application logs: 7d CloudWatch + 30d S3 IA + 1 año Glacier.
  - Audit logs: 90d CW + 1 año S3 + 7 años Glacier Object Lock (WORM).
  - Security logs: 90d + 1 año + 7 años.
- **Sampling**: 100% de errores; 10% sampling de DEBUG; 1% INFO en endpoints muy hot.
- **Privacidad**: redacción automática (PAN, CVV, contraseñas, tokens) con regex en agente.
- **Inmutabilidad**: audit/security a S3 con Object Lock.

## Consecuencias

### Positivas
- Correlación E2E trivial via `traceId`.
- Costo ajustado por sampling.
- Cumplimiento garantizado.

### Negativas / Trade-offs
- DEBUG sampling puede ocultar issues raros (mitigado: feature flag para subir verbosity ad-hoc).

## Validación
- 0 incidentes de PII en logs.
- Costo logs < 8% bill total.

## Referencias
- Twelve-Factor Logs.
