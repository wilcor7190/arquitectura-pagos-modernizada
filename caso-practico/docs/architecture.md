# Arquitectura del Payments Service

## Arquitectura Hexagonal (Ports & Adapters)

```mermaid
graph TB
  subgraph "Inbound Adapters"
    HTTP[HTTP / REST Controller]
  end

  subgraph "Application Layer"
    CUC[CreateTransactionUseCase]
    GUC[GetTransactionUseCase]
    LUC[ListTransactionsUseCase]
  end

  subgraph "Domain Model (puro Java)"
    TX[Transaction Aggregate]
    MN[Money Value Object]
    AC[AccountId Value Object]
    CR[Currency Enum]
    EV[TransactionCreatedEvent]
  end

  subgraph "Output Ports"
    RP[TransactionRepositoryPort]
    OP[OutboxEventPort]
    IP[IdempotencyStorePort]
  end

  subgraph "Outbound Adapters"
    JPA[JPA Repository Adapter]
    OBX[Outbox Event Adapter]
    RDS[Redis Idempotency Adapter]
    KFK[Kafka Outbox Publisher]
  end

  subgraph "Infrastructure"
    PG[(PostgreSQL 16)]
    KF[(Apache Kafka)]
    RD[(Redis 7)]
  end

  HTTP --> CUC
  HTTP --> GUC
  HTTP --> LUC
  CUC --> TX
  CUC --> RP
  CUC --> OP
  CUC --> IP
  GUC --> RP
  LUC --> RP
  TX --> MN
  TX --> AC
  TX --> CR
  TX --> EV
  RP --> JPA
  OP --> OBX
  IP --> RDS
  JPA --> PG
  OBX --> PG
  RDS --> RD
  KFK --> PG
  KFK --> KF
```

## Diagrama de Secuencia — POST /v1/transactions

```mermaid
sequenceDiagram
  participant C as HTTP Client
  participant CTR as TransactionController
  participant SVC as CreateTransactionService
  participant IDP as IdempotencyStore (Redis)
  participant DOM as Transaction (Domain)
  participant REP as TransactionRepository (JPA)
  participant OBX as OutboxEvent (JPA)
  participant PG as PostgreSQL
  participant PUB as KafkaOutboxPublisher
  participant KFK as Kafka

  C->>CTR: POST /v1/transactions<br/>Idempotency-Key: X
  CTR->>CTR: Resolve/generate correlationId
  CTR->>CTR: Validate Bean constraints (@Valid)
  CTR->>SVC: execute(CreateTransactionCommand)

  SVC->>IDP: find(idempotencyKey)
  alt Key exists, same body hash
    IDP-->>SVC: IdempotencyRecord found
    SVC->>REP: findById(existingTxId)
    REP-->>SVC: Transaction
    SVC-->>CTR: CreateResult(tx, isNew=false)
    CTR-->>C: 200 OK + TransactionResponse
  else Key exists, different body hash
    IDP-->>SVC: IdempotencyRecord found (different hash)
    SVC-->>CTR: IdempotencyConflictException
    CTR-->>C: 409 Conflict + Problem Details
  else Key not found
    IDP-->>SVC: empty
    SVC->>DOM: Transaction.create(key, source, dest, money)
    DOM->>DOM: Validate domain rules
    DOM->>DOM: Raise TransactionCreatedEvent
    DOM-->>SVC: Transaction aggregate
    SVC->>PG: BEGIN TRANSACTION
    SVC->>REP: save(transaction)
    REP->>PG: INSERT INTO transactions
    SVC->>OBX: save(event, correlationId)
    OBX->>PG: INSERT INTO transaction_outbox (PENDING)
    SVC->>PG: COMMIT
    SVC->>IDP: store(key, txId, bodyHash) [best-effort]
    SVC-->>CTR: CreateResult(tx, isNew=true)
    CTR-->>C: 201 Created + Location header + TransactionResponse
  end

  Note over PUB,KFK: Async (scheduled every 1000ms)
  PUB->>PG: SELECT * FROM transaction_outbox WHERE status=PENDING LIMIT 100
  PG-->>PUB: OutboxEvent list
  PUB->>KFK: Publish to payments.transaction.created
  KFK-->>PUB: Ack
  PUB->>PG: UPDATE status=PUBLISHED, published_at=now()
```

## Justificacion de Patrones

### Hexagonal Architecture
El dominio (Transaction, Money, AccountId, Currency) no importa ninguna clase de Spring, JPA, Kafka ni Redis. Solo usa `java.*`. Esto permite testear la logica de negocio sin levantar el contexto de Spring. Los puertos son interfaces definidas en `application.port.*`, implementadas por adapters en `adapter.out.*`.

### Outbox Pattern
Garantiza que el evento `transaction.created` se publique a Kafka **si y solo si** la transaccion se persiste en PostgreSQL. Ambas operaciones ocurren en la misma transaccion JPA. Un scheduler separado lee los eventos PENDING y los publica. Si Kafka esta caido, los eventos quedan en la DB y se reintentan hasta 5 veces. Esto elimina el problema de two-phase commit entre DB y broker.

### Idempotencia con Redis
El header `Idempotency-Key` (UUID v4 provisto por el cliente) se almacena en Redis con el SHA-256 del body normalizado y un TTL de 24h. Permite detectar duplicados exactos (mismo body → 200 OK) y detectar reutilizacion maliciosa de la clave con body diferente (→ 409 Conflict).

## Trade-offs

| Decision | Ventaja | Costo |
|---|---|---|
| Hexagonal estricto | Testabilidad total, independencia de frameworks | Mas archivos, mas mappers |
| Outbox sincrono (scheduler) | Simple, sin dependencias adicionales | Latencia de hasta poll-interval-ms |
| Redis para idempotencia | Rapido, TTL automatico | Best-effort: si Redis cae, puede haber duplicados |
| PostgreSQL JSONB para outbox | Sin schema adicional para payloads | Consultas JSONB menos eficientes que columnas |
