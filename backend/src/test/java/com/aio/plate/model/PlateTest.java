package com.aio.plate.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PlateTest {

    private final Plate plate = new Plate("TAG-1");

    @Test
    void isManufacturedThenIssuedThenActiveAndIdle() {
        assertThat(plate.getStatus()).isEqualTo(PlateStatus.MANUFACTURED);
        plate.issue();
        plate.activate();

        assertThat(plate.getStatus()).isEqualTo(PlateStatus.ACTIVE);
        assertThat(plate.getActiveState()).isEqualTo(ActiveState.IDLE);
    }

    @Test
    void cannotBeActivatedBeforeItIsIssued() {
        assertThatThrownBy(plate::activate).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void goesToTransferPendingAndBack() {
        plate.issue();
        plate.activate();
        plate.startTransfer();

        assertThat(plate.isTransferPending()).isTrue();
        assertThatThrownBy(plate::startTransfer).isInstanceOf(IllegalStateException.class);
        plate.finishTransfer();
        assertThat(plate.getActiveState()).isEqualTo(ActiveState.IDLE);
    }

    @Test
    void aBlockedPlateCanOnlyBeDestroyed() {
        plate.issue();
        plate.activate();
        plate.block();

        assertThat(plate.getActiveState()).isNull();
        assertThatThrownBy(plate::activate).isInstanceOf(IllegalStateException.class);
        plate.changeTo(PlateStatus.DESTROYED);
        assertThat(plate.getStatus()).isEqualTo(PlateStatus.DESTROYED);
    }

    @Test
    void suspensionEndsWhenDuesArePaid() {
        plate.issue();
        plate.activate();
        plate.changeTo(PlateStatus.SUSPENDED);
        plate.activate();

        assertThat(plate.getStatus()).isEqualTo(PlateStatus.ACTIVE);
    }
}
