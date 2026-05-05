package com.banca.payments.domain.model;

import com.banca.payments.domain.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable value object representing a monetary amount with a currency.
 * Domain layer — no Spring/JPA dependencies.
 */
public final class Money {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");
    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");

    private final BigDecimal amount;
    private final Currency currency;

    private Money(BigDecimal amount, Currency currency) {
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount must not be null");
        Objects.requireNonNull(currency, "Currency must not be null");

        if (amount.compareTo(MIN_AMOUNT) < 0) {
            throw new InvalidAmountException(
                "Amount must be greater than 0. Received: " + amount
            );
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidAmountException(
                "Amount exceeds maximum allowed value of " + MAX_AMOUNT + ". Received: " + amount
            );
        }
        return new Money(amount, currency);
    }

    public static Money of(String amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount string must not be null");
        try {
            return of(new BigDecimal(amount), currency);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Invalid amount format: " + amount);
        }
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money)) return false;
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 && currency == money.currency;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.name();
    }
}
