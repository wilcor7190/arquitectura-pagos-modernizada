package com.banca.payments.application.service;

import com.banca.payments.application.port.in.GetTransactionUseCase;
import com.banca.payments.application.port.out.TransactionRepositoryPort;
import com.banca.payments.domain.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Application service implementing GetTransactionUseCase.
 */
@Service
public class GetTransactionService implements GetTransactionUseCase {

    private final TransactionRepositoryPort transactionRepository;

    public GetTransactionService(TransactionRepositoryPort transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> execute(UUID transactionId) {
        return transactionRepository.findById(transactionId);
    }
}
