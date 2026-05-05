# Diagrama 05 — Clases: Agregado Transaction

```mermaid
classDiagram
    class Transaction {
        <<AggregateRoot>>
        -UUID id
        -String idempotencyKey
        -TransactionType type
        -Account source
        -Account target
        -Money amount
        -TransactionStatus status
        -BigDecimal fraudScore
        -Instant createdAt
        -Instant updatedAt
        -int version
        -List~DomainEvent~ events
        +create(cmd CreatePaymentCmd) Transaction
        +authorize(score) void
        +reject(reason) void
        +settle() void
        +reverse(reason) void
        +pullEvents() List~DomainEvent~
    }

    class Money {
        <<ValueObject>>
        -BigDecimal value
        -Currency currency
        +add(Money) Money
        +subtract(Money) Money
    }

    class Account {
        <<ValueObject>>
        -String iban
        -String holderName
    }

    class TransactionType {
        <<Enum>>
        P2P
        P2B
        P2G
    }

    class TransactionStatus {
        <<Enum>>
        CREATED
        VALIDATED
        AUTHORIZED
        SETTLED
        REJECTED
        REVERSED
    }

    class DomainEvent {
        <<Interface>>
        +UUID aggregateId
        +Instant occurredAt
        +String type
    }

    class TransactionCreated
    class TransactionAuthorized
    class TransactionSettled
    class TransactionReversed

    Transaction "1" --> "1" Money : amount
    Transaction "1" --> "2" Account : source/target
    Transaction "1" --> "1" TransactionType
    Transaction "1" --> "1" TransactionStatus
    Transaction "1" --> "*" DomainEvent
    DomainEvent <|.. TransactionCreated
    DomainEvent <|.. TransactionAuthorized
    DomainEvent <|.. TransactionSettled
    DomainEvent <|.. TransactionReversed
```

## Invariantes del agregado

- `amount.value > 0`
- `source != target`
- `idempotencyKey` único, no nulo
- Estados solo avanzan según máquina (ver diagrama 06)
- Modificaciones siempre incrementan `version` (optimistic locking)
