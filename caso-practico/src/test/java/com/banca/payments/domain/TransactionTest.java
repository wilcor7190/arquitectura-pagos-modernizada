package com.banca.payments.domain;

import com.banca.payments.domain.event.TransactionCreatedEvent;
import com.banca.payments.domain.exception.DomainException;
import com.banca.payments.domain.exception.SameAccountException;
import com.banca.payments.domain.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class TransactionTest {

    private static final AccountId SOURCE = AccountId.of("CO001122334455667788");
    private static final AccountId DESTINATION = AccountId.of("CO009988776655443322");
    private static final Money MONEY = Money.of(new BigDecimal("1500.50"), Currency.COP);
    private static final String IDEMPOTENCY_KEY = UUID.randomUUID().toString();

    @Test
    void shouldCreateTransactionWithStatusCreated() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);

        assertThat(tx.getId()).isNotNull();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.CREATED);
        assertThat(tx.getSourceAccountId()).isEqualTo(SOURCE);
        assertThat(tx.getDestinationAccountId()).isEqualTo(DESTINATION);
        assertThat(tx.getMoney()).isEqualTo(MONEY);
        assertThat(tx.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(tx.getCreatedAt()).isNotNull();
        assertThat(tx.getUpdatedAt()).isNotNull();
        assertThat(tx.getVersion()).isEqualTo(0L);
    }

    @Test
    void shouldRaiseDomainEventOnCreation() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);

        assertThat(tx.getDomainEvents()).hasSize(1);
        assertThat(tx.getDomainEvents().get(0)).isInstanceOf(TransactionCreatedEvent.class);

        TransactionCreatedEvent event = (TransactionCreatedEvent) tx.getDomainEvents().get(0);
        assertThat(event.getAggregateId()).isEqualTo(tx.getId());
        assertThat(event.getEventType()).isEqualTo(TransactionCreatedEvent.EVENT_TYPE);
        assertThat(event.getSourceAccountId()).isEqualTo(SOURCE.getValue());
    }

    @Test
    void shouldClearDomainEventsAfterClear() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.clearDomainEvents();
        assertThat(tx.getDomainEvents()).isEmpty();
    }

    @Test
    void shouldRejectSameSourceAndDestinationAccount() {
        assertThatThrownBy(() ->
            Transaction.create(IDEMPOTENCY_KEY, SOURCE, SOURCE, MONEY)
        ).isInstanceOf(SameAccountException.class)
         .hasMessageContaining("must be different");
    }

    @Test
    void shouldRejectBlankIdempotencyKey() {
        assertThatThrownBy(() ->
            Transaction.create("  ", SOURCE, DESTINATION, MONEY)
        ).isInstanceOf(DomainException.class)
         .hasMessageContaining("blank");
    }

    @Test
    void shouldTransitionFromCreatedToValidated() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.validate();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.VALIDATED);
    }

    @Test
    void shouldTransitionFromValidatedToAuthorized() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.validate();
        tx.authorize();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.AUTHORIZED);
    }

    @Test
    void shouldTransitionFromAuthorizedToSettled() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.validate();
        tx.authorize();
        tx.settle();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.SETTLED);
    }

    @Test
    void shouldRejectAuthorizeWithoutValidate() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        assertThatThrownBy(tx::authorize)
            .isInstanceOf(DomainException.class)
            .hasMessageContaining("VALIDATED");
    }

    @Test
    void shouldRejectSettleWithoutAuthorize() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.validate();
        assertThatThrownBy(tx::settle)
            .isInstanceOf(DomainException.class)
            .hasMessageContaining("AUTHORIZED");
    }

    @Test
    void shouldRejectReverseBeforeSettle() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        assertThatThrownBy(tx::reverse)
            .isInstanceOf(DomainException.class)
            .hasMessageContaining("SETTLED");
    }

    @Test
    void shouldAllowReverseAfterSettle() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        tx.validate();
        tx.authorize();
        tx.settle();
        tx.reverse();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.REVERSED);
    }

    @Test
    void shouldUpdateUpdatedAtOnTransition() throws InterruptedException {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        Instant before = tx.getUpdatedAt();
        Thread.sleep(10); // ensure time difference
        tx.validate();
        assertThat(tx.getUpdatedAt()).isAfterOrEqualTo(before);
    }

    @Test
    void shouldImplementEquality() {
        Transaction tx = Transaction.create(IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY);
        Transaction reconstituted = Transaction.reconstitute(
            tx.getId(), IDEMPOTENCY_KEY, SOURCE, DESTINATION, MONEY,
            TransactionStatus.CREATED, tx.getCreatedAt(), tx.getUpdatedAt(), 0L
        );
        assertThat(tx).isEqualTo(reconstituted);
    }

    @Test
    void shouldRejectNullIdempotencyKey() {
        assertThatThrownBy(() ->
            Transaction.create(null, SOURCE, DESTINATION, MONEY)
        ).isInstanceOf(NullPointerException.class);
    }
}
