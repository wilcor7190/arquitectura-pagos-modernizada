# 05 — Casos de Uso Críticos

Priorización de casos de uso que la nueva plataforma debe atender. Numeración por valor + criticidad.

## CU-01 — Pago P2P (Person-to-Person)

| Atributo | Valor |
|---|---|
| Volumen | 3.5M/día |
| Latencia objetivo | p99 < 600 ms |
| Disponibilidad | 99.95% |
| Idempotencia | Obligatoria (Idempotency-Key) |
| Patrón | Saga orquestada |
| Microservicios | Channel-BFF, Payments, Anti-Fraud, Accounts-ACL, Ledger, Notifications |

## CU-02 — Pago P2B (a comercio)

| Atributo | Valor |
|---|---|
| Volumen | 2.1M/día |
| Latencia objetivo | p99 < 800 ms |
| Particularidad | Settlement diferido + comisión |
| Microservicios | Payments, Merchants, Settlement, Ledger |

## CU-03 — Recaudo de servicios públicos

| Atributo | Valor |
|---|---|
| Volumen | 900k/día |
| Latencia objetivo | p99 < 1 s |
| Particularidad | Catálogo dinámico de convenios + validación contra emisor |
| Microservicios | Recaudos, Catalog, EmisorACL, Ledger |

## CU-04 — Consulta de saldo y movimientos

| Atributo | Valor |
|---|---|
| Volumen | 12M/día |
| Latencia objetivo | p99 < 250 ms |
| Patrón | CQRS — proyección read-side desde eventos |
| Cache | Redis con TTL 30s |

## CU-05 — Reverso de transacción

| Atributo | Valor |
|---|---|
| Volumen | 80k/día |
| Latencia objetivo | p99 < 1.5 s |
| Particularidad | Compensación Saga + auditoría reforzada |

## CU-06 — Anti-fraude en tiempo real

| Atributo | Valor |
|---|---|
| Volumen | igual a CU-01+02+03 |
| Latencia objetivo | < 80 ms (sincrónico inline) |
| Patrón | Feature store + modelo ML servido |
| Tecnología | Bedrock/SageMaker + Redis feature store |

## CU-07 — Conciliación con redes de pago

| Atributo | Valor |
|---|---|
| Frecuencia | Streaming continuo (vs T+1 actual) |
| Patrón | Event sourcing + ledger inmutable |
| Microservicios | Reconciliation, Ledger, Settlement |

## CU-08 — Notificaciones multicanal

| Atributo | Valor |
|---|---|
| Volumen | 8M/día |
| Canales | Push, SMS, email, webhook |
| Patrón | Pub/Sub fan-out (SNS+SQS) |

## CU-09 — Open Banking / APIs externas

| Atributo | Valor |
|---|---|
| Volumen | 1M/día (creciendo) |
| Latencia objetivo | p99 < 1 s |
| Seguridad | OAuth 2.0 + mTLS + FAPI |
| Microservicios | API Gateway público + Consent Service |

## CU-10 — Asistente IA para soporte interno

| Atributo | Valor |
|---|---|
| Patrón | RAG + MCP server |
| Volumen | 5k consultas/día |
| Tecnología | Bedrock Claude + OpenSearch (vectores) |

## Mapa de dependencias críticas

```
CU-01,02,03 ─┬─> CU-06 (anti-fraude)
             ├─> CU-08 (notificaciones)
             └─> CU-07 (conciliación)
CU-04 <──── eventos (CU-01,02,03)
CU-05 ─── compensa CU-01,02,03
```
