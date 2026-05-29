package car.sharing.app.service.rental;

import car.sharing.app.dto.rental.RentalDto;
import car.sharing.app.dto.rental.RentalRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RentalService {
    RentalDto createRental(RentalRequestDto requestDto);

    Page<RentalDto> findRentals(Long userId, Boolean isActive, Pageable pageable);

    RentalDto findSpecificRental(Long rentalId);

    RentalDto returnCarCloseRental(Long rentalId);
}
