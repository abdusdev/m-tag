package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import com.aio.plate.pattern.IdentityService;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class TollHistoryTest extends ApiTest {

    @MockitoBean private IdentityService identity;

    /** Lets the owner with the empty wallet register a car. */
    @BeforeEach
    void everyoneIsVerified() {
        when(identity.verify(any())).thenReturn(true);
    }

    @Test
    void listsOwnTollsNewestFirst() throws Exception {
        String tag = approvedTagFor(UNVERIFIED);
        String owner = tokenFor(UNVERIFIED);
        long first = scan(tag);
        long second = scan(tag);

        JsonNode history = read(getAs(owner, "/toll/history"));

        assertThat(history.get(0).get("id").asLong()).isEqualTo(second);
        assertThat(history.get(1).get("id").asLong()).isEqualTo(first);
    }

    @Test
    void doesNotShowAnotherOwnersTolls() throws Exception {
        long id = scan(approvedTagFor(UNVERIFIED));

        assertThat(read(getAs(tokenFor(BUYER), "/toll/history")).findValuesAsText("id"))
                .doesNotContain(String.valueOf(id));
    }

    @Test
    void needsALogin() throws Exception {
        getAs(null, "/toll/history").andExpect(status().isUnauthorized());
    }

    private long scan(String tag) throws Exception {
        return read(scanTag(tag)).get("id").asLong();
    }
}
