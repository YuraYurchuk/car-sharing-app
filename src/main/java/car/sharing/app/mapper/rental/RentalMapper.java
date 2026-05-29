package car.sharing.app.mapper.rental;

import car.sharing.app.config.MapperConfig;
import car.sharing.app.dto.rental.RentalDto;
import car.sharing.app.dto.rental.RentalRequestDto;
import car.sharing.app.model.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface RentalMapper {
    RentalDto toDto(Rental rental);

    @Mapping(target = "rentalDate", ignore = true)
    @Mapping(target = "actualReturnDate", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Rental toModel(RentalRequestDto requestDto);

}
