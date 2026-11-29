package com.aio.plate.repository;

import com.aio.plate.model.Owner;
import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.TransferStatus;
import com.aio.plate.model.Vehicle;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRequestRepository extends JpaRepository<TransferRequest, Long> {

    List<TransferRequest> findAllByOrderByIdDesc();

    List<TransferRequest> findBySellerOrBuyerOrderByIdDesc(Owner seller, Owner buyer);

    boolean existsByVehicleAndStatusIn(Vehicle vehicle, Collection<TransferStatus> statuses);
}
