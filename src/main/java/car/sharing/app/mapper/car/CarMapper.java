package car.sharing.app.mapper.car;

import car.sharing.app.config.MapperConfig;
import car.sharing.app.dto.car.CarDto;
import car.sharing.app.dto.car.CarRequestDto;
import car.sharing.app.model.Car;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfig.class)
public interface CarMapper {
    Car toModel(CarRequestDto requestDto);

    CarDto toDto(Car car);

    void updateCar(@MappingTarget Car car, CarRequestDto requestDto);
}
