package com.aio.plate.controller;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Wallet;
import com.aio.plate.service.WalletService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PostMapping("/topup")
    public WalletResponse topUp(Owner owner, @Valid @RequestBody TopUpRequest request) {
        return WalletResponse.from(wallets.topUp(owner, request.amount()));
    }

    public record TopUpRequest(
            @NotNull(message = "Amount is required")
                    @Positive(message = "Amount must be positive")
                    @Digits(
                            integer = 7,
                            fraction = 2,
                            message = "Amount is too large or too precise")
                    BigDecimal amount) {}

    public record WalletResponse(Long walletId, BigDecimal balance) {

        static WalletResponse from(Wallet wallet) {
            return new WalletResponse(wallet.getWalletId(), wallet.getBalance());
        }
    }
}
