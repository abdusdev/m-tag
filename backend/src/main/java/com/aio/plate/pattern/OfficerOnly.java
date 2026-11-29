package com.aio.plate.pattern;

import com.aio.plate.model.Role;
import com.aio.plate.model.User;
import com.aio.plate.service.ApiException;

/** The one role check shared by the officer proxies. */
final class OfficerOnly {

    private OfficerOnly() {}

    static void check(User actor) {
        if (actor.getRole() != Role.OFFICER) {
            throw ApiException.forbidden("Only an excise officer can do this");
        }
    }
}
