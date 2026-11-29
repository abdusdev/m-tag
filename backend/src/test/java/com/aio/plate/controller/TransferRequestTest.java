package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import org.junit.jupiter.api.Test;

class TransferRequestTest extends ApiTest {

    @Test
    void createsARequestThatBothSidesAndOfficersSee() throws Exception {
        String id =
                read(requestTransfer(approvedVehicleId(), BUYER).andExpect(status().isCreated()))
                        .get("id")
                        .asText();

        for (String viewer : new String[] {SELLER, BUYER, OFFICER}) {
            assertThat(read(getAs(tokenFor(viewer), "/transfers")).findValuesAsText("id"))
                    .contains(id);
        }
        assertThat(read(getAs(tokenFor(UNVERIFIED), "/transfers")).findValuesAsText("id"))
                .doesNotContain(id);
    }

    @Test
    void refusesAVehicleThatIsNotApproved() throws Exception {
        requestTransfer(submitVehicle(), BUYER).andExpect(status().isConflict());
    }

    @Test
    void allowsOnlyOneOpenRequestPerVehicle() throws Exception {
        long vehicle = approvedVehicleId();
        requestTransfer(vehicle, BUYER).andExpect(status().isCreated());

        requestTransfer(vehicle, UNVERIFIED).andExpect(status().isConflict());
    }

    @Test
    void needsADifferentRegisteredOwnerAsBuyer() throws Exception {
        long vehicle = approvedVehicleId();

        requestTransfer(vehicle, SELLER).andExpect(status().isBadRequest());
        requestTransfer(vehicle, OFFICER).andExpect(status().isNotFound());
        requestTransfer(vehicle, "00000-0000000-0")
                .andExpect(jsonPath("$.message").value("No owner is registered with this CNIC"));
    }
}
