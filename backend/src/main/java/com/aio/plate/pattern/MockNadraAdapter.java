package com.aio.plate.pattern;

import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

// Adapter pattern: stands in for NADRA. It verifies every well-formed CNIC except a fixed list,
// so people who sign up can use the system and rejection can still be shown.
@Component
public class MockNadraAdapter implements IdentityService {

    private static final Pattern CNIC = Pattern.compile("\\d{5}-\\d{7}-\\d");
    private static final Set<String> REJECTED = Set.of("44444-4444444-4");

    @Override
    public boolean verify(String cnic) {
        return CNIC.matcher(cnic).matches() && !REJECTED.contains(cnic);
    }
}
