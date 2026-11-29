package com.aio.plate.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("OFFICER")
public class ExciseOfficer extends User {

    protected ExciseOfficer() {}

    public ExciseOfficer(String name, String cnic, String password) {
        super(name, cnic, password);
    }

    @Override
    public Role getRole() {
        return Role.OFFICER;
    }
}
