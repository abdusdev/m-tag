package com.aio.plate.service;

import com.aio.plate.model.Plate;
import com.aio.plate.model.User;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.VehicleStatus;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.repository.VehicleRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The business rules of a review. Role checks are done by the proxy in front of it. */
@Service
public class VehicleReviewService implements VehicleReview {

    private final VehicleRepository vehicles;

    public VehicleReviewService(VehicleRepository vehicles) {
        this.vehicles = vehicles;
    }

    @Override
    public List<Vehicle> pending(User actor) {
        return vehicles.findByStatusOrderById(VehicleStatus.PENDING);
    }

    @Override
    @Transactional
    public Vehicle approve(Long vehicleId, User actor) {
        Vehicle vehicle = find(vehicleId);
        vehicle.approve(new Plate(newTagId()));
        AuditLogger.getInstance()
                .record(actor.getCnic(), "approved vehicle " + vehicle.getRegistrationNumber());
        return vehicle;
    }

    @Override
    @Transactional
    public Vehicle reject(Long vehicleId, User actor) {
        Vehicle vehicle = find(vehicleId);
        vehicle.reject();
        AuditLogger.getInstance()
                .record(actor.getCnic(), "rejected vehicle " + vehicle.getRegistrationNumber());
        return vehicle;
    }

    private Vehicle find(Long vehicleId) {
        return vehicles.findById(vehicleId)
                .orElseThrow(() -> ApiException.notFound("Vehicle not found"));
    }

    private String newTagId() {
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        return "TAG-" + random.toUpperCase(Locale.ROOT);
    }
}
