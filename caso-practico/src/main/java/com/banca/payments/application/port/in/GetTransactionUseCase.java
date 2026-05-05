package com.banca.payments.application.port.in;

import com.banca.payments.domain.model.Transaction;

import java.util.Optional;
import java.util.UUID;

/**
 * Input port: retrieve a single transaction by ID.
 */
public interface GetTransactionUseCase {

    Optional<Transaction> execute(UUID transactionId);
}
