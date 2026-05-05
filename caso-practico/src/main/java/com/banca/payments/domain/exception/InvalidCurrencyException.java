package com.banca.payments.domain.exception;

/**
 * Thrown when an unsupported or invalid ISO 4217 currency code is used.
 */
public class InvalidCurrencyException extends DomainException {

    public InvalidCurrencyException(String message) {
        super(message);
    }
}
