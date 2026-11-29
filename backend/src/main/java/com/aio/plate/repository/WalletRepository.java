package com.aio.plate.repository;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Wallet;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByOwner(Owner owner);
}
