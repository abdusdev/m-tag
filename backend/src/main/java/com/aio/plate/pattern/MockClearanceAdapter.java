package com.aio.plate.pattern;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

// Adapter pattern: stands in for the outside records. For demos, the end of the registration
// number decides what is outstanding.
@Component
public class MockClearanceAdapter implements ClearanceService {

    private static final Map<String, String> BLOCKING_SUFFIXES =
            Map.of(
                    "-TAX", "unpaid token tax",
                    "-CHL", "unpaid challans",
                    "-NOC", "missing bank NOC");

    @Override
    public List<String> outstandingFor(String registrationNumber) {
        return BLOCKING_SUFFIXES.entrySet().stream()
                .filter(entry -> registrationNumber.endsWith(entry.getKey()))
                .map(Map.Entry::getValue)
                .toList();
    }
}
