package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Wallet;
import com.aio.plate.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository wallets;

    public WalletService(WalletRepository wallets) {
        this.wallets = wallets;
    }

    /** Every owner has exactly one wallet, created the first time it is needed. */
    @Transactional
    public Wallet walletOf(Owner owner) {
        return wallets.findByOwner(owner).orElseGet(() -> wallets.save(new Wallet(owner)));
    }
}
