package com.banca.payments.domain;

import com.banca.payments.domain.exception.InvalidCurrencyException;
import com.banca.payments.domain.model.Currency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class CurrencyTest {

    @ParameterizedTest
    @ValueSource(strings = {"USD", "EUR", "COP", "MXN", "ARS", "PEN", "BRL", "CLP"})
    void shouldParseAllSupportedCurrencies(String code) {
        Currency currency = Currency.fromCode(code);
        assertThat(currency).isNotNull();
        assertThat(currency.name()).isEqualTo(code);
    }

    @Test
    void shouldBeCaseInsensitive() {
        assertThat(Currency.fromCode("usd")).isEqualTo(Currency.USD);
        assertThat(Currency.fromCode("Cop")).isEqualTo(Currency.COP);
        assertThat(Currency.fromCode("eur")).isEqualTo(Currency.EUR);
    }

    @ParameterizedTest
    @ValueSource(strings = {"GBP", "JPY", "CHF", "CAD", "CNY"})
    void shouldRejectUnsupportedCurrencies(String code) {
        assertThatThrownBy(() -> Currency.fromCode(code))
            .isInstanceOf(InvalidCurrencyException.class)
            .hasMessageContaining(code);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() -> Currency.fromCode(null))
            .isInstanceOf(InvalidCurrencyException.class);
    }

    @Test
    void shouldRejectBlankCurrency() {
        assertThatThrownBy(() -> Currency.fromCode("  "))
            .isInstanceOf(InvalidCurrencyException.class);
    }

    @Test
    void shouldHaveExactlyEightSupportedCurrencies() {
        assertThat(Currency.values()).hasSize(8);
    }

    @Test
    void shouldContainExpectedCurrencies() {
        assertThat(Currency.values()).containsExactlyInAnyOrder(
            Currency.USD, Currency.EUR, Currency.COP, Currency.MXN,
            Currency.ARS, Currency.PEN, Currency.BRL, Currency.CLP
        );
    }
}
