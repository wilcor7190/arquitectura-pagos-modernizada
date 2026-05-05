package com.banca.payments.domain;

import com.banca.payments.domain.exception.InvalidAmountException;
import com.banca.payments.domain.model.Currency;
import com.banca.payments.domain.model.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldCreateValidMoney() {
        Money money = Money.of(new BigDecimal("1500.50"), Currency.COP);
        assertThat(money.getAmount()).isEqualByComparingTo("1500.50");
        assertThat(money.getCurrency()).isEqualTo(Currency.COP);
    }

    @Test
    void shouldScaleToTwoDecimalPlaces() {
        Money money = Money.of(new BigDecimal("100"), Currency.USD);
        assertThat(money.getAmount()).isEqualByComparingTo("100.00");
        assertThat(money.getAmount().scale()).isEqualTo(2);
    }

    @Test
    void shouldCreateFromString() {
        Money money = Money.of("250.75", Currency.EUR);
        assertThat(money.getAmount()).isEqualByComparingTo("250.75");
        assertThat(money.getCurrency()).isEqualTo(Currency.EUR);
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThatThrownBy(() -> Money.of(BigDecimal.ZERO, Currency.USD))
            .isInstanceOf(InvalidAmountException.class)
            .hasMessageContaining("greater than 0");
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("-1.00"), Currency.USD))
            .isInstanceOf(InvalidAmountException.class)
            .hasMessageContaining("greater than 0");
    }

    @Test
    void shouldRejectAmountExceedingMaximum() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("1000000000.00"), Currency.USD))
            .isInstanceOf(InvalidAmountException.class)
            .hasMessageContaining("maximum");
    }

    @Test
    void shouldAcceptMaximumAllowedAmount() {
        Money money = Money.of(new BigDecimal("999999999.99"), Currency.USD);
        assertThat(money.getAmount()).isEqualByComparingTo("999999999.99");
    }

    @Test
    void shouldAcceptMinimumAllowedAmount() {
        Money money = Money.of(new BigDecimal("0.01"), Currency.USD);
        assertThat(money.getAmount()).isEqualByComparingTo("0.01");
    }

    @Test
    void shouldImplementEquality() {
        Money m1 = Money.of(new BigDecimal("100.00"), Currency.COP);
        Money m2 = Money.of(new BigDecimal("100.00"), Currency.COP);
        assertThat(m1).isEqualTo(m2);
        assertThat(m1.hashCode()).isEqualTo(m2.hashCode());
    }

    @Test
    void shouldNotBeEqualWithDifferentCurrency() {
        Money m1 = Money.of(new BigDecimal("100.00"), Currency.COP);
        Money m2 = Money.of(new BigDecimal("100.00"), Currency.USD);
        assertThat(m1).isNotEqualTo(m2);
    }

    @Test
    void shouldNotBeEqualWithDifferentAmount() {
        Money m1 = Money.of(new BigDecimal("100.00"), Currency.USD);
        Money m2 = Money.of(new BigDecimal("200.00"), Currency.USD);
        assertThat(m1).isNotEqualTo(m2);
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> Money.of((BigDecimal) null, Currency.USD))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() -> Money.of(BigDecimal.ONE, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectInvalidStringAmount() {
        assertThatThrownBy(() -> Money.of("not-a-number", Currency.USD))
            .isInstanceOf(InvalidAmountException.class)
            .hasMessageContaining("Invalid amount format");
    }

    @Test
    void toStringShouldIncludeAmountAndCurrency() {
        Money money = Money.of(new BigDecimal("1500.50"), Currency.COP);
        assertThat(money.toString()).contains("1500.50").contains("COP");
    }
}
