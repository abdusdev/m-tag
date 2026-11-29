package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.Instant;

/** One scan. It keeps the wallet used at that moment, so history stays with that owner. */
@Entity
public class TollTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scanned_at", nullable = false)
    private Instant time;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TollStatus status;

    @ManyToOne(optional = false)
    private Wallet wallet;

    @ManyToOne(optional = false)
    private Vehicle vehicle;

    @ManyToOne(optional = false)
    private TollPlaza plaza;

    protected TollTransaction() {}

    public TollTransaction(
            Wallet wallet, Vehicle vehicle, TollPlaza plaza, BigDecimal amount, TollStatus status) {
        this.wallet = wallet;
        this.vehicle = vehicle;
        this.plaza = plaza;
        this.amount = amount;
        this.status = status;
        this.time = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Instant getTime() {
        return time;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TollStatus getStatus() {
        return status;
    }

    public TollPlaza getPlaza() {
        return plaza;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}
