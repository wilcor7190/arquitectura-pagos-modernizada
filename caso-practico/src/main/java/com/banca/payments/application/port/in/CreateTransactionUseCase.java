package com.banca.payments.application.port.in;

import com.banca.payments.application.command.CreateTransactionCommand;
import com.banca.payments.domain.model.Transaction;

/**
 * Input port: create a new transaction.
 * Returns the persisted transaction (new or existing via idempotency).
 */
public interface CreateTransactionUseCase {

    /**
     * @param command the creation command
     * @return CreateResult containing the transaction and whether it was newly created
     */
    CreateResult execute(CreateTransactionCommand command);

    record CreateResult(Transaction transaction, boolean isNew) {}
}
