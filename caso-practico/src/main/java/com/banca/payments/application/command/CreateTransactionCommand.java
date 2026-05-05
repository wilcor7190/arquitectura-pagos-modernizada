package com.banca.payments.application.command;

import java.math.BigDecimal;

/**
 * Command object for creating a new transaction.
 * Application layer — pure Java, no framework dependencies.
 */
public class CreateTransactionCommand {

    private final String idempotencyKey;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final BigDecimal amount;
    private final String currency;
    private final String correlationId;

    public CreateTransactionCommand(
            String idempotencyKey,
            String sourceAccountId,
            String destinationAccountId,
            BigDecimal amount,
            String currency,
            String correlationId) {
        this.idempotencyKey = idempotencyKey;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.correlationId = correlationId;
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getCorrelationId() { return correlationId; }
}
