package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.TollPlaza;
import com.aio.plate.model.TollStatus;
import com.aio.plate.model.TollTransaction;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.Wallet;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.TollCalculator;
import com.aio.plate.repository.TollPlazaRepository;
import com.aio.plate.repository.TollTransactionRepository;
import com.aio.plate.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TollService {

    private final VehicleRepository vehicles;
    private final TollTransactionRepository transactions;
    private final WalletService wallets;
    private final TollCalculator calculator;
    private final TollPlazaRepository plazas;

    public TollService(
            VehicleRepository vehicles,
            TollTransactionRepository transactions,
            WalletService wallets,
            TollCalculator calculator,
            TollPlazaRepository plazas) {
        this.vehicles = vehicles;
        this.transactions = transactions;
        this.wallets = wallets;
        this.calculator = calculator;
        this.plazas = plazas;
    }

    /** The car always passes. Too little balance only marks the toll as unpaid. */
    @Transactional
    public TollTransaction scan(String tagId, Long plazaId) {
        TollPlaza plaza =
                plazas.findById(plazaId)
                        .orElseThrow(() -> ApiException.notFound("Unknown toll plaza"));
        Vehicle vehicle =
                vehicles.findByPlateTagId(tagId.trim().toUpperCase(Locale.ROOT))
                        .orElseThrow(() -> ApiException.notFound("Unknown tag ID"));
        Wallet wallet = wallets.walletOf(vehicle.getOwner());
        BigDecimal amount = calculator.tollFor(vehicle.getCategory());
        TollStatus status = charge(wallet, amount);
        AuditLogger.getInstance()
                .record(tagId, "toll " + amount + " " + status + " at " + plaza.getName());
        return transactions.save(new TollTransaction(wallet, vehicle, plaza, amount, status));
    }

    public List<TollPlaza> plazas() {
        return plazas.findAll();
    }

    /** Tolls paid from, or owed by, this owner's wallet, newest first. */
    @Transactional
    public List<TollTransaction> history(Owner owner) {
        return transactions.findByWalletOrderByTimeDescIdDesc(wallets.walletOf(owner));
    }

    private TollStatus charge(Wallet wallet, BigDecimal amount) {
        if (!wallet.canPay(amount)) {
            return TollStatus.UNPAID;
        }
        wallet.deduct(amount);
        return TollStatus.PAID;
    }
}
