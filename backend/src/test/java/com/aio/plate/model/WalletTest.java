package com.aio.plate.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class WalletTest {

    private final Wallet wallet = new Wallet(new Owner("A", "1", "hash"));

    @Test
    void addsAndDeducts() {
        wallet.topUp(new BigDecimal("300"));
        wallet.deduct(new BigDecimal("100"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("200");
    }

    @Test
    void neverGoesBelowZero() {
        assertThatThrownBy(() -> wallet.deduct(BigDecimal.ONE))
                .isInstanceOf(IllegalStateException.class);
        assertThat(wallet.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void refusesNegativeAmounts() {
        assertThatThrownBy(() -> wallet.topUp(new BigDecimal("-5")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
