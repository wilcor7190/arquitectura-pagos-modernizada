package com.banca.payments.application.port.in;

import com.banca.payments.domain.model.Transaction;
import com.banca.payments.domain.model.TransactionStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Input port: list transactions with optional filters and pagination.
 */
public interface ListTransactionsUseCase {

    PagedResult execute(ListQuery query);

    record ListQuery(
        TransactionStatus status,
        LocalDate from,
        LocalDate to,
        int page,
        int size
    ) {}

    record PagedResult(
        List<Transaction> transactions,
        int page,
        int size,
        long totalElements,
        int totalPages
    ) {}
}
