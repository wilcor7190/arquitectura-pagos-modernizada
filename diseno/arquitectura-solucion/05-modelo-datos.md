# 05 — Modelo de Datos (resumen)

## Estrategia: Polyglot Persistence

Cada servicio elige el motor adecuado a su patrón de acceso. Ver [ADR-004](../../decisiones/ADR-004-polyglot-persistence.md).

| Servicio | Motor | Razón |
|---|---|---|
| payments | Aurora PostgreSQL | ACID + relaciones + outbox |
| recaudos | Aurora PostgreSQL | ACID + catálogo |
| ledger | Aurora PostgreSQL (append-only) + S3 snapshots | Integridad + WORM |
| anti-fraud | DynamoDB + Redis | Sub-10ms lookup + escala |
| notifications | DynamoDB | Patrón key-value, TTL nativo |
| customer360 | OpenSearch + Redis | Búsqueda full-text + agregación |
| ai-assistant | OpenSearch (vector) | RAG embeddings |
| reconciliation | DynamoDB + S3 | Streaming + archivado |
| catalog | Aurora PG + Redis | Lectura intensiva, datos relacionales |

## Agregado: Transaction (Payments)

```
Transaction (root)
├── id (UUID)
├── idempotencyKey (UNIQUE)
├── type (P2P|P2B|P2G)
├── source: Account
├── target: Account
├── amount: Money (value, currency)
├── status: TransactionStatus
├── fraudScore
├── createdAt, updatedAt
└── events: List<DomainEvent>
```

## Eventos de dominio principales

| Evento | Productor | Consumidores |
|---|---|---|
| `payments.transaction.created` | payments | ledger, fraud, notifications |
| `payments.transaction.authorized` | payments | ledger, settlement |
| `payments.transaction.settled` | settlement | ledger, notifications, reconciliation |
| `payments.transaction.reversed` | payments | ledger, notifications |
| `recaudos.payment.completed` | recaudos | ledger, notifications |
| `fraud.alert.raised` | anti-fraud | compliance, notifications |
| `legacy.account.balance.changed` | accounts-acl (CDC) | customer360, fraud |

## Esquema crítico — payments-service

```sql
CREATE TABLE transaction (
  id UUID PRIMARY KEY,
  idempotency_key VARCHAR(64) UNIQUE NOT NULL,
  type VARCHAR(10) NOT NULL,
  source_account VARCHAR(34) NOT NULL,
  target_account VARCHAR(34) NOT NULL,
  amount NUMERIC(18,2) NOT NULL,
  currency CHAR(3) NOT NULL,
  status VARCHAR(20) NOT NULL,
  fraud_score NUMERIC(4,3),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL,
  version INT NOT NULL DEFAULT 0
);

CREATE TABLE outbox_event (
  id UUID PRIMARY KEY,
  aggregate_id UUID NOT NULL,
  event_type VARCHAR(80) NOT NULL,
  payload JSONB NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL,
  published_at TIMESTAMPTZ
);

CREATE INDEX idx_tx_status_created ON transaction(status, created_at);
CREATE INDEX idx_outbox_unpublished ON outbox_event(occurred_at) WHERE published_at IS NULL;
```

## Retención y ciclo de vida

| Tipo de dato | Caliente | Tibio | Frío | Retención total |
|---|---|---|---|---|
| Transacciones | 90 días Aurora | 1 año S3 Standard | 6 años Glacier | 7 años (regulatorio) |
| Eventos Kafka | 7 días MSK | 90 días S3 | 7 años Glacier | 7 años |
| Logs aplicación | 7 días CloudWatch | 30 días S3 IA | 1 año Glacier | 1 año |
| Audit logs | 90 días | 1 año | 7 años Glacier (Object Lock) | 7 años |
