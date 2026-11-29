package com.aio.plate.pattern;

import com.aio.plate.model.VehicleCategory;
import java.math.BigDecimal;

// Strategy pattern: one toll rule per vehicle category.
public interface TollStrategy {

    VehicleCategory category();

    BigDecimal toll();
}
