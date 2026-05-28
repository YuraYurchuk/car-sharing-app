package car.sharing.app.service.rental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {
    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private RentalMapper rentalMapper;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private RentalServiceImpl rentalService;

    private Car car;
    private User user;
    private User manager;
    private Long userId;
    private RentalRequestDto requestDto;
    private Rental rental;
    private RentalDto rentalDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        userId = 1L;

        user = new User();
        user.setId(userId);

        manager = new User();
        manager.setId(2L);

        car = new Car();
        car.setId(1L);
        car.setInventory(5);
        car.setDailyFee(BigDecimal.valueOf(100));

        requestDto = new RentalRequestDto();
        requestDto.setCarId(1L);

        rental = new Rental();
        rental.setId(1L);
        rental.setUserId(userId);
        rental.setCarId(1L);

        rentalDto = new RentalDto(
                1L,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7),
                null,
                1L,
                userId
        );

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Successfully creates a new rental")
    void createRental_ValidRequest_ReturnsRentalDto() {
        when(authenticationService.getAuthenticatedUserId()).thenReturn(userId);
        when(rentalRepository.existsByUserIdAndActualReturnDateIsNull(userId)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalMapper.toModel(requestDto)).thenReturn(rental);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        RentalDto result = rentalService.createRental(requestDto);

        assertNotNull(result);
        assertEquals(4, car.getInventory());
        assertEquals(rentalDto.id(), result.id());
        verify(carRepository).save(car);
        verify(rentalRepository).save(any(Rental.class));
        verify(notificationService).sendMessageWhenCreatedNewRental(any(Rental.class));
    }

    @Test
    @DisplayName("User already has an open rental — throws DataProcessingException")
    void createRental_OpenRentalExists_ThrowsException() {
        when(authenticationService.getAuthenticatedUserId()).thenReturn(userId);
        when(rentalRepository.existsByUserIdAndActualReturnDateIsNull(userId)).thenReturn(true);

        assertThrows(DataProcessingException.class, () -> rentalService.createRental(requestDto));

        verify(carRepository, never()).save(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Car not found — throws EntityNotFoundException")
    void createRental_CarNotFound_ThrowsException() {
        when(authenticationService.getAuthenticatedUserId()).thenReturn(userId);
        when(rentalRepository.existsByUserIdAndActualReturnDateIsNull(userId)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> rentalService.createRental(requestDto));

        assertEquals("Can't find car by id 1", ex.getMessage());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Car inventory is zero — throws DataProcessingException")
    void createRental_NoInventory_ThrowsException() {
        car.setInventory(0);
        when(authenticationService.getAuthenticatedUserId()).thenReturn(userId);
        when(rentalRepository.existsByUserIdAndActualReturnDateIsNull(userId)).thenReturn(false);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> rentalService.createRental(requestDto));

        assertEquals("No car available", ex.getMessage());
        verify(carRepository, never()).save(any());
    }

    @Test
    @DisplayName("Regular user finds own rentals regardless of userId parameter")
    void findRentals_RegularUser_ReturnsOwnRentals() {
        Page<Rental> page = new PageImpl<>(List.of(rental));
        when(authenticationService.getAuthenticatedUser()).thenReturn(user);
        when(authenticationService.isManager(user)).thenReturn(false);
        when(rentalRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        Page<RentalDto> result = rentalService.findRentals(99L, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(rentalRepository).findByUserId(userId, pageable);
    }

    @Test
    @DisplayName("Manager finds rentals by target userId")
    void findRentals_ManagerWithTargetUserId_ReturnsTargetRentals() {
        Page<Rental> page = new PageImpl<>(List.of(rental));
        Long targetId = 5L;
        when(authenticationService.getAuthenticatedUser()).thenReturn(manager);
        when(authenticationService.isManager(manager)).thenReturn(true);
        when(rentalRepository.findByUserId(targetId, pageable)).thenReturn(page);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        Page<RentalDto> result = rentalService.findRentals(targetId, null, pageable);

        assertNotNull(result);
        verify(rentalRepository).findByUserId(targetId, pageable);
    }

    @Test
    @DisplayName("Manager finds all active rentals when userId is null")
    void findRentals_ManagerActiveRentalsNoUserId_ReturnsAllActiveRentals() {
        Page<Rental> page = new PageImpl<>(List.of(rental));
        when(authenticationService.getAuthenticatedUser()).thenReturn(manager);
        when(authenticationService.isManager(manager)).thenReturn(true);
        when(rentalRepository.findByActualReturnDateIsNull(pageable)).thenReturn(page);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        Page<RentalDto> result = rentalService.findRentals(null, true, pageable);

        assertNotNull(result);
        verify(rentalRepository).findByActualReturnDateIsNull(pageable);
    }

    @Test
    @DisplayName("User finds own active rentals")
    void findRentals_UserActive_ReturnsOwnActiveRentals() {
        Page<Rental> page = new PageImpl<>(List.of(rental));
        when(authenticationService.getAuthenticatedUser()).thenReturn(user);
        when(authenticationService.isManager(user)).thenReturn(false);
        when(rentalRepository.findByUserIdAndActualReturnDateIsNull(
                userId, pageable)).thenReturn(page);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        Page<RentalDto> result = rentalService.findRentals(null, true, pageable);

        assertNotNull(result);
        verify(rentalRepository).findByUserIdAndActualReturnDateIsNull(userId, pageable);
    }

    @Test
    @DisplayName("User finds own completed rentals")
    void findRentals_UserNotActive_ReturnsOwnCompletedRentals() {
        Page<Rental> page = new PageImpl<>(List.of(rental));
        when(authenticationService.getAuthenticatedUser()).thenReturn(user);
        when(authenticationService.isManager(user)).thenReturn(false);
        when(rentalRepository.findByUserIdAndActualReturnDateIsNotNull(
                userId, pageable)).thenReturn(page);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        Page<RentalDto> result = rentalService.findRentals(null, false, pageable);

        assertNotNull(result);
        verify(rentalRepository).findByUserIdAndActualReturnDateIsNotNull(userId, pageable);
    }

    @Test
    @DisplayName("findSpecificRental: Success - returns rental DTO for existing ID")
    void findSpecificRental_ExistingId_ReturnsRentalDto() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        RentalDto result = rentalService.findSpecificRental(1L);

        assertNotNull(result);
        assertEquals(rentalDto.id(), result.id());
        verify(rentalRepository).findById(1L);
    }

    @Test
    @DisplayName("findSpecificRental: Failure - throws EntityNotFoundException for non-existing ID")
    void findSpecificRental_NonExistingId_ThrowsException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> rentalService.findSpecificRental(1L));

        assertEquals("Can't find rental by id 1", ex.getMessage());
        verify(rentalRepository).findById(1L);
        verify(rentalMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("returnCarCloseRental: Success - updates return date and increases inventory")
    void returnCarCloseRental_ValidId_ReturnsRentalDto() {
        rental.setActualReturnDate(null);
        final int initialInventory = car.getInventory();

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(carRepository.findById(rental.getCarId())).thenReturn(Optional.of(car));
        when(rentalRepository.save(rental)).thenReturn(rental);
        when(carRepository.save(car)).thenReturn(car);
        when(rentalMapper.toDto(rental)).thenReturn(rentalDto);

        RentalDto result = rentalService.returnCarCloseRental(1L);

        assertNotNull(result);
        assertNotNull(rental.getActualReturnDate());
        assertEquals(initialInventory + 1, car.getInventory());
        verify(rentalRepository).save(rental);
        verify(carRepository).save(car);
    }

    @Test
    @DisplayName("returnCarCloseRental: Failure - car already returned")
    void returnCarCloseRental_AlreadyReturned_ThrowsException() {
        rental.setActualReturnDate(LocalDateTime.now());

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        DataProcessingException ex = assertThrows(DataProcessingException.class,
                () -> rentalService.returnCarCloseRental(1L));

        assertEquals("Car is already returned", ex.getMessage());
        verify(rentalRepository, never()).save(any());
        verify(carRepository, never()).save(any());
    }

    @Test
    @DisplayName("returnCarCloseRental: Failure - rental ID not found")
    void returnCarCloseRental_RentalNotFound_ThrowsException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> rentalService.returnCarCloseRental(1L));

        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("returnCarCloseRental: Failure - car not found for rental")
    void returnCarCloseRental_CarNotFound_ThrowsException() {
        rental.setActualReturnDate(null);

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(carRepository.findById(rental.getCarId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> rentalService.returnCarCloseRental(1L));

        verify(carRepository, never()).save(any());
    }
}
