package com.aio.plate.pattern;

// Adapter pattern: the interface this system expects from the identity authority.
public interface IdentityService {

    boolean verify(String cnic);
}
