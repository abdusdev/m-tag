package com.aio.plate.repository;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.VehicleStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByOwnerOrderByIdDesc(Owner owner);

    List<Vehicle> findByStatusOrderById(VehicleStatus status);

    Optional<Vehicle> findByPlateTagId(String tagId);

    boolean existsByChassisNumber(String chassisNumber);

    boolean existsByEngineNumber(String engineNumber);

    boolean existsByRegistrationNumber(String registrationNumber);
}
