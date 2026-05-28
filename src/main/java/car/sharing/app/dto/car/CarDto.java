package car.sharing.app.dto.car;

import car.sharing.app.model.Car;
import java.math.BigDecimal;

public record CarDto(
        Long id,
        int inventory,
        BigDecimal dailyFee,
        String model,
        String brand,
        Car.Type carType) {
}
