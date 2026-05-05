package com.banca.payments.domain.model;

import com.banca.payments.domain.exception.DomainException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable value object representing a bank account identifier.
 * Format: 2 uppercase letters followed by 18 digits (e.g., CO001122334455667788).
 * Domain layer — no Spring/JPA dependencies.
 */
public final class AccountId {

    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{18}$");

    private final String value;

    private AccountId(String value) {
        this.value = value;
    }

    public static AccountId of(String value) {
        Objects.requireNonNull(value, "AccountId value must not be null");
        if (!ACCOUNT_PATTERN.matcher(value).matches()) {
            throw new DomainException(
                "Invalid account ID format: '" + value + "'. Expected pattern: ^[A-Z]{2}[0-9]{18}$"
            );
        }
        return new AccountId(value);
    }

    public String getValue() {
        return value;
    }

    public boolean isSameAs(AccountId other) {
        return this.equals(other);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AccountId)) return false;
        AccountId accountId = (AccountId) o;
        return Objects.equals(value, accountId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
