package com.banca.payments.application;

import com.banca.payments.application.command.CreateTransactionCommand;
import com.banca.payments.application.port.in.CreateTransactionUseCase.CreateResult;
import com.banca.payments.application.port.out.IdempotencyStorePort;
import com.banca.payments.application.port.out.OutboxEventPort;
import com.banca.payments.application.port.out.TransactionRepositoryPort;
import com.banca.payments.application.service.CreateTransactionService;
import com.banca.payments.application.service.CreateTransactionService.IdempotencyConflictException;
import com.banca.payments.domain.exception.InvalidCurrencyException;
import com.banca.payments.domain.exception.SameAccountException;
import com.banca.payments.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateTransactionServiceTest {

    @Mock
    private TransactionRepositoryPort transactionRepository;

    @Mock
    private OutboxEventPort outboxEventPort;

    @Mock
    private IdempotencyStorePort idempotencyStore;

    private CreateTransactionService service;

    private static final String IDEMPOTENCY_KEY = UUID.randomUUID().toString();
    private static final String SOURCE = "CO001122334455667788";
    private static final String DESTINATION = "CO009988776655443322";
    private static final BigDecimal AMOUNT = new BigDecimal("1500.50");
    private static final String CURRENCY = "COP";
    private static final String CORRELATION_ID = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        service = new CreateTransactionService(transactionRepository, outboxEventPort, idempotencyStore);
    }

    private CreateTransactionCommand buildCommand() {
        return new CreateTransactionCommand(
            IDEMPOTENCY_KEY, SOURCE, DESTINATION, AMOUNT, CURRENCY, CORRELATION_ID
        );
    }

    @Test
    void shouldCreateTransactionSuccessfully() {
        when(idempotencyStore.find(IDEMPOTENCY_KEY)).thenReturn(Optional.empty());
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateResult result = service.execute(buildCommand());

        assertThat(result.isNew()).isTrue();
        assertThat(result.transaction()).isNotNull();
        assertThat(result.transaction().getStatus()).isEqualTo(TransactionStatus.CREATED);
        assertThat(result.transaction().getMoney().getCurrency()).isEqualTo(Currency.COP);
        assertThat(result.transaction().getMoney().getAmount()).isEqualByComparingTo(AMOUNT);

        verify(transactionRepository).save(any(Transaction.class));
        verify(outboxEventPort).save(any(), eq(CORRELATION_ID));
        verify(idempotencyStore).store(eq(IDEMPOTENCY_KEY), any(UUID.class), anyString());
    }

    @Test
    void shouldReturnExistingTransactionOnIdempotencyHit() {
        UUID existingId = UUID.randomUUID();
        Transaction existingTx = createSampleTransaction(existingId);

        // Compute the expected hash the same way the service does
        String bodyHash = computeExpectedHash(SOURCE, DESTINATION, AMOUNT, CURRENCY);

        when(idempotencyStore.find(IDEMPOTENCY_KEY))
            .thenReturn(Optional.of(new IdempotencyStorePort.IdempotencyRecord(existingId, bodyHash)));
        when(transactionRepository.findById(existingId)).thenReturn(Optional.of(existingTx));

        CreateResult result = service.execute(buildCommand());

        assertThat(result.isNew()).isFalse();
        assertThat(result.transaction().getId()).isEqualTo(existingId);

        verify(transactionRepository, never()).save(any());
        verify(outboxEventPort, never()).save(any(), any());
    }

    @Test
    void shouldThrowConflictOnIdempotencyKeyWithDifferentBody() {
        UUID existingId = UUID.randomUUID();
        String differentHash = "completely-different-hash-value";

        when(idempotencyStore.find(IDEMPOTENCY_KEY))
            .thenReturn(Optional.of(new IdempotencyStorePort.IdempotencyRecord(existingId, differentHash)));

        assertThatThrownBy(() -> service.execute(buildCommand()))
            .isInstanceOf(IdempotencyConflictException.class)
            .hasMessageContaining(IDEMPOTENCY_KEY);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidCurrency() {
        when(idempotencyStore.find(anyString())).thenReturn(Optional.empty());

        CreateTransactionCommand command = new CreateTransactionCommand(
            IDEMPOTENCY_KEY, SOURCE, DESTINATION, AMOUNT, "GBP", CORRELATION_ID
        );

        assertThatThrownBy(() -> service.execute(command))
            .isInstanceOf(InvalidCurrencyException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectSameSourceAndDestination() {
        when(idempotencyStore.find(anyString())).thenReturn(Optional.empty());

        CreateTransactionCommand command = new CreateTransactionCommand(
            IDEMPOTENCY_KEY, SOURCE, SOURCE, AMOUNT, CURRENCY, CORRELATION_ID
        );

        assertThatThrownBy(() -> service.execute(command))
            .isInstanceOf(SameAccountException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldSaveOutboxEventForNewTransaction() {
        when(idempotencyStore.find(IDEMPOTENCY_KEY)).thenReturn(Optional.empty());
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.execute(buildCommand());

        ArgumentCaptor<String> correlationCaptor = ArgumentCaptor.forClass(String.class);
        verify(outboxEventPort).save(any(), correlationCaptor.capture());
        assertThat(correlationCaptor.getValue()).isEqualTo(CORRELATION_ID);
    }

    private Transaction createSampleTransaction(UUID id) {
        return Transaction.reconstitute(
            id, IDEMPOTENCY_KEY,
            AccountId.of(SOURCE),
            AccountId.of(DESTINATION),
            Money.of(AMOUNT, Currency.COP),
            TransactionStatus.CREATED,
            Instant.now(), Instant.now(), 0L
        );
    }

    private String computeExpectedHash(String source, String destination, BigDecimal amount, String currency) {
        String normalized = "amount=" + amount +
            "&currency=" + currency +
            "&destination=" + destination +
            "&source=" + source;
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalized.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(hash);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
