package com.aio.plate.pattern;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

// Adapter pattern: stands in for the outside gateway and accepts any amount.
// A real gateway gets its own adapter, and no service changes.
@Component
public class MockGatewayAdapter implements PaymentService {

    @Override
    public boolean charge(String payerCnic, BigDecimal amount) {
        return true;
    }
}
