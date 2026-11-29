package com.aio.plate.repository;

import com.aio.plate.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByCnic(String cnic);
}
