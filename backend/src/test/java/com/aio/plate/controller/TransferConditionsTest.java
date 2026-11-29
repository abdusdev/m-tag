package com.aio.plate.controller;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.aio.plate.ApiTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TransferConditionsTest extends ApiTest {

    @ParameterizedTest
    @ValueSource(strings = {"-TAX", "-CHL", "-NOC"})
    void outstandingDuesRejectTheTransfer(String suffix) throws Exception {
        long id = transferTo(approvedVehicleEndingWith(suffix), BUYER);

        accept(id, BUYER).andExpect(jsonPath("$.status").value("REJECTED"));
    }

    private long approvedVehicleEndingWith(String suffix) throws Exception {
        long id =
                read(postJson("/vehicles", tokenFor(SELLER), vehicle(unique() + suffix)))
                        .get("id")
                        .asLong();
        postAs(tokenFor(OFFICER), "/vehicles/" + id + "/approve");
        return id;
    }
}
