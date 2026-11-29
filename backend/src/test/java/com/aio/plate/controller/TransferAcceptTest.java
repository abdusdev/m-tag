package com.aio.plate.controller;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import org.junit.jupiter.api.Test;

class TransferAcceptTest extends ApiTest {

    @Test
    void aVerifiedBuyerAccepts() throws Exception {
        long id = transferTo(approvedVehicleId(), BUYER);

        accept(id, BUYER)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
        accept(id, BUYER).andExpect(status().isConflict());
    }

    @Test
    void anUnverifiedBuyerEndsTheRequest() throws Exception {
        long id = transferTo(approvedVehicleId(), UNVERIFIED);

        accept(id, UNVERIFIED).andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void onlyTheBuyerCanAccept() throws Exception {
        long id = transferTo(approvedVehicleId(), BUYER);

        accept(id, SELLER).andExpect(status().isForbidden());
        accept(id, OFFICER).andExpect(status().isForbidden());
    }
}
