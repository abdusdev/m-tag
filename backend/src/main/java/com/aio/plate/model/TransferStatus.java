package com.aio.plate.model;

import java.util.List;

// State pattern (light): each status knows which statuses may follow it.
public enum TransferStatus {
    PENDING,
    ACCEPTED,
    APPROVED,
    REJECTED;

    /** Requests that still wait for someone. */
    public static final List<TransferStatus> OPEN = List.of(PENDING, ACCEPTED);

    public boolean canMoveTo(TransferStatus next) {
        return switch (this) {
            case PENDING -> next == ACCEPTED || next == REJECTED;
            case ACCEPTED -> next == APPROVED || next == REJECTED;
            case APPROVED, REJECTED -> false;
        };
    }
}
