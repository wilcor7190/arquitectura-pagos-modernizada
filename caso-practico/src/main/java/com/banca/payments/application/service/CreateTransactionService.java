package com.banca.payments.application.service;

import com.banca.payments.application.command.CreateTransactionCommand;
import com.banca.payments.application.port.in.CreateTransactionUseCase;
import com.banca.payments.application.port.out.IdempotencyStorePort;
import com.banca.payments.application.port.out.OutboxEventPort;
import com.banca.payments.application.port.out.TransactionRepositoryPort;
import com.banca.payments.domain.event.DomainEvent;
import com.banca.payments.domain.model.AccountId;
import com.banca.payments.domain.model.Currency;
import com.banca.payments.domain.model.Money;
import com.banca.payments.domain.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Application service implementing the CreateTransactionUseCase.
 * Orchestrates domain logic, persistence, and outbox pattern.
 */
@Service
public class CreateTransactionService implements CreateTransactionUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateTransactionService.class);

    private final TransactionRepositoryPort transactionRepository;
    private final OutboxEventPort outboxEventPort;
    private final IdempotencyStorePort idempotencyStore;

    public CreateTransactionService(
            TransactionRepositoryPort transactionRepository,
            OutboxEventPort outboxEventPort,
            IdempotencyStorePort idempotencyStore) {
        this.transactionRepository = transactionRepository;
        this.outboxEventPort = outboxEventPort;
        this.idempotencyStore = idempotencyStore;
    }

    @Override
    @Transactional
    public CreateResult execute(CreateTransactionCommand command) {
        String bodyHash = computeBodyHash(command);

        Optional<IdempotencyStorePort.IdempotencyRecord> existing =
            idempotencyStore.find(command.getIdempotencyKey());

        if (existing.isPresent()) {
            IdempotencyStorePort.IdempotencyRecord record = existing.get();
            if (!record.bodyHash().equals(bodyHash)) {
                throw new IdempotencyConflictException(
                    "Idempotency-Key '" + command.getIdempotencyKey() +
                    "' was already used with a different request body"
                );
            }
            log.info("Idempotency hit for key={}", command.getIdempotencyKey());
            Transaction existingTx = transactionRepository.findById(record.transactionId())
                .orElseThrow(() -> new IllegalStateException(
                    "Idempotency record exists but transaction not found: " + record.transactionId()
                ));
            return new CreateResult(existingTx, false);
        }

        // Build domain objects (validation happens inside value objects)
        Currency currency = Currency.fromCode(command.getCurrency());
        AccountId source = AccountId.of(command.getSourceAccountId());
        AccountId destination = AccountId.of(command.getDestinationAccountId());
        Money money = Money.of(command.getAmount(), currency);

        // Create aggregate (domain events are collected internally)
        Transaction transaction = Transaction.create(
            command.getIdempotencyKey(),
            source,
            destination,
            money
        );

        // Persist transaction + outbox in the same DB transaction
        Transaction saved = transactionRepository.save(transaction);

        for (DomainEvent event : transaction.getDomainEvents()) {
            outboxEventPort.save(event, command.getCorrelationId());
        }
        transaction.clearDomainEvents();

        // Store idempotency record in Redis (best effort, after DB commit)
        idempotencyStore.store(command.getIdempotencyKey(), saved.getId(), bodyHash);

        log.info("Transaction created id={} correlationId={}", saved.getId(), command.getCorrelationId());
        return new CreateResult(saved, true);
    }

    private String computeBodyHash(CreateTransactionCommand command) {
        // Normalized string: sort fields alphabetically for consistency
        String normalized = "amount=" + command.getAmount() +
            "&currency=" + command.getCurrency() +
            "&destination=" + command.getDestinationAccountId() +
            "&source=" + command.getSourceAccountId();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalized.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Thrown when an Idempotency-Key is reused with a different request body.
     */
    public static class IdempotencyConflictException extends RuntimeException {
        public IdempotencyConflictException(String message) {
            super(message);
        }
    }
}
