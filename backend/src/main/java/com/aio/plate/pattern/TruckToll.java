package com.aio.plate.pattern;

import com.aio.plate.model.VehicleCategory;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

// Strategy pattern
@Component
public class TruckToll implements TollStrategy {

    @Override
    public VehicleCategory category() {
        return VehicleCategory.TRUCK;
    }

    @Override
    public BigDecimal toll() {
        return new BigDecimal("400");
    }
}
