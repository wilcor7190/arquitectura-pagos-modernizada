package com.banca.payments.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for transaction endpoints.
 */
@Schema(description = "Payment transaction details")
public class TransactionResponse {

    @Schema(description = "Unique transaction identifier", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Idempotency key used to create the transaction", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String idempotencyKey;

    @Schema(description = "Source account ID", example = "CO001122334455667788")
    private String sourceAccountId;

    @Schema(description = "Destination account ID", example = "CO009988776655443322")
    private String destinationAccountId;

    @Schema(description = "Transaction amount", example = "1500.50")
    private BigDecimal amount;

    @Schema(description = "Currency code", example = "COP")
    private String currency;

    @Schema(description = "Current transaction status", example = "CREATED",
        allowableValues = {"CREATED", "VALIDATED", "AUTHORIZED", "SETTLED", "REJECTED", "REVERSED"})
    private String status;

    @Schema(description = "Creation timestamp (UTC)", example = "2026-05-04T10:30:00Z")
    private Instant createdAt;

    @Schema(description = "Last update timestamp (UTC)", example = "2026-05-04T10:30:00Z")
    private Instant updatedAt;

    public TransactionResponse() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getSourceAccountId() { return sourceAccountId; }
    public void setSourceAccountId(String sourceAccountId) { this.sourceAccountId = sourceAccountId; }

    public String getDestinationAccountId() { return destinationAccountId; }
    public void setDestinationAccountId(String destinationAccountId) { this.destinationAccountId = destinationAccountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
