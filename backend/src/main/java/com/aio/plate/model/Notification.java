package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/** A message to one owner, written by the observer. */
@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Owner recipient;

    @Column(nullable = false)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Notification() {}

    public Notification(Owner recipient, String message) {
        this.recipient = recipient;
        this.message = message;
        this.createdAt = Instant.now();
    }

    public Owner getRecipient() {
        return recipient;
    }

    public String getMessage() {
        return message;
    }
}
