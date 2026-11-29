package com.aio.plate.repository;

import com.aio.plate.model.TollPlaza;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TollPlazaRepository extends JpaRepository<TollPlaza, Long> {

    Optional<TollPlaza> findByName(String name);
}
