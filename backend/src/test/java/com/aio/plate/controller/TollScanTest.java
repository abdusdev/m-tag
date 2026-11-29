package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/** Rolled back after each test, so this owner's wallet always starts empty. */
@Transactional
class TollScanTest extends ApiTest {

    @Test
    void recordsAnUnpaidTollAndLetsTheCarPass() throws Exception {
        String tag = approvedTagFor(UNVERIFIED);

        scanTag(tag)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plazaName").isNotEmpty())
                .andExpect(jsonPath("$.status").value("UNPAID"))
                .andExpect(jsonPath("$.amount").value(100));
    }

    @Test
    void deductsTheTollWhenTheBalanceIsEnough() throws Exception {
        String tag = approvedTagFor(UNVERIFIED);
        String owner = tokenFor(UNVERIFIED);
        postJson("/wallet/topup", owner, Map.of("amount", 150)).andExpect(status().isOk());

        scanTag(tag.toLowerCase()).andExpect(jsonPath("$.status").value("PAID"));

        assertThat(read(getAs(owner, "/wallet")).get("balance").decimalValue())
                .isEqualByComparingTo("50");
    }

    @Test
    void reportsAnUnknownTag() throws Exception {
        scanTag("TAG-NOPE")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Unknown tag ID"));
    }

    @Test
    void needsAKnownPlaza() throws Exception {
        postJson("/toll/scan", null, Map.of("tagId", "TAG-NOPE"))
                .andExpect(status().isBadRequest());
        postJson("/toll/scan", null, Map.of("tagId", "TAG-NOPE", "plazaId", 999999))
                .andExpect(jsonPath("$.message").value("Unknown toll plaza"));
    }
}
