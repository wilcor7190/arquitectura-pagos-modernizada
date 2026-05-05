package com.banca.payments.domain.exception;

/**
 * Thrown when a monetary amount is invalid (negative, zero, or exceeds maximum).
 */
public class InvalidAmountException extends DomainException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
