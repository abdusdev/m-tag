package com.aio.plate.controller;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Wallet;
import com.aio.plate.service.WalletService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService wallets;

    public WalletController(WalletService wallets) {
        this.wallets = wallets;
    }

    @GetMapping
    public WalletResponse view(Owner owner) {
        return WalletResponse.from(wallets.walletOf(owner));
    }

    public record WalletResponse(BigDecimal balance) {

        static WalletResponse from(Wallet wallet) {
            return new WalletResponse(wallet.getBalance());
        }
    }
}
