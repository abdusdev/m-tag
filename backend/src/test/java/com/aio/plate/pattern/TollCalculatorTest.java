package com.aio.plate.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import com.aio.plate.model.VehicleCategory;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TollCalculatorTest {

    private final TollCalculator calculator =
            new TollCalculator(List.of(new CarToll(), new BusToll(), new TruckToll()));

    @ParameterizedTest
    @CsvSource({"CAR,100", "BUS,250", "TRUCK,400"})
    void chargesByCategory(VehicleCategory category, String amount) {
        assertThat(calculator.tollFor(category)).isEqualByComparingTo(amount);
    }
}
