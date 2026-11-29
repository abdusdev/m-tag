package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import com.aio.plate.pattern.PaymentService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class WalletTopUpTest extends ApiTest {

    @MockitoBean private PaymentService payments;

    @Test
    void addsTheMoneyWhenTheGatewayAccepts() throws Exception {
        when(payments.charge(any(), any())).thenReturn(true);
        String token = tokenFor(BUYER);
        BigDecimal before = balanceOf(token);

        topUp(token, "250.50").andExpect(status().isOk());

        assertThat(balanceOf(token)).isEqualByComparingTo(before.add(new BigDecimal("250.50")));
    }

    @Test
    void keepsTheBalanceWhenThePaymentIsDeclined() throws Exception {
        when(payments.charge(any(), any())).thenReturn(false);
        String token = tokenFor(BUYER);
        BigDecimal before = balanceOf(token);

        topUp(token, "100").andExpect(status().isBadRequest());

        assertThat(balanceOf(token)).isEqualByComparingTo(before);
    }

    @Test
    void refusesZeroAndNegativeAmounts() throws Exception {
        String token = tokenFor(BUYER);

        topUp(token, "0").andExpect(status().isBadRequest());
        topUp(token, "-10").andExpect(status().isBadRequest());
    }

    private org.springframework.test.web.servlet.ResultActions topUp(String token, String amount)
            throws Exception {
        return postJson("/wallet/topup", token, Map.of("amount", new BigDecimal(amount)));
    }

    private BigDecimal balanceOf(String token) throws Exception {
        return read(getAs(token, "/wallet")).get("balance").decimalValue();
    }
}
