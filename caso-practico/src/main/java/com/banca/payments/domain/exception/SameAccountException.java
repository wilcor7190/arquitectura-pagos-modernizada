package com.banca.payments.domain.exception;

/**
 * Thrown when source and destination accounts are the same.
 */
public class SameAccountException extends DomainException {

    public SameAccountException(String message) {
        super(message);
    }
}
