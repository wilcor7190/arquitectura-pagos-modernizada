# 04 — Persistencia Cloud

## Aurora PostgreSQL (transaccional)

Ver [ADR-007](../../decisiones/ADR-007-bd-transaccional.md).

| Atributo | Valor |
|---|---|
| Engine | Aurora PostgreSQL 15 |
| Topología | 1 writer + 2 readers Multi-AZ |
| Instance | db.r6g.2xlarge (writer), db.r6g.xlarge (readers) |
| Backup | Continuous + 35 días retention |
| Encryption | KMS at rest + TLS in transit |
| Performance Insights | activado |
| Aurora Global Database | a us-west-2 (DR), RPO < 1s |
| Storage Auto-scaling | hasta 64 TB |

### Sizing

- Volumen actual: 18 TB → comienza Aurora con 4 TB (post-purga); resto archivado a S3.
- Conexiones: RDS Proxy entre EKS y Aurora (pool, failover transparente).
- TPS objetivo: 2000 (writer) — Aurora soporta hasta ~6x esa carga con r6g.2xlarge.

## DynamoDB

| Tabla | Modo | RCU/WCU | Uso |
|---|---|---|---|
| fraud_features | On-Demand | adaptativo | feature store por cliente |
| notification_state | On-Demand | adaptativo | TTL 30 días |
| reconciliation_buffer | Provisioned + auto-scale | base 1k, max 5k | T+0 streaming |
| processed_events | On-Demand | adaptativo | inbox idempotencia |

- Global Tables a us-west-2 para fraud y notifications.
- DynamoDB Streams → Lambda para proyecciones.

## ElastiCache Redis

- 2 clusters: `cache-app` (sesión, fraud features) y `cache-data` (catalog, customer360).
- Modo: cluster mode enabled, 3 shards × 2 réplicas.
- Instance: cache.r6g.large.
- TLS + AUTH habilitado.

## OpenSearch

- 3 master nodes + 6 data nodes (warm/hot).
- Versión 2.x con plugin de vectores (k-NN) para RAG.
- UltraWarm para datos > 30 días.
- Snapshots a S3 diarios.

## S3

| Bucket | Clase | Lifecycle | Object Lock |
|---|---|---|---|
| `pagos-audit-logs` | Standard → Glacier IR (30d) → Deep Archive (1y) | 7 años | WORM 7 años |
| `pagos-ledger-snapshots` | Standard → Glacier (90d) | 7 años | WORM |
| `pagos-data-lake` | Intelligent-Tiering | 5 años | No |
| `pagos-backups` | Standard → Glacier IR | 90 días | No |

Todos con SSE-KMS, versionado, replicación cross-region a DR.
