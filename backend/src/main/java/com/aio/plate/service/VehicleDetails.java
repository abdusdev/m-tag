package com.aio.plate.service;

import com.aio.plate.model.VehicleCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Locale;

/** What an owner submits. Numbers are trimmed and upper-cased so duplicates cannot hide. */
public record VehicleDetails(
        @NotBlank(message = "Chassis number is required") String chassisNumber,
        @NotBlank(message = "Engine number is required") String engineNumber,
        @NotBlank(message = "Registration number is required") String registrationNumber,
        @NotNull(message = "Category is required") VehicleCategory category) {

    public VehicleDetails {
        chassisNumber = normalize(chassisNumber);
        engineNumber = normalize(engineNumber);
        registrationNumber = normalize(registrationNumber);
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
