package com.aio.plate.model;

// State pattern (light): each status knows which statuses may follow it.
public enum VehicleStatus {
    PENDING,
    APPROVED,
    REJECTED;

    public boolean canMoveTo(VehicleStatus next) {
        return this == PENDING && next != PENDING;
    }
}
