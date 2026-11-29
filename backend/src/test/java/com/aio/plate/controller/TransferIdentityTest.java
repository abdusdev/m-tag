package com.aio.plate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.aio.plate.ApiTest;
import com.aio.plate.pattern.IdentityService;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class TransferIdentityTest extends ApiTest {

    @MockitoBean private IdentityService identity;

    @Test
    void aSellerWhoFailsTheCheckEndsTheRequest() throws Exception {
        when(identity.verify(any())).thenReturn(true);
        long id = transferTo(approvedVehicleId(), BUYER);
        when(identity.verify(SELLER)).thenReturn(false);

        accept(id, BUYER).andExpect(jsonPath("$.status").value("REJECTED"));
    }
}
