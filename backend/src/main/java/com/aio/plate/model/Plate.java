package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** The physical plate. It stores only a tag ID; everything else is linked in the database. */
@Entity
public class Plate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String tagId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlateStatus status;

    /** Set only while the plate is ACTIVE. */
    @Enumerated(EnumType.STRING)
    private ActiveState activeState;

    protected Plate() {}

    public Plate(String tagId) {
        this.tagId = tagId;
        this.status = PlateStatus.MANUFACTURED;
    }

    public void issue() {
        changeTo(PlateStatus.ISSUED);
    }

    public void activate() {
        changeTo(PlateStatus.ACTIVE);
    }

    public void block() {
        changeTo(PlateStatus.BLOCKED);
    }

    /** Moves along the state machine. Entering ACTIVE always starts in IDLE. */
    public void changeTo(PlateStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("A " + status + " plate cannot become " + next);
        }
        status = next;
        activeState = next == PlateStatus.ACTIVE ? ActiveState.IDLE : null;
    }

    public void startTransfer() {
        if (activeState != ActiveState.IDLE) {
            throw new IllegalStateException("Only an active, idle plate can start a transfer");
        }
        activeState = ActiveState.TRANSFER_PENDING;
    }

    /** Back to IDLE, whether the transfer was approved, rejected or cancelled. */
    public void finishTransfer() {
        if (activeState == ActiveState.TRANSFER_PENDING) {
            activeState = ActiveState.IDLE;
        }
    }

    public boolean isTransferPending() {
        return activeState == ActiveState.TRANSFER_PENDING;
    }

    public String getTagId() {
        return tagId;
    }

    public PlateStatus getStatus() {
        return status;
    }

    public ActiveState getActiveState() {
        return activeState;
    }
}
