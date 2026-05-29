package car.sharing.app.dto.payment;

import car.sharing.app.model.Payment;
import lombok.Data;

@Data
public class PaymentRequestDto {
    private Long rentalId;
    private Payment.Type type;
}
