# 03 — CDC con Debezium sobre Oracle

## Objetivo

Capturar cambios del legacy Oracle sin tocarlo y publicarlos como eventos en Kafka, alimentando vistas modernas (Customer360, Anti-Fraud, Reconciliation) sin sobrecargar al monolito.

## Arquitectura

```
[Oracle 12c] → LogMiner / XStream → [Debezium Oracle Connector]
                                        │
                                        ▼
                                   [MSK / Kafka]
                                        │
                                        ▼
                       [legacy.account.balance.changed]
                       [legacy.transaction.posted]
                       [legacy.customer.updated]
                                        │
                                        ▼
                  consumers: customer360, fraud, reconciliation
```

## Stack

- **Debezium 2.x** sobre Kafka Connect.
- Conector Oracle (LogMiner para no tocar redo logs directamente).
- **Schema Registry** (Confluent / AWS Glue Schema Registry) con Avro.
- **Outbox pattern** desde el monolito si se requiere control fino (tabla `outbox_legacy`).

## Topics

| Topic | Llave | Particiones |
|---|---|---|
| `legacy.account.balance.changed` | `accountId` | 24 |
| `legacy.transaction.posted` | `transactionId` | 48 |
| `legacy.customer.updated` | `customerId` | 12 |

## Reglas

- **Snapshot inicial** controlado (ventana baja).
- **Heartbeat** cada 5s.
- **Tombstones** para deletes con downstream tolerante.
- **Idempotencia** en consumers (clave + offset).

## Limitaciones

- LogMiner agrega ~3-5% CPU al Oracle source.
- Latencia CDC: 500 ms - 2 s (no es instantáneo).
- Schema changes en Oracle requieren coordinación con consumers.

## Roadmap CDC

| Fase | Foco |
|---|---|
| F1 | Lectura: customer360, dashboards |
| F2 | Eventos para fraud (enriquecimiento) |
| F3 | Reconciliation streaming T+0 |
| F4 | Bidireccional (write-back legacy desde nube via ACL) |
