package car.sharing.app.mapper.payment;

import car.sharing.app.config.MapperConfig;
import car.sharing.app.dto.payment.PaymentDto;
import car.sharing.app.model.Payment;
import org.mapstruct.Mapper;

@Mapper(config = MapperConfig.class)
public interface PaymentMapper {
    PaymentDto toDto(Payment payment);
}
