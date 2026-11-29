package com.aio.plate.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("OWNER")
public class Owner extends User {

    protected Owner() {}

    public Owner(String name, String cnic, String password) {
        super(name, cnic, password);
    }

    @Override
    public Role getRole() {
        return Role.OWNER;
    }
}
