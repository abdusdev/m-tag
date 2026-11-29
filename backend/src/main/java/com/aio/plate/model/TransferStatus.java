package com.aio.plate.model;

// State pattern (light): each status knows which statuses may follow it.
public enum TransferStatus {
    PENDING,
    ACCEPTED,
    APPROVED,
    REJECTED;

    public boolean canMoveTo(TransferStatus next) {
        return switch (this) {
            case PENDING -> next == ACCEPTED || next == REJECTED;
            case ACCEPTED -> next == APPROVED || next == REJECTED;
            case APPROVED, REJECTED -> false;
        };
    }
}
