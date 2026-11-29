package com.aio.plate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Shared helpers for tests that call the API with the seeded demo accounts. */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiTest {

    protected static final String SELLER = "11111-1111111-1";
    protected static final String BUYER = "22222-2222222-2";
    protected static final String OFFICER = "33333-3333333-3";
    protected static final String UNVERIFIED = "44444-4444444-4";

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;

    protected String tokenFor(String cnic) throws Exception {
        Map<String, String> body = Map.of("cnic", cnic, "password", "demo123");
        return read(postJson("/auth/login", null, body).andExpect(status().isOk()))
                .get("token")
                .asText();
    }

    protected static String unique() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    protected static Map<String, String> vehicle(String number) {
        return Map.of(
                "chassisNumber", "CH-" + number,
                "engineNumber", "EN-" + number,
                "registrationNumber", "R-" + number,
                "category", "CAR");
    }

    /** Submits a new vehicle for the demo seller and returns its id. */
    protected long submitVehicle() throws Exception {
        return read(postJson("/vehicles", tokenFor(SELLER), vehicle(unique()))).get("id").asLong();
    }

    /** Registers and approves a car for the given owner and returns its tag ID. */
    protected String approvedTagFor(String cnic) throws Exception {
        long id = read(postJson("/vehicles", tokenFor(cnic), vehicle(unique()))).get("id").asLong();
        return read(postAs(tokenFor(OFFICER), "/vehicles/" + id + "/approve"))
                .get("tagId")
                .asText();
    }

    /** Returns the id of a new approved car owned by the demo seller. */
    protected long approvedVehicleId() throws Exception {
        long id = submitVehicle();
        postAs(tokenFor(OFFICER), "/vehicles/" + id + "/approve");
        return id;
    }

    protected ResultActions requestTransfer(long vehicleId, String buyerCnic) throws Exception {
        Map<String, Object> body = Map.of("vehicleId", vehicleId, "buyerCnic", buyerCnic);
        return postJson("/transfers", tokenFor(SELLER), body);
    }

    /** Creates a request from the demo seller to the given buyer and returns its id. */
    protected long transferTo(long vehicleId, String buyerCnic) throws Exception {
        return read(requestTransfer(vehicleId, buyerCnic)).get("id").asLong();
    }

    protected ResultActions accept(long transferId, String buyerCnic) throws Exception {
        return postAs(tokenFor(buyerCnic), "/transfers/" + transferId + "/accept");
    }

    protected ResultActions scanTag(String tagId) throws Exception {
        long plazaId = read(getAs(null, "/toll/plazas")).get(0).get("id").asLong();
        return postJson("/toll/scan", null, Map.of("tagId", tagId, "plazaId", plazaId));
    }

    protected ResultActions getAs(String token, String path) throws Exception {
        return mvc.perform(signedIn(get(path), token));
    }

    protected ResultActions postAs(String token, String path) throws Exception {
        return mvc.perform(signedIn(post(path), token));
    }

    protected ResultActions postJson(String path, String token, Object body) throws Exception {
        return mvc.perform(
                signedIn(post(path), token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)));
    }

    protected JsonNode read(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private MockHttpServletRequestBuilder signedIn(
            MockHttpServletRequestBuilder request, String token) {
        return token == null
                ? request
                : request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
