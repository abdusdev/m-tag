package com.aio.plate.controller;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import org.junit.jupiter.api.Test;

class WalletViewTest extends ApiTest {

    @Test
    void showsTheOwnersWallet() throws Exception {
        getAs(tokenFor(BUYER), "/wallet")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").isNumber());
    }

    @Test
    void officersHaveNoWallet() throws Exception {
        getAs(tokenFor(OFFICER), "/wallet").andExpect(status().isForbidden());
    }
}
