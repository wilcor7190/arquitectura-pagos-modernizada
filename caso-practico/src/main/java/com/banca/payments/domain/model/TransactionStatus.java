package com.banca.payments.domain.model;

/**
 * Transaction lifecycle states.
 * Domain layer — no Spring/JPA dependencies.
 */
public enum TransactionStatus {
    CREATED,
    VALIDATED,
    AUTHORIZED,
    SETTLED,
    REJECTED,
    REVERSED
}
