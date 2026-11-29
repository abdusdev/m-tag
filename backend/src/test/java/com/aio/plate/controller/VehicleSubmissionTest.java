package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VehicleSubmissionTest extends ApiTest {

    @Test
    void savesASubmittedVehicleAsPending() throws Exception {
        String seller = tokenFor(SELLER);
        String number = unique();

        postJson("/vehicles", seller, vehicle(number))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.tagId").doesNotExist());

        assertThat(read(getAs(seller, "/vehicles/mine")).findValuesAsText("registrationNumber"))
                .contains("R-" + number);
    }

    @Test
    void refusesADuplicateEvenInAnotherCase() throws Exception {
        String seller = tokenFor(SELLER);
        String number = unique();
        postJson("/vehicles", seller, vehicle(number)).andExpect(status().isCreated());

        postJson("/vehicles", seller, vehicle(number.toLowerCase()))
                .andExpect(status().isConflict());
    }

    @Test
    void refusesMissingFields() throws Exception {
        postJson("/vehicles", tokenFor(SELLER), Map.of("category", "CAR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void refusesAnOwnerWhoFailsTheIdentityCheck() throws Exception {
        postJson("/vehicles", tokenFor(UNVERIFIED), vehicle(unique()))
                .andExpect(status().isForbidden())
                .andExpect(
                        jsonPath("$.message")
                                .value("Your identity could not be verified with NADRA"));
    }

    @Test
    void isForOwnersOnly() throws Exception {
        postJson("/vehicles", tokenFor(OFFICER), vehicle(unique()))
                .andExpect(status().isForbidden());
    }
}
