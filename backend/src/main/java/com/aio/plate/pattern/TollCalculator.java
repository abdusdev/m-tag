package com.aio.plate.pattern;

import com.aio.plate.model.VehicleCategory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

// Strategy pattern: picks the strategy by category. A new category needs only a new strategy.
@Component
public class TollCalculator {

    private final Map<VehicleCategory, TollStrategy> strategies;

    public TollCalculator(List<TollStrategy> available) {
        this.strategies =
                available.stream()
                        .collect(Collectors.toMap(TollStrategy::category, Function.identity()));
    }

    public BigDecimal tollFor(VehicleCategory category) {
        TollStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No toll rule for " + category);
        }
        return strategy.toll();
    }
}
