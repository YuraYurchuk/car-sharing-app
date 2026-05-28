package car.sharing.app.dto.rental;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class RentalRequestDto {
    @NotNull(message = "car id is required")
    private Long carId;
    @NotNull(message = "return date is required")
    @Future(message = "Return date must be in the future")
    private LocalDateTime returnDate;
}
