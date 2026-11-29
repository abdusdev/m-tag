package com.aio.plate.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class VehicleTest {

    private final Wallet wallet = new Wallet(new Owner("A", "1", "hash"));
    private final Vehicle vehicle = new Vehicle("CH", "EN", "REG", VehicleCategory.CAR, wallet);

    @Test
    void startsPendingWithoutAPlate() {
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.PENDING);
        assertThat(vehicle.getPlate()).isNull();
    }

    @Test
    void getsAPlateWhenApproved() {
        vehicle.approve(new Plate("TAG-1"));

        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.APPROVED);
        assertThat(vehicle.getPlate().getStatus()).isEqualTo(PlateStatus.ACTIVE);
    }

    @Test
    void movesOwnerAndWalletTogether() {
        Wallet buyers = new Wallet(new Owner("B", "2", "hash"));
        vehicle.approve(new Plate("TAG-3"));

        vehicle.transferTo(buyers);

        assertThat(vehicle.getWallet()).isSameAs(buyers);
        assertThat(vehicle.getOwner()).isSameAs(buyers.getOwner());
    }

    @Test
    void cannotBeDecidedTwice() {
        vehicle.reject();

        assertThatThrownBy(() -> vehicle.approve(new Plate("TAG-2")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(vehicle.getPlate()).isNull();
    }
}
