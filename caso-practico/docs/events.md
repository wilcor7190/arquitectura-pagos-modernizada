# Kafka Events — Payments Service

## Topico: `payments.transaction.created`

Publicado cuando una transaccion es creada exitosamente. Garantia: at-least-once via Outbox Pattern.

## Schema del Evento v1.0

```json
{
  "eventId": "uuid-v4",
  "eventType": "payments.transaction.created",
  "eventVersion": "1.0",
  "occurredAt": "2026-05-04T10:30:00Z",
  "aggregateId": "uuid-de-la-transaccion",
  "data": {
    "transactionId": "550e8400-e29b-41d4-a716-446655440000",
    "sourceAccountId": "CO001122334455667788",
    "destinationAccountId": "CO009988776655443322",
    "amount": "1500.50",
    "currency": "COP",
    "status": "CREATED",
    "createdAt": "2026-05-04T10:30:00Z"
  }
}
```

## Headers Kafka Obligatorios

| Header | Descripcion | Ejemplo |
|---|---|---|
| `X-Event-Id` | UUID unico del evento | `a1b2c3d4-...` |
| `X-Event-Type` | Tipo del evento | `payments.transaction.created` |
| `X-Event-Version` | Version semantica | `1.0` |
| `X-Correlation-Id` | ID de correlacion para tracing | `trace-abc-123` |
| `X-Source-Service` | Servicio origen | `payments-service` |

## Versionado de Eventos

Se usa semver simplificado: `MAJOR.MINOR`

- `MINOR` bump: campos nuevos opcionales (backward compatible)
- `MAJOR` bump: campos eliminados o renombrados (breaking change)

El campo `eventVersion` en el payload permite a los consumidores filtrar por version.

## Convenciones Naming Kafka

- **Topico**: `{dominio}.{agregado}.{accion}` → `payments.transaction.created`
- **Clave del mensaje**: UUID del agregado (garantiza orden dentro de una particion)
- **Particiones**: 3 (configurable)
- **Retention**: default 7 dias

## Garantias de Entrega

El patron Outbox garantiza que:
1. El evento se persiste en `transaction_outbox` en la misma transaccion DB que la transaccion de pago
2. El publisher asincrono publica a Kafka con `acks=all` y `enable.idempotence=true`
3. En caso de fallo, reintenta hasta 5 veces. Al superar el limite, el evento queda en estado `FAILED`
4. Los consumidores deben manejar duplicados (at-least-once delivery)
