package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.util.List;

@Entity
public class TransferRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus status;

    @ManyToOne(optional = false)
    private Owner seller;

    @ManyToOne(optional = false)
    private Owner buyer;

    @ManyToOne(optional = false)
    private Vehicle vehicle;

    @ManyToOne private ExciseOfficer approvedBy;

    protected TransferRequest() {}

    /** Opening a request puts the plate into TransferPending. */
    public TransferRequest(Vehicle vehicle, Owner buyer) {
        vehicle.startTransfer();
        this.vehicle = vehicle;
        this.seller = vehicle.getOwner();
        this.buyer = buyer;
        this.status = TransferStatus.PENDING;
    }

    /** Rejects the request when anything is still outstanding. Returns true when all is cleared. */
    public boolean checkConditions(List<String> outstanding) {
        if (outstanding.isEmpty()) {
            return true;
        }
        reject();
        return false;
    }

    public void accept() {
        moveTo(TransferStatus.ACCEPTED);
    }

    /**
     * Applies the approved sale: records the officer and moves the owner and wallet links to the
     * buyer. Rollback is done by the database transaction around this call.
     */
    public void commit(ExciseOfficer officer, Wallet buyersWallet) {
        moveTo(TransferStatus.APPROVED);
        this.approvedBy = officer;
        vehicle.transferTo(buyersWallet);
    }

    public void reject() {
        moveTo(TransferStatus.REJECTED);
    }

    private void moveTo(TransferStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("A " + status + " transfer cannot become " + next);
        }
        status = next;
        if (next == TransferStatus.APPROVED || next == TransferStatus.REJECTED) {
            vehicle.finishTransfer();
        }
    }

    public Long getId() {
        return id;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Owner getSeller() {
        return seller;
    }

    public Owner getBuyer() {
        return buyer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ExciseOfficer getApprovedBy() {
        return approvedBy;
    }
}
