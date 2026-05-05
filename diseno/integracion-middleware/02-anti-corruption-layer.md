# 02 — Anti-Corruption Layer (accounts-acl)

## Propósito

Aislar el modelo de dominio limpio de los servicios modernos respecto al modelo legacy (SOAP, esquemas Oracle).

## Componentes

```
[microservicios modernos]
        │ DTO limpio
        ▼
   [accounts-acl]
        │ adaptación
        ▼
   [client SOAP/JMS]
        │ WSDL
        ▼
   [OSB → Oracle Legacy]
```

## Responsabilidades del ACL

- Mapear DTOs limpios ↔ XML SOAP.
- Convertir errores legacy en errores de dominio (RFC 7807).
- Aplicar circuit breaker, bulkhead, timeout, retry.
- Cachear catálogos estáticos (Redis, TTL 5 min).
- Emitir métricas RED + traces OTel.
- Punto único de cambio cuando legacy evolucione.

## Configuración Resilience4j

| Política | Valor |
|---|---|
| Timeout llamada SOAP | 1s |
| Circuit breaker (sliding window) | 50 calls, 50% errors → OPEN 30s |
| Retry | 2 reintentos, exponential backoff 100-500 ms, solo 5xx |
| Bulkhead | 50 concurrent calls / endpoint |
| Rate limiter | 200 rps por consumer |

## Endpoints ACL → Legacy

| Operación | SOAP | Latencia objetivo |
|---|---|---|
| consultarSaldo | `consultarSaldoCuenta` | < 200ms p99 |
| reservarFondos | `reservaSaldo` | < 300ms p99 |
| confirmarDebito | `confirmarMovimiento` | < 300ms p99 |
| reversarMovimiento | `reversarOperacion` | < 300ms p99 |
| consultarMovimientos | `consultarHistorial` | < 500ms p99 |

## Estrategia de evolución

1. **Hoy**: ACL ↔ OSB ↔ Oracle.
2. **Fase intermedia**: ACL ↔ OSB; lecturas vía CDC streams.
3. **Futuro**: ACL ↔ API moderna del core (cuando exista).

El consumidor (Payments, Recaudos) **no cambia** cuando evoluciona el legacy.

## Observabilidad

- Trace propagado (B3 + W3C TraceContext).
- Logs estructurados con `legacyOp`, `latencyMs`, `outcome`.
- Métricas: `legacy_calls_total{op,outcome}`, `legacy_latency_seconds_bucket`.
- Alertas: error rate > 1% / 5 min, latencia p99 > SLO sostenida 10 min.
