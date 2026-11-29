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

    protected Plate() {}

    public Plate(String tagId) {
        this.tagId = tagId;
        this.status = PlateStatus.ACTIVE;
    }

    public String getTagId() {
        return tagId;
    }

    public PlateStatus getStatus() {
        return status;
    }
}
