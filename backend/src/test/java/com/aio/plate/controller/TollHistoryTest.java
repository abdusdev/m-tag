package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class TollHistoryTest extends ApiTest {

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
        return read(postJson("/toll/scan", null, Map.of("tagId", tag))).get("id").asLong();
    }
}
