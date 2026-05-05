# Database Schema — Payments Service

## Diagrama ER

```mermaid
erDiagram
  TRANSACTIONS {
    UUID id PK
    VARCHAR_64 idempotency_key UK
    VARCHAR_20 source_account_id
    VARCHAR_20 destination_account_id
    NUMERIC_15_2 amount
    VARCHAR_3 currency
    VARCHAR_20 status
    TIMESTAMPTZ created_at
    TIMESTAMPTZ updated_at
    BIGINT version
  }

  TRANSACTION_OUTBOX {
    UUID id PK
    UUID aggregate_id FK
    VARCHAR_100 event_type
    JSONB event_payload
    VARCHAR_20 status
    INT attempts
    TIMESTAMPTZ created_at
    TIMESTAMPTZ published_at
    TEXT last_error
    VARCHAR_64 correlation_id
  }

  TRANSACTIONS ||--o{ TRANSACTION_OUTBOX : "aggregate_id"
```

## Indice y Justificacion

| Indice | Columna(s) | Justificacion |
|---|---|---|
| `idx_transactions_status` | `status` | Filtrado por estado en listados |
| `idx_transactions_created_at` | `created_at` | Filtrado por rango de fechas |
| `idx_outbox_status_created` | `(status, created_at)` | Lectura eficiente de eventos PENDING por orden de creacion |

## Control de Concurrencia

La columna `version` en `transactions` implementa **optimistic locking** via `@Version` de JPA. Previene actualizaciones concurrentes perdidas (lost updates).

## Estrategia Cleanup Outbox

El scheduler `KafkaOutboxPublisher` ejecuta diariamente a las 2 AM:

```sql
DELETE FROM transaction_outbox
WHERE status = 'PUBLISHED'
  AND published_at < NOW() - INTERVAL '7 days';
```

El periodo de retencion es configurable via `OUTBOX_CLEANUP_DAYS` (default 7 dias).

Los eventos en estado `FAILED` no se eliminan automaticamente para auditoria y alertas.

## Migraciones Flyway

| Version | Archivo | Descripcion |
|---|---|---|
| V1 | `V1__create_transactions.sql` | Tabla principal de transacciones |
| V2 | `V2__create_outbox.sql` | Tabla outbox para patron Outbox |
| V3 | `V3__indexes.sql` | Indices de rendimiento |
