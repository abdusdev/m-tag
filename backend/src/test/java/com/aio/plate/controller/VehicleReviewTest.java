package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import org.junit.jupiter.api.Test;

class VehicleReviewTest extends ApiTest {

    @Test
    void approvalGivesTheVehicleATag() throws Exception {
        long id = submitVehicle();
        String officer = tokenFor(OFFICER);

        assertThat(read(getAs(officer, "/vehicles/pending")).findValuesAsText("id"))
                .contains(String.valueOf(id));
        postAs(officer, "/vehicles/" + id + "/approve")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.tagId").isNotEmpty());
    }

    @Test
    void rejectionGivesNoTagAndIsFinal() throws Exception {
        long id = submitVehicle();
        String officer = tokenFor(OFFICER);

        postAs(officer, "/vehicles/" + id + "/reject")
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.tagId").doesNotExist());
        postAs(officer, "/vehicles/" + id + "/approve").andExpect(status().isConflict());
    }

    @Test
    void ownersCannotReview() throws Exception {
        long id = submitVehicle();
        String seller = tokenFor(SELLER);

        getAs(seller, "/vehicles/pending").andExpect(status().isForbidden());
        postAs(seller, "/vehicles/" + id + "/approve").andExpect(status().isForbidden());
    }

    @Test
    void unknownVehicleIsNotFound() throws Exception {
        postAs(tokenFor(OFFICER), "/vehicles/999999/approve").andExpect(status().isNotFound());
    }
}
