package com.aio.plate.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String chassisNumber;

    @Column(nullable = false, unique = true, updatable = false)
    private String engineNumber;

    @Column(nullable = false, unique = true)
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;

    @ManyToOne(optional = false)
    private Owner owner;

    /** The wallet tolls are charged to. It changes together with the owner. */
    @ManyToOne(optional = false)
    private Wallet wallet;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "plate_id", unique = true)
    private Plate plate;

    protected Vehicle() {}

    public Vehicle(
            String chassisNumber,
            String engineNumber,
            String registrationNumber,
            VehicleCategory category,
            Wallet wallet) {
        this.chassisNumber = chassisNumber;
        this.engineNumber = engineNumber;
        this.registrationNumber = registrationNumber;
        this.category = category;
        this.owner = wallet.getOwner();
        this.wallet = wallet;
        this.status = VehicleStatus.PENDING;
    }

    /** Approval is the only way a vehicle gets its plate. The plate is issued and activated. */
    public void approve(Plate newPlate) {
        moveTo(VehicleStatus.APPROVED);
        newPlate.issue();
        newPlate.activate();
        this.plate = newPlate;
    }

    public void startTransfer() {
        if (plate == null) {
            throw new IllegalStateException("Only a vehicle with a plate can be transferred");
        }
        plate.startTransfer();
    }

    public void finishTransfer() {
        plate.finishTransfer();
    }

    public void reject() {
        moveTo(VehicleStatus.REJECTED);
    }

    /**
     * A sale changes only the owner and wallet links, together. The plate and its tag ID stay on
     * the car, and the old wallet stays with the seller.
     */
    public void transferTo(Wallet newWallet) {
        if (status != VehicleStatus.APPROVED) {
            throw new IllegalStateException("Only an approved vehicle can change owner");
        }
        this.owner = newWallet.getOwner();
        this.wallet = newWallet;
    }

    private void moveTo(VehicleStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("The vehicle is already " + status);
        }
        status = next;
    }

    public Long getId() {
        return id;
    }

    public String getChassisNumber() {
        return chassisNumber;
    }

    public String getEngineNumber() {
        return engineNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleCategory getCategory() {
        return category;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public Owner getOwner() {
        return owner;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public Plate getPlate() {
        return plate;
    }
}
