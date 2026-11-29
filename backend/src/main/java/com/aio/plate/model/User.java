package com.aio.plate.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/** A person who can sign in. The subclass decides the role. */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String cnic;

    @Column(nullable = false)
    private String password;

    protected User() {}

    protected User(String name, String cnic, String password) {
        this.name = name;
        this.cnic = cnic;
        this.password = password;
    }

    public abstract Role getRole();

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCnic() {
        return cnic;
    }

    /** The stored password hash, never the plain password. */
    public String getPassword() {
        return password;
    }
}
