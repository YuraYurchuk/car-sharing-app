package car.sharing.app.service.car;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import car.sharing.app.dto.car.CarDto;
import car.sharing.app.dto.car.CarRequestDto;
import car.sharing.app.exception.EntityNotFoundException;
import car.sharing.app.mapper.car.CarMapper;
import car.sharing.app.model.Car;
import car.sharing.app.model.Rental;
import car.sharing.app.repository.CarRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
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
class CarServiceTest {
    @Mock
    private CarRepository carRepository;
    @Mock
    private CarMapper carMapper;
    @InjectMocks
    private CarServiceImpl carService;

    private CarRequestDto carRequestDto;
    private Car car;
    private CarDto carDto;
    private Rental rental;

    @BeforeEach
    void setUp() {
        carRequestDto = new CarRequestDto()
                .setInventory(3)
                .setDailyFee(new BigDecimal("50.00"))
                .setModel("Grand Scenic 2")
                .setBrand("Reno")
                .setCarType(Car.Type.UNIVERSAL);

        car = new Car()
                .setId(1L)
                .setInventory(3)
                .setDailyFee(new BigDecimal("50.00"))
                .setModel("Grand Scenic 2")
                .setBrand("Reno")
                .setCarType(Car.Type.UNIVERSAL);

        carDto = new CarDto(
                1L,
                3,
                new BigDecimal("50.00"),
                "Grand Scenic 2",
                "Reno",
                Car.Type.UNIVERSAL
        );

        rental = new Rental()
                .setUserId(1L)
                .setCarId(1L)
                .setReturnDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Save a new car - Success")
    void save_validCarRequestDto_shouldReturnCarDto() {
        when(carMapper.toModel(carRequestDto)).thenReturn(car);
        when(carMapper.toDto(car)).thenReturn(carDto);
        when(carRepository.save(car)).thenReturn(car);

        CarDto savedCarDto = carService.save(carRequestDto);

        assertThat(savedCarDto).usingRecursiveComparison().isEqualTo(carDto);
        verify(carMapper, times(1)).toModel(carRequestDto);
        verify(carMapper, times(1)).toDto(car);
        verify(carRepository, times(1)).save(car);
        verifyNoMoreInteractions(carMapper, carRepository);
    }

    @Test
    @DisplayName("Find all cars with pagination - Success")
    void findAll_validPageable_shouldReturnPageOfCarDto() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Car> carPage = new PageImpl<>(List.of(car), pageable, 1);
        Page<CarDto> expected = new PageImpl<>(List.of(carDto), pageable, 1);

        when(carRepository.findAll(pageable)).thenReturn(carPage);
        when(carMapper.toDto(car)).thenReturn(carDto);

        Page<CarDto> actual = carService.findAll(pageable);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(carRepository, times(1)).findAll(pageable);
        verify(carMapper, times(1)).toDto(car);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Find car by ID - Success")
    void findById_validId_shouldReturnCarDto() {
        Long id = 1L;

        when(carRepository.findById(id)).thenReturn(Optional.of(car));
        when(carMapper.toDto(car)).thenReturn(carDto);

        CarDto actual = carService.findById(id);

        assertThat(actual).usingRecursiveComparison().isEqualTo(carDto);
        verify(carRepository, times(1)).findById(id);
        verify(carMapper, times(1)).toDto(car);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Find car by ID - Throw EntityNotFoundException")
    void findById_invalidId_shouldThrowException() {
        Long incorrectId = 100L;
        when(carRepository.findById(incorrectId)).thenReturn(Optional.empty());
        Exception exception = Assertions.assertThrows(
                EntityNotFoundException.class, () -> carService.findById(incorrectId));

        String expected = "Can't find car by id " + incorrectId;
        String actual = exception.getMessage();

        Assertions.assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Update car information - Success")
    void updateById_validIdAndRequest_shouldReturnUpdatedCarDto() {
        Long id = 1L;
        carRequestDto.setInventory(4);
        CarDto resultFromMapper = new CarDto(
                id,
                4,
                carDto.dailyFee(),
                carDto.model(),
                carDto.brand(),
                carDto.carType()
        );

        when(carRepository.findById(id)).thenReturn(Optional.of(car));
        when(carRepository.save(car)).thenReturn(car);
        when(carMapper.toDto(car)).thenReturn(resultFromMapper);

        CarDto actual = carService.updateById(id, carRequestDto);

        CarDto expected = new CarDto(
                id,
                4,
                carDto.dailyFee(),
                carDto.model(),
                carDto.brand(),
                carDto.carType()
        );
        assertThat(actual).isEqualTo(expected);

        verify(carRepository).findById(id);
        verify(carMapper).updateCar(car, carRequestDto);
        verify(carRepository).save(car);
        verify(carMapper).toDto(car);
    }

    @Test
    @DisplayName("Delete car by existing ID - Success")
    void deleteCarById_existingId_shouldDeleteCar() {
        Long id = 1L;
        when(carRepository.existsById(id)).thenReturn(true);

        carService.deleteCarById(id);

        verify(carRepository, times(1)).deleteById(id);
        verify(carRepository, times(1)).existsById(id);
        verifyNoMoreInteractions(carRepository);
    }

    @Test
    @DisplayName("Delete car by non-existing ID - Throw EntityNotFoundException")
    void deleteCarById_nonExistingId_shouldThrowException() {
        Long incorrectId = 100L;
        when(carRepository.existsById(incorrectId)).thenReturn(false);

        Exception exception = Assertions.assertThrows(
                EntityNotFoundException.class, () -> carService.deleteCarById(incorrectId));

        String expected = "Can't delete car by id " + incorrectId + ", car don't exist";
        String actual = exception.getMessage();

        Assertions.assertEquals(expected, actual);
        verify(carRepository, times(1)).existsById(incorrectId);
        verify(carRepository, never()).findById(any());
        verifyNoMoreInteractions(carRepository);
    }
}
