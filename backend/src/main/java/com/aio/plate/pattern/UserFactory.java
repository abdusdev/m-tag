package com.aio.plate.pattern;

import com.aio.plate.model.ExciseOfficer;
import com.aio.plate.model.Owner;
import com.aio.plate.model.Role;
import com.aio.plate.model.User;

// Factory pattern: callers ask for a role and never name the concrete class.
public final class UserFactory {

    private UserFactory() {}

    public static User create(Role role, String name, String cnic, String passwordHash) {
        return switch (role) {
            case OWNER -> new Owner(name, cnic, passwordHash);
            case OFFICER -> new ExciseOfficer(name, cnic, passwordHash);
        };
    }
}
