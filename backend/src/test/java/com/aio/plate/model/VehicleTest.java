package com.aio.plate.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class VehicleTest {

    private final Vehicle vehicle =
            new Vehicle("CH", "EN", "REG", VehicleCategory.CAR, new Owner("A", "1", "hash"));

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
    void cannotBeDecidedTwice() {
        vehicle.reject();

        assertThatThrownBy(() -> vehicle.approve(new Plate("TAG-2")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(vehicle.getPlate()).isNull();
    }
}
