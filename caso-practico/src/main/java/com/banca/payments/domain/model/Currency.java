package com.banca.payments.domain.model;

import com.banca.payments.domain.exception.InvalidCurrencyException;

/**
 * Closed enum of supported ISO 4217 currencies.
 * Domain layer — no Spring/JPA dependencies.
 */
public enum Currency {
    USD, EUR, COP, MXN, ARS, PEN, BRL, CLP;

    public static Currency fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new InvalidCurrencyException("Currency code must not be null or blank");
        }
        try {
            return Currency.valueOf(code.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCurrencyException(
                "Currency '" + code + "' is not supported. Allowed: USD, EUR, COP, MXN, ARS, PEN, BRL, CLP"
            );
        }
    }
}
