package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aio.plate.ApiTest;
import com.aio.plate.repository.TransferRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

class TransferReviewTest extends ApiTest {

    @MockitoSpyBean private TransferRequestRepository requests;

    @Test
    void approvalMovesTheVehicleToTheBuyer() throws Exception {
        long vehicle = approvedVehicleId();
        long transfer = acceptedTransfer(vehicle);

        decide(transfer, "approve")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approvedByName").value("Demo Officer"));

        assertThat(vehicleIdsOf(BUYER)).contains(String.valueOf(vehicle));
        assertThat(vehicleIdsOf(SELLER)).doesNotContain(String.valueOf(vehicle));
    }

    @Test
    void tollsAfterApprovalAreChargedToTheBuyersWallet() throws Exception {
        long vehicle = approvedVehicleId();
        decide(acceptedTransfer(vehicle), "approve").andExpect(status().isOk());
        String tag = read(getAs(tokenFor(BUYER), "/vehicles/mine")).get(0).get("tagId").asText();

        String toll = read(scanTag(tag)).get("id").asText();

        assertThat(read(getAs(tokenFor(BUYER), "/toll/history")).findValuesAsText("id"))
                .contains(toll);
        assertThat(read(getAs(tokenFor(SELLER), "/toll/history")).findValuesAsText("id"))
                .doesNotContain(toll);
    }

    @Test
    void thePlateIsPendingWhileATransferIsOpen() throws Exception {
        long vehicle = approvedVehicleId();
        long transfer = transferTo(vehicle, BUYER);
        assertThat(plateStateOf(vehicle)).isEqualTo("TRANSFER_PENDING");

        decide(transfer, "reject").andExpect(status().isOk());

        assertThat(plateStateOf(vehicle)).isEqualTo("ACTIVE");
    }

    @Test
    void cannotApproveBeforeTheBuyerAccepts() throws Exception {
        long transfer = transferTo(approvedVehicleId(), BUYER);

        decide(transfer, "approve").andExpect(status().isConflict());
    }

    @Test
    void rejectionKeepsTheOwnerAndIsFinal() throws Exception {
        long vehicle = approvedVehicleId();
        long transfer = acceptedTransfer(vehicle);

        decide(transfer, "reject").andExpect(jsonPath("$.status").value("REJECTED"));

        decide(transfer, "approve").andExpect(status().isConflict());
        assertThat(vehicleIdsOf(SELLER)).contains(String.valueOf(vehicle));
    }

    @Test
    void ownersCannotDecide() throws Exception {
        long transfer = acceptedTransfer(approvedVehicleId());

        postAs(tokenFor(SELLER), "/transfers/" + transfer + "/approve")
                .andExpect(status().isForbidden());
    }

    @Test
    void aFailureRollsBackTheWholeApproval() throws Exception {
        long vehicle = approvedVehicleId();
        long transfer = acceptedTransfer(vehicle);
        doThrow(new DataIntegrityViolationException("boom")).when(requests).save(any());

        decide(transfer, "approve").andExpect(status().isConflict());

        assertThat(vehicleIdsOf(SELLER)).contains(String.valueOf(vehicle));
        assertThat(vehicleIdsOf(BUYER)).doesNotContain(String.valueOf(vehicle));
    }

    private String plateStateOf(long vehicleId) throws Exception {
        for (var vehicle : read(getAs(tokenFor(SELLER), "/vehicles/mine"))) {
            if (vehicle.get("id").asLong() == vehicleId) {
                return vehicle.get("plateState").asText();
            }
        }
        return null;
    }

    private long acceptedTransfer(long vehicleId) throws Exception {
        long id = transferTo(vehicleId, BUYER);
        accept(id, BUYER).andExpect(status().isOk());
        return id;
    }

    private org.springframework.test.web.servlet.ResultActions decide(long id, String decision)
            throws Exception {
        return postAs(tokenFor(OFFICER), "/transfers/" + id + "/" + decision);
    }

    private java.util.List<String> vehicleIdsOf(String cnic) throws Exception {
        return read(getAs(tokenFor(cnic), "/vehicles/mine")).findValuesAsText("id");
    }
}
