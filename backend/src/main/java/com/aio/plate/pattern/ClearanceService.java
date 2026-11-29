package com.aio.plate.pattern;

import java.util.List;

// Adapter pattern: the interface this system expects from the tax, challan and bank records.
public interface ClearanceService {

    /** Returns what still blocks a transfer. An empty list means all is cleared. */
    List<String> outstandingFor(String registrationNumber);
}
