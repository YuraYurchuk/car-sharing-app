package car.sharing.app.dto.car;

import car.sharing.app.model.Car;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class CarRequestDto {
    @NotNull(message = "inventory is required")
    @Positive(message = "inventory mast grater than 0")
    private Integer inventory;
    @NotNull(message = "dailyFee is required")
    @Positive(message = "dailyFee mast grater than 0")
    private BigDecimal dailyFee;
    @NotBlank(message = "model is required")
    private String model;
    @NotBlank(message = "brand is required")
    private String brand;
    @NotNull(message = "carType is required")
    private Car.Type carType;
}
