package com.aio.plate.controller;

import com.aio.plate.model.Plate;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.VehicleCategory;
import com.aio.plate.model.VehicleStatus;
import java.util.List;

public record VehicleResponse(
        Long id,
        String chassisNumber,
        String engineNumber,
        String registrationNumber,
        VehicleCategory category,
        VehicleStatus status,
        String ownerName,
        String tagId,
        String plateState) {

    static VehicleResponse from(Vehicle vehicle) {
        Plate plate = vehicle.getPlate();
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getChassisNumber(),
                vehicle.getEngineNumber(),
                vehicle.getRegistrationNumber(),
                vehicle.getCategory(),
                vehicle.getStatus(),
                vehicle.getOwner().getName(),
                plate == null ? null : plate.getTagId(),
                plate == null ? null : stateOf(plate));
    }

    private static String stateOf(Plate plate) {
        return plate.isTransferPending() ? plate.getActiveState().name() : plate.getStatus().name();
    }

    static List<VehicleResponse> from(List<Vehicle> vehicles) {
        return vehicles.stream().map(VehicleResponse::from).toList();
    }
}
