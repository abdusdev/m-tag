package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Vehicle;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.IdentityService;
import com.aio.plate.repository.VehicleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicles;

    private final WalletService wallets;

    private final IdentityService identity;

    public VehicleService(
            VehicleRepository vehicles, WalletService wallets, IdentityService identity) {
        this.vehicles = vehicles;
        this.wallets = wallets;
        this.identity = identity;
    }

    @Transactional
    public Vehicle register(Owner owner, VehicleDetails details) {
        if (!identity.verify(owner.getCnic())) {
            throw ApiException.forbidden("Your identity could not be verified with NADRA");
        }
        refuseDuplicates(details);
        Vehicle vehicle =
                vehicles.save(
                        new Vehicle(
                                details.chassisNumber(),
                                details.engineNumber(),
                                details.registrationNumber(),
                                details.category(),
                                wallets.walletOf(owner)));
        AuditLogger.getInstance()
                .record(owner.getCnic(), "submitted vehicle " + vehicle.getRegistrationNumber());
        return vehicle;
    }

    public List<Vehicle> ownedBy(Owner owner) {
        return vehicles.findByOwnerOrderByIdDesc(owner);
    }

    private void refuseDuplicates(VehicleDetails details) {
        if (vehicles.existsByChassisNumber(details.chassisNumber())) {
            throw ApiException.conflict("This chassis number is already registered");
        }
        if (vehicles.existsByEngineNumber(details.engineNumber())) {
            throw ApiException.conflict("This engine number is already registered");
        }
        if (vehicles.existsByRegistrationNumber(details.registrationNumber())) {
            throw ApiException.conflict("This registration number is already registered");
        }
    }
}
