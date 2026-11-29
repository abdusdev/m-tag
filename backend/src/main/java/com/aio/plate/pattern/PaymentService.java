package com.aio.plate.pattern;

import java.math.BigDecimal;

// Adapter pattern: the interface this system expects from any payment gateway.
public interface PaymentService {

    /** Returns true when the gateway took the money. */
    boolean charge(String payerCnic, BigDecimal amount);
}
