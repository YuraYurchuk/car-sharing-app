package car.sharing.app.dto.rental;

import java.time.LocalDateTime;

public record RentalDto(
        Long id,
        LocalDateTime rentalDate,
        LocalDateTime returnDate,
        LocalDateTime actualReturnDate,
        Long carId,
        Long userId
) {
}
