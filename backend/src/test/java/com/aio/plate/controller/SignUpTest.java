package com.aio.plate.controller;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class SignUpTest extends ApiTest {

    private static final String NEW_CNIC = "55555-5555555-5";

    @Test
    void createsAnOwnerWhoCanUseTheSystem() throws Exception {
        String token =
                read(signUp(NEW_CNIC, "long-enough").andExpect(status().isCreated()))
                        .get("token")
                        .asText();

        getAs(token, "/wallet").andExpect(jsonPath("$.balance").value(0));
        postJson("/vehicles", token, vehicle(unique())).andExpect(status().isCreated());
        postJson("/auth/login", null, Map.of("cnic", NEW_CNIC, "password", "long-enough"))
                .andExpect(status().isOk());
    }

    @Test
    void neverCreatesAnOfficer() throws Exception {
        Map<String, String> body =
                Map.of(
                        "name", "New Person",
                        "cnic", NEW_CNIC,
                        "password", "long-enough",
                        "role", "OFFICER");

        postJson("/auth/signup", null, body).andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    void refusesACnicThatAlreadyHasAnAccount() throws Exception {
        signUp(SELLER, "long-enough")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An account with this CNIC already exists"));
    }

    @Test
    void refusesAShortPasswordAndABadCnic() throws Exception {
        signUp(NEW_CNIC, "short").andExpect(status().isBadRequest());
        signUp("12345", "long-enough").andExpect(status().isBadRequest());
        signUp(NEW_CNIC, "é".repeat(40)).andExpect(status().isBadRequest());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        String token = tokenFor(SELLER);

        postAs(token, "/auth/logout").andExpect(status().isNoContent());

        getAs(token, "/wallet").andExpect(status().isUnauthorized());
    }

    private ResultActions signUp(String cnic, String password) throws Exception {
        Map<String, String> body = Map.of("name", "New Person", "cnic", cnic, "password", password);
        return postJson("/auth/signup", null, body);
    }
}
