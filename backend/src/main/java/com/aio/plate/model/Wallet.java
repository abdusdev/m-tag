package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Version;
import java.math.BigDecimal;

/** Belongs to a person, not to a car, so it stays with the seller after a sale. */
@Entity
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long walletId;

    /** Stops two tolls at the same moment from spending the same money. */
    @Version private long version;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;

    @OneToOne(optional = false)
    @JoinColumn(name = "owner_id", unique = true)
    private Owner owner;

    protected Wallet() {}

    public Wallet(Owner owner) {
        this.owner = owner;
        this.balance = BigDecimal.ZERO;
    }

    public void topUp(BigDecimal amount) {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    public boolean canPay(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void deduct(BigDecimal amount) {
        requirePositive(amount);
        if (!canPay(amount)) {
            throw new IllegalStateException("Not enough balance");
        }
        balance = balance.subtract(amount);
    }

    private void requirePositive(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public Long getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Owner getOwner() {
        return owner;
    }
}
