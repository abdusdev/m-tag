package com.aio.plate.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import com.aio.plate.model.ExciseOfficer;
import com.aio.plate.model.Owner;
import com.aio.plate.model.Role;
import com.aio.plate.model.User;
import org.junit.jupiter.api.Test;

class UserFactoryTest {

    @Test
    void createsAnOwner() {
        User user = UserFactory.create(Role.OWNER, "A", "1", "hash");

        assertThat(user).isInstanceOf(Owner.class);
        assertThat(user.getRole()).isEqualTo(Role.OWNER);
    }

    @Test
    void createsAnOfficer() {
        User user = UserFactory.create(Role.OFFICER, "B", "2", "hash");

        assertThat(user).isInstanceOf(ExciseOfficer.class);
        assertThat(user.getRole()).isEqualTo(Role.OFFICER);
    }
}
