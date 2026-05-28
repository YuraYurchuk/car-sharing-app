package car.sharing.app.service.rental;

import car.sharing.app.dto.rental.RentalDto;
import car.sharing.app.dto.rental.RentalRequestDto;
import car.sharing.app.exception.DataProcessingException;
import car.sharing.app.exception.EntityNotFoundException;
import car.sharing.app.mapper.rental.RentalMapper;
import car.sharing.app.model.Car;
import car.sharing.app.model.Rental;
import car.sharing.app.model.User;
import car.sharing.app.repository.CarRepository;
import car.sharing.app.repository.RentalRepository;
import car.sharing.app.security.AuthenticationService;
import car.sharing.app.service.notification.NotificationService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {
    private final RentalMapper rentalMapper;
    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final AuthenticationService authenticationService;
    private final NotificationService notificationService;

    @Override
    public RentalDto createRental(RentalRequestDto requestDto) {
        if (rentalRepository.existsByUserIdAndActualReturnDateIsNull(
                authenticationService.getAuthenticatedUserId())) {
            throw new DataProcessingException("You already have another open rental");
        }
        Car car = carRepository.findById(requestDto.getCarId()).orElseThrow(
                () -> new EntityNotFoundException("Can't find car by id " + requestDto.getCarId())
        );
        if (car.getInventory() <= 0) {
            throw new DataProcessingException("No car available");
        }
        car.setInventory(car.getInventory() - 1);
        carRepository.save(car);
        Rental rental = rentalMapper.toModel(requestDto);
        rental.setRentalDate(LocalDateTime.now());
        rental.setActualReturnDate(null);
        rental.setUserId(authenticationService.getAuthenticatedUserId());
        notificationService.sendMessageWhenCreatedNewRental(rental);
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Override
    public Page<RentalDto> findRentals(Long userId, Boolean isActive, Pageable pageable) {
        User user = authenticationService.getAuthenticatedUser();
        boolean isManager = authenticationService.isManager(user);
        Long targetUserId = (isManager && userId != null) ? userId : user.getId();

        Page<Rental> page;
        if (isActive == null) {
            page = rentalRepository.findByUserId(targetUserId, pageable);
        } else if (isManager && userId == null) {
            page = rentalRepository.findByActualReturnDateIsNull(pageable);
        } else if (isActive) {
            page = rentalRepository.findByUserIdAndActualReturnDateIsNull(targetUserId, pageable);
        } else {
            page = rentalRepository.findByUserIdAndActualReturnDateIsNotNull(
                    targetUserId, pageable);
        }
        return page.map(rentalMapper::toDto);
    }

    @Override
    public RentalDto findSpecificRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(
                () -> new EntityNotFoundException("Can't find rental by id " + rentalId)
        );
        return rentalMapper.toDto(rental);
    }

    @Override
    public RentalDto returnCarCloseRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(
                () -> new EntityNotFoundException("Can't find rental by id " + rentalId)
        );
        if (rental.getActualReturnDate() != null) {
            throw new DataProcessingException("Car is already returned");
        }
        rental.setActualReturnDate(LocalDateTime.now());
        rentalRepository.save(rental);
        Car car = carRepository.findById(rental.getCarId()).orElseThrow(
                () -> new EntityNotFoundException("Can't find car by id " + rental.getCarId())
        );
        car.setInventory(car.getInventory() + 1);
        carRepository.save(car);
        return rentalMapper.toDto(rental);
    }
}
