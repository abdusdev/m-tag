package com.aio.plate.controller;

import com.aio.plate.model.ExciseOfficer;
import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.TransferStatus;

public record TransferResponse(
        Long id,
        TransferStatus status,
        String registrationNumber,
        String sellerName,
        String sellerCnic,
        String buyerName,
        String buyerCnic,
        String approvedByName) {

    static TransferResponse from(TransferRequest request) {
        ExciseOfficer officer = request.getApprovedBy();
        return new TransferResponse(
                request.getId(),
                request.getStatus(),
                request.getVehicle().getRegistrationNumber(),
                request.getSeller().getName(),
                request.getSeller().getCnic(),
                request.getBuyer().getName(),
                request.getBuyer().getCnic(),
                officer == null ? null : officer.getName());
    }
}
