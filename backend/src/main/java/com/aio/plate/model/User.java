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
import java.util.function.Predicate;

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

    /**
     * True when the password check accepts this user's stored hash. The caller supplies the check,
     * so the model does not depend on how passwords are encoded.
     */
    public boolean login(Predicate<String> passwordCheck) {
        return passwordCheck.test(password);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCnic() {
        return cnic;
    }
}
