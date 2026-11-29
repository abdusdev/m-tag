package com.aio.plate.model;

import java.util.Map;
import java.util.Set;

// State pattern (light): the plate state machine. Each state knows which states may follow it.
public enum PlateStatus {
    MANUFACTURED,
    ISSUED,
    ACTIVE,
    SUSPENDED,
    BLOCKED,
    DESTROYED;

    // ACTIVE to SUSPENDED: unpaid dues. To BLOCKED: lost or stolen. DESTROYED is final.
    private static final Map<PlateStatus, Set<PlateStatus>> TRANSITIONS =
            Map.of(
                    MANUFACTURED, Set.of(ISSUED),
                    ISSUED, Set.of(ACTIVE),
                    ACTIVE, Set.of(SUSPENDED, BLOCKED, DESTROYED),
                    SUSPENDED, Set.of(ACTIVE, BLOCKED),
                    BLOCKED, Set.of(DESTROYED),
                    DESTROYED, Set.of());

    public boolean canMoveTo(PlateStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }
}
