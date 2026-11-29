package com.aio.plate.controller;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import com.aio.plate.model.Owner;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Import(AuthControllerTest.OwnerOnlyEndpoint.class)
class AuthControllerTest extends ApiTest {

    @Test
    void logsInWithTheRightPassword() throws Exception {
        postJson("/auth/login", null, Map.of("cnic", OFFICER, "password", "demo123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OFFICER"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void refusesAWrongPassword() throws Exception {
        postJson("/auth/login", null, Map.of("cnic", SELLER, "password", "nope"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Wrong CNIC or password"));
    }

    @Test
    void refusesARequestWithoutAToken() throws Exception {
        getAs(null, "/test/owner-only").andExpect(status().isUnauthorized());
    }

    @Test
    void blocksTheWrongRole() throws Exception {
        getAs(tokenFor(OFFICER), "/test/owner-only").andExpect(status().isForbidden());
        getAs(tokenFor(SELLER), "/test/owner-only").andExpect(status().isOk());
    }

    @TestConfiguration
    static class OwnerOnlyEndpoint {

        @RestController
        static class Probe {

            @GetMapping("/test/owner-only")
            String ownerOnly(Owner owner) {
                return owner.getName();
            }
        }
    }
}
