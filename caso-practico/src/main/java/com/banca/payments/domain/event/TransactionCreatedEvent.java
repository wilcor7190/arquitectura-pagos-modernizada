package com.banca.payments.domain.event;

import com.banca.payments.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a new transaction is created.
 * Domain layer — no Spring/JPA dependencies.
 */
public final class TransactionCreatedEvent implements DomainEvent {

    public static final String EVENT_TYPE = "payments.transaction.created";
    public static final String EVENT_VERSION = "1.0";

    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID aggregateId;
    private final UUID transactionId;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final BigDecimal amount;
    private final String currency;
    private final String status;
    private final Instant createdAt;

    private TransactionCreatedEvent(
            UUID eventId,
            Instant occurredAt,
            UUID aggregateId,
            UUID transactionId,
            String sourceAccountId,
            String destinationAccountId,
            BigDecimal amount,
            String currency,
            String status,
            Instant createdAt) {
        this.eventId = eventId;
        this.occurredAt = occurredAt;
        this.aggregateId = aggregateId;
        this.transactionId = transactionId;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static TransactionCreatedEvent from(Transaction transaction) {
        return new TransactionCreatedEvent(
            UUID.randomUUID(),
            Instant.now(),
            transaction.getId(),
            transaction.getId(),
            transaction.getSourceAccountId().getValue(),
            transaction.getDestinationAccountId().getValue(),
            transaction.getMoney().getAmount(),
            transaction.getMoney().getCurrency().name(),
            transaction.getStatus().name(),
            transaction.getCreatedAt()
        );
    }

    @Override public UUID getEventId() { return eventId; }
    @Override public String getEventType() { return EVENT_TYPE; }
    @Override public String getEventVersion() { return EVENT_VERSION; }
    @Override public Instant getOccurredAt() { return occurredAt; }
    @Override public UUID getAggregateId() { return aggregateId; }

    public UUID getTransactionId() { return transactionId; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
