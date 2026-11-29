package com.aio.plate.repository;

import com.aio.plate.model.TollTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TollTransactionRepository extends JpaRepository<TollTransaction, Long> {}
