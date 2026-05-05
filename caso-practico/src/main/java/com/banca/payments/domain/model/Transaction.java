package com.banca.payments.domain.model;

import com.banca.payments.domain.event.DomainEvent;
import com.banca.payments.domain.event.TransactionCreatedEvent;
import com.banca.payments.domain.exception.DomainException;
import com.banca.payments.domain.exception.SameAccountException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Transaction aggregate root.
 * Contains all business logic for payment transactions.
 * Domain layer — NO Spring/JPA/Kafka annotations. Pure Java only.
 */
public class Transaction {

    private final UUID id;
    private final String idempotencyKey;
    private final AccountId sourceAccountId;
    private final AccountId destinationAccountId;
    private final Money money;
    private TransactionStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Long version;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Transaction(
            UUID id,
            String idempotencyKey,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money money,
            TransactionStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.money = money;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    /**
     * Factory method to create a new transaction, applying all domain validations.
     */
    public static Transaction create(
            String idempotencyKey,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money money) {

        Objects.requireNonNull(idempotencyKey, "Idempotency key must not be null");
        Objects.requireNonNull(sourceAccountId, "Source account must not be null");
        Objects.requireNonNull(destinationAccountId, "Destination account must not be null");
        Objects.requireNonNull(money, "Money must not be null");

        if (idempotencyKey.isBlank()) {
            throw new DomainException("Idempotency key must not be blank");
        }

        if (sourceAccountId.isSameAs(destinationAccountId)) {
            throw new SameAccountException(
                "Source and destination accounts must be different: " + sourceAccountId.getValue()
            );
        }

        Instant now = Instant.now();
        Transaction tx = new Transaction(
            UUID.randomUUID(),
            idempotencyKey,
            sourceAccountId,
            destinationAccountId,
            money,
            TransactionStatus.CREATED,
            now,
            now,
            0L
        );

        tx.domainEvents.add(TransactionCreatedEvent.from(tx));
        return tx;
    }

    /**
     * Reconstitute a transaction from persistence (no domain events fired).
     */
    public static Transaction reconstitute(
            UUID id,
            String idempotencyKey,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money money,
            TransactionStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version) {
        return new Transaction(id, idempotencyKey, sourceAccountId, destinationAccountId,
            money, status, createdAt, updatedAt, version);
    }

    public void validate() {
        transitionTo(TransactionStatus.VALIDATED);
    }

    public void authorize() {
        if (this.status != TransactionStatus.VALIDATED) {
            throw new DomainException("Transaction must be VALIDATED before AUTHORIZED. Current: " + this.status);
        }
        transitionTo(TransactionStatus.AUTHORIZED);
    }

    public void settle() {
        if (this.status != TransactionStatus.AUTHORIZED) {
            throw new DomainException("Transaction must be AUTHORIZED before SETTLED. Current: " + this.status);
        }
        transitionTo(TransactionStatus.SETTLED);
    }

    public void reject(String reason) {
        transitionTo(TransactionStatus.REJECTED);
    }

    public void reverse() {
        if (this.status != TransactionStatus.SETTLED) {
            throw new DomainException("Only SETTLED transactions can be REVERSED. Current: " + this.status);
        }
        transitionTo(TransactionStatus.REVERSED);
    }

    private void transitionTo(TransactionStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    // Getters
    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public AccountId getSourceAccountId() { return sourceAccountId; }
    public AccountId getDestinationAccountId() { return destinationAccountId; }
    public Money getMoney() { return money; }
    public TransactionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", status=" + status + ", money=" + money + "}";
    }
}
