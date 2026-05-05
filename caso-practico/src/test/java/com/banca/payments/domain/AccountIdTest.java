package com.banca.payments.domain;

import com.banca.payments.domain.exception.DomainException;
import com.banca.payments.domain.model.AccountId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class AccountIdTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "CO001122334455667788",
        "US123456789012345678",
        "AR000000000000000001",
        "MX999999999999999999"
    })
    void shouldAcceptValidAccountIds(String id) {
        AccountId accountId = AccountId.of(id);
        assertThat(accountId.getValue()).isEqualTo(id);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "co001122334455667788",  // lowercase prefix
        "C0001122334455667788",   // digit in prefix
        "CO00112233445566778",    // 17 digits (too short)
        "CO0011223344556677889",  // 19 digits (too long)
        "CO",                     // no digits
        "",                       // empty
        "1234567890123456789A",   // digits then letters
        "CO-123456789012345678"   // hyphen
    })
    void shouldRejectInvalidAccountIds(String id) {
        assertThatThrownBy(() -> AccountId.of(id))
            .isInstanceOf(DomainException.class)
            .hasMessageContaining("Invalid account ID format");
    }

    @Test
    void shouldRejectNullAccountId() {
        assertThatThrownBy(() -> AccountId.of(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldImplementEquality() {
        AccountId a1 = AccountId.of("CO001122334455667788");
        AccountId a2 = AccountId.of("CO001122334455667788");
        assertThat(a1).isEqualTo(a2);
        assertThat(a1.hashCode()).isEqualTo(a2.hashCode());
    }

    @Test
    void shouldNotBeEqualWithDifferentValues() {
        AccountId a1 = AccountId.of("CO001122334455667788");
        AccountId a2 = AccountId.of("CO009988776655443322");
        assertThat(a1).isNotEqualTo(a2);
    }

    @Test
    void isSameAsShouldDetectIdenticalAccounts() {
        AccountId a = AccountId.of("CO001122334455667788");
        assertThat(a.isSameAs(AccountId.of("CO001122334455667788"))).isTrue();
        assertThat(a.isSameAs(AccountId.of("CO009988776655443322"))).isFalse();
    }

    @Test
    void toStringShouldReturnRawValue() {
        String value = "CO001122334455667788";
        assertThat(AccountId.of(value).toString()).isEqualTo(value);
    }
}
