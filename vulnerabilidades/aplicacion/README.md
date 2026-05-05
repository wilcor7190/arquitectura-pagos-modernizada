# Vulnerabilidades — Dominio: Aplicación

| ID | Hallazgo | Severidad | CVSS | Esfuerzo | Estado |
|---|---|---|---|---|---|
| APP-01 | Falta validación de moneda y rangos de monto | Alta | 7.0 | S | Identificada |
| APP-02 | Outbox sin retry exponencial → posible duplicados | Media | 5.0 | S | Identificada |
| APP-03 | Saga sin timeout en paso ACL → starvation | Media | 5.6 | S | Identificada |
| APP-04 | Sin throttling por cuenta de origen | Media | 5.4 | M | Identificada |
| APP-05 | Manejo de errores expone stack en respuesta 5xx | Baja | 3.7 | S | Identificada |

## APP-01 — Sin validación monto/moneda

- **Descripción**: API acepta `amount.value: -100` y monedas no soportadas.
- **Impacto**: Manipulación de estado contable; abuso.
- **Mitigación**: Validation Bean (`@DecimalMin`, allowlist ISO 4217), tests unitarios.
- **Pilar WA**: Security, Reliability.

## APP-02 — Outbox sin backoff

- **Descripción**: Poller publica en bucle, sin backoff exponencial; en saturación de Kafka, retries duplican.
- **Impacto**: Eventos duplicados (consumers idempotentes deben tolerar; pero costo).
- **Mitigación**: Retry con exponential backoff + jitter; circuit breaker; DLQ tras N reintentos.
- **Pilar WA**: Reliability, Performance.

## APP-03 — Saga sin timeout

- **Descripción**: Paso `ACL.reserveFunds` no tiene timeout explícito a nivel saga.
- **Impacto**: Si ACL lento, pool de threads se agota → cascading failure.
- **Mitigación**: Timeout 1.5s por paso + compensación automática.
- **Pilar WA**: Reliability.

## APP-04 — Sin throttling por cuenta

- **Descripción**: API GW limita por IP/JWT pero no por cuenta de origen del pago.
- **Impacto**: Cliente legítimo con creds robadas dispara mil pagos.
- **Mitigación**: Counter per-account en Redis (sliding window) + reglas anti-fraude refuerzan.
- **Pilar WA**: Security.

## APP-05 — Stack en 5xx

- **Descripción**: ExceptionMapper default expone trace en `details`.
- **Impacto**: Information disclosure (rutas, librerías).
- **Mitigación**: Mapper a RFC 7807 con `detail` genérico + `traceId` para soporte.
- **Pilar WA**: Security.
