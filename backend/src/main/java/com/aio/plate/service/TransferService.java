package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.TransferStatus;
import com.aio.plate.model.User;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.VehicleStatus;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.ClearanceService;
import com.aio.plate.pattern.IdentityService;
import com.aio.plate.pattern.TransferPublisher;
import com.aio.plate.repository.TransferRequestRepository;
import com.aio.plate.repository.UserRepository;
import com.aio.plate.repository.VehicleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** What owners can do with transfers. Officer actions live in {@link TransferReview}. */
@Service
public class TransferService {

    private final TransferRequestRepository requests;
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final IdentityService identity;
    private final TransferPublisher publisher;
    private final ClearanceService clearance;

    public TransferService(
            TransferRequestRepository requests,
            VehicleRepository vehicles,
            UserRepository users,
            IdentityService identity,
            TransferPublisher publisher,
            ClearanceService clearance) {
        this.requests = requests;
        this.vehicles = vehicles;
        this.users = users;
        this.identity = identity;
        this.publisher = publisher;
        this.clearance = clearance;
    }

    @Transactional
    public TransferRequest request(Owner seller, Long vehicleId, String buyerCnic) {
        Vehicle vehicle = transferableVehicle(seller, vehicleId);
        Owner buyer = buyerFor(seller, buyerCnic);
        TransferRequest request = requests.save(new TransferRequest(vehicle, buyer));
        AuditLogger.getInstance().record(seller.getCnic(), "requested transfer " + request.getId());
        publisher.publish(request);
        return request;
    }

    /** The buyer agrees. A failed identity or clearance check ends the request. */
    @Transactional
    public TransferRequest accept(Owner buyer, Long requestId) {
        TransferRequest request = requestForBuyer(buyer, requestId);
        if (request.getStatus() != TransferStatus.PENDING) {
            throw ApiException.conflict("This transfer is no longer waiting for the buyer");
        }
        runChecks(request);
        publisher.publish(request);
        AuditLogger.getInstance()
                .record(buyer.getCnic(), "transfer " + requestId + " " + request.getStatus());
        return request;
    }

    /** Officers see every request, owners only those they are part of. */
    public List<TransferRequest> visibleTo(User user) {
        if (user instanceof Owner owner) {
            return requests.findBySellerOrBuyerOrderByIdDesc(owner, owner);
        }
        return requests.findAllByOrderByIdDesc();
    }

    /** Identity first, then tax, challans and bank NOC, in the order of the swimlane diagram. */
    private void runChecks(TransferRequest request) {
        if (!bothVerified(request)) {
            request.reject();
            return;
        }
        List<String> outstanding =
                clearance.outstandingFor(request.getVehicle().getRegistrationNumber());
        if (request.checkConditions(outstanding)) {
            request.accept();
        } else {
            AuditLogger.getInstance()
                    .record(
                            request.getBuyer().getCnic(),
                            "transfer " + request.getId() + " blocked by " + outstanding);
        }
    }

    private boolean bothVerified(TransferRequest request) {
        return identity.verify(request.getSeller().getCnic())
                && identity.verify(request.getBuyer().getCnic());
    }

    private TransferRequest requestForBuyer(Owner buyer, Long requestId) {
        TransferRequest request =
                requests.findById(requestId)
                        .orElseThrow(() -> ApiException.notFound("Transfer not found"));
        if (!request.getBuyer().getId().equals(buyer.getId())) {
            throw ApiException.forbidden("Only the buyer can accept this transfer");
        }
        return request;
    }

    private Vehicle transferableVehicle(Owner seller, Long vehicleId) {
        Vehicle vehicle =
                vehicles.findById(vehicleId)
                        .filter(found -> found.getOwner().getId().equals(seller.getId()))
                        .orElseThrow(() -> ApiException.notFound("You have no such vehicle"));
        if (vehicle.getStatus() != VehicleStatus.APPROVED) {
            throw ApiException.conflict("Only an approved vehicle can be transferred");
        }
        if (requests.existsByVehicleAndStatusIn(vehicle, TransferStatus.OPEN)) {
            throw ApiException.conflict("This vehicle already has an open transfer");
        }
        return vehicle;
    }

    private Owner buyerFor(Owner seller, String buyerCnic) {
        User buyer = users.findByCnic(buyerCnic.trim()).orElse(null);
        if (!(buyer instanceof Owner owner)) {
            throw ApiException.notFound("No owner is registered with this CNIC");
        }
        if (owner.getId().equals(seller.getId())) {
            throw ApiException.badRequest("The buyer must be someone else");
        }
        return owner;
    }
}
