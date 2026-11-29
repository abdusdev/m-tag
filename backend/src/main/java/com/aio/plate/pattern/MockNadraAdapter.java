package com.aio.plate.pattern;

import java.util.Set;
import org.springframework.stereotype.Component;

// Adapter pattern: stands in for NADRA and verifies a fixed list of CNICs.
@Component
public class MockNadraAdapter implements IdentityService {

    private static final Set<String> VERIFIED = Set.of("11111-1111111-1", "22222-2222222-2");

    @Override
    public boolean verify(String cnic) {
        return VERIFIED.contains(cnic);
    }
}
