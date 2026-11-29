package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Wallet;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.PaymentService;
import com.aio.plate.repository.WalletRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository wallets;
    private final PaymentService payments;

    public WalletService(WalletRepository wallets, PaymentService payments) {
        this.wallets = wallets;
        this.payments = payments;
    }

    /** Every owner has exactly one wallet, created the first time it is needed. */
    @Transactional
    public Wallet walletOf(Owner owner) {
        return wallets.findByOwner(owner).orElseGet(() -> wallets.save(new Wallet(owner)));
    }

    @Transactional
    public Wallet topUp(Owner owner, BigDecimal amount) {
        Wallet wallet = walletOf(owner);
        if (!payments.charge(owner.getCnic(), amount)) {
            throw ApiException.badRequest("The payment was declined");
        }
        wallet.topUp(amount);
        AuditLogger.getInstance().record(owner.getCnic(), "topped up " + amount);
        return wallet;
    }
}
