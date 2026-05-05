package com.banca.payments.domain.event;

import com.banca.payments.domain.model.AccountId;
import com.banca.payments.domain.model.Currency;
import com.banca.payments.domain.model.Money;
import com.banca.payments.domain.model.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionCreatedEventTest {

    private Transaction sampleTransaction() {
        return Transaction.create(
            UUID.randomUUID().toString(),
            AccountId.of("CO001122334455667788"),
            AccountId.of("CO009988776655443322"),
            Money.of(new BigDecimal("1500.50"), Currency.COP)
        );
    }

    @Test
    void from_buildsEventWithAllFieldsPopulated() {
        Transaction tx = sampleTransaction();

        TransactionCreatedEvent event = TransactionCreatedEvent.from(tx);

        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getOccurredAt()).isNotNull().isBeforeOrEqualTo(Instant.now());
        assertThat(event.getAggregateId()).isEqualTo(tx.getId());
        assertThat(event.getTransactionId()).isEqualTo(tx.getId());
        assertThat(event.getSourceAccountId()).isEqualTo("CO001122334455667788");
        assertThat(event.getDestinationAccountId()).isEqualTo("CO009988776655443322");
        assertThat(event.getAmount()).isEqualByComparingTo(new BigDecimal("1500.50"));
        assertThat(event.getCurrency()).isEqualTo("COP");
        assertThat(event.getStatus()).isEqualTo("CREATED");
        assertThat(event.getCreatedAt()).isEqualTo(tx.getCreatedAt());
    }

    @Test
    void from_implementsDomainEventContract() {
        TransactionCreatedEvent event = TransactionCreatedEvent.from(sampleTransaction());

        DomainEvent asContract = event;
        assertThat(asContract.getEventType()).isEqualTo("payments.transaction.created");
        assertThat(asContract.getEventVersion()).isEqualTo("1.0");
        assertThat(asContract.getEventId()).isNotNull();
        assertThat(asContract.getOccurredAt()).isNotNull();
        assertThat(asContract.getAggregateId()).isNotNull();
    }

    @Test
    void eventTypeAndVersion_areStableConstants() {
        assertThat(TransactionCreatedEvent.EVENT_TYPE).isEqualTo("payments.transaction.created");
        assertThat(TransactionCreatedEvent.EVENT_VERSION).isEqualTo("1.0");
    }

    @Test
    void eventIds_areUniquePerInvocation() {
        Transaction tx = sampleTransaction();
        TransactionCreatedEvent first = TransactionCreatedEvent.from(tx);
        TransactionCreatedEvent second = TransactionCreatedEvent.from(tx);

        assertThat(first.getEventId()).isNotEqualTo(second.getEventId());
        assertThat(first.getAggregateId()).isEqualTo(second.getAggregateId());
    }
}
