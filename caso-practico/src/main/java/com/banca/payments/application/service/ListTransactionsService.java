package com.banca.payments.application.service;

import com.banca.payments.application.port.in.ListTransactionsUseCase;
import com.banca.payments.application.port.out.TransactionRepositoryPort;
import com.banca.payments.domain.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Application service implementing ListTransactionsUseCase.
 */
@Service
public class ListTransactionsService implements ListTransactionsUseCase {

    private final TransactionRepositoryPort transactionRepository;

    public ListTransactionsService(TransactionRepositoryPort transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult execute(ListQuery query) {
        Instant from = toInstant(query.from(), true);
        Instant to = toInstant(query.to(), false);

        List<Transaction> transactions = transactionRepository.findByFilters(
            query.status(), from, to, query.page(), query.size()
        );
        long total = transactionRepository.countByFilters(query.status(), from, to);

        int totalPages = query.size() > 0 ? (int) Math.ceil((double) total / query.size()) : 0;

        return new PagedResult(transactions, query.page(), query.size(), total, totalPages);
    }

    private Instant toInstant(LocalDate date, boolean startOfDay) {
        if (date == null) return null;
        return startOfDay
            ? date.atStartOfDay(ZoneOffset.UTC).toInstant()
            : date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusMillis(1);
    }
}
