package com.banca.payments.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request DTO for POST /v1/transactions.
 */
@Schema(description = "Request body to create a new payment transaction")
public class CreateTransactionRequest {

    @NotBlank(message = "sourceAccountId is required")
    @Pattern(
        regexp = "^[A-Z]{2}[0-9]{18}$",
        message = "sourceAccountId must match pattern ^[A-Z]{2}[0-9]{18}$ (e.g., CO001122334455667788)"
    )
    @Schema(
        description = "Source bank account ID. Format: 2 uppercase letters + 18 digits",
        example = "CO001122334455667788",
        pattern = "^[A-Z]{2}[0-9]{18}$"
    )
    private String sourceAccountId;

    @NotBlank(message = "destinationAccountId is required")
    @Pattern(
        regexp = "^[A-Z]{2}[0-9]{18}$",
        message = "destinationAccountId must match pattern ^[A-Z]{2}[0-9]{18}$ (e.g., CO009988776655443322)"
    )
    @Schema(
        description = "Destination bank account ID. Format: 2 uppercase letters + 18 digits",
        example = "CO009988776655443322",
        pattern = "^[A-Z]{2}[0-9]{18}$"
    )
    private String destinationAccountId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    @DecimalMax(value = "999999999.99", message = "amount must not exceed 999,999,999.99")
    @Digits(integer = 9, fraction = 2, message = "amount must have at most 9 integer digits and 2 decimal places")
    @Schema(
        description = "Transaction amount. Must be between 0.01 and 999,999,999.99",
        example = "1500.50",
        minimum = "0.01",
        maximum = "999999999.99"
    )
    private BigDecimal amount;

    @NotBlank(message = "currency is required")
    @Pattern(
        regexp = "^(USD|EUR|COP|MXN|ARS|PEN|BRL|CLP)$",
        message = "currency must be one of: USD, EUR, COP, MXN, ARS, PEN, BRL, CLP"
    )
    @Schema(
        description = "ISO 4217 currency code. Supported: USD, EUR, COP, MXN, ARS, PEN, BRL, CLP",
        example = "COP",
        allowableValues = {"USD", "EUR", "COP", "MXN", "ARS", "PEN", "BRL", "CLP"}
    )
    private String currency;

    public CreateTransactionRequest() {}

    public String getSourceAccountId() { return sourceAccountId; }
    public void setSourceAccountId(String sourceAccountId) { this.sourceAccountId = sourceAccountId; }

    public String getDestinationAccountId() { return destinationAccountId; }
    public void setDestinationAccountId(String destinationAccountId) { this.destinationAccountId = destinationAccountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
