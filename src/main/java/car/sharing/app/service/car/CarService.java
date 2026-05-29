package car.sharing.app.service.car;

import car.sharing.app.dto.car.CarDto;
import car.sharing.app.dto.car.CarRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarService {
    CarDto save(CarRequestDto requestDto);

    Page<CarDto> findAll(Pageable pageable);

    CarDto findById(Long id);

    CarDto updateById(Long id, CarRequestDto requestDto);

    void deleteCarById(Long id);
}
