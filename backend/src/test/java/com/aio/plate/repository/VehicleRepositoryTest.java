package com.aio.plate.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Vehicle;
import com.aio.plate.model.VehicleCategory;
import com.aio.plate.model.Wallet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class VehicleRepositoryTest {

    @Autowired private VehicleRepository vehicles;
    @Autowired private UserRepository users;
    @Autowired private WalletRepository wallets;

    @Test
    void refusesASecondVehicleWithTheSameChassisNumber() {
        Owner owner = users.save(new Owner("A", "99999-9999999-9", "hash"));
        Wallet wallet = wallets.save(new Wallet(owner));
        vehicles.saveAndFlush(new Vehicle("CH-1", "EN-1", "R-1", VehicleCategory.CAR, wallet));

        Vehicle copy = new Vehicle("CH-1", "EN-2", "R-2", VehicleCategory.CAR, wallet);

        assertThatThrownBy(() -> vehicles.saveAndFlush(copy))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
