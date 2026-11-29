package com.aio.plate.controller;

import com.aio.plate.model.TollStatus;
import com.aio.plate.model.TollTransaction;
import com.aio.plate.model.VehicleCategory;
import java.math.BigDecimal;
import java.time.Instant;

public record TollResponse(
        Long id,
        Instant time,
        String registrationNumber,
        VehicleCategory category,
        BigDecimal amount,
        TollStatus status) {

    static TollResponse from(TollTransaction toll) {
        return new TollResponse(
                toll.getId(),
                toll.getTime(),
                toll.getVehicle().getRegistrationNumber(),
                toll.getVehicle().getCategory(),
                toll.getAmount(),
                toll.getStatus());
    }
}
