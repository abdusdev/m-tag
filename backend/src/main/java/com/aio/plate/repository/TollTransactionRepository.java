package com.aio.plate.repository;

import com.aio.plate.model.TollTransaction;
import com.aio.plate.model.Wallet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TollTransactionRepository extends JpaRepository<TollTransaction, Long> {

    List<TollTransaction> findByWalletOrderByTimeDescIdDesc(Wallet wallet);
}
