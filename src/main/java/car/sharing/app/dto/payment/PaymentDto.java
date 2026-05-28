package car.sharing.app.dto.payment;

import car.sharing.app.model.Payment;
import java.math.BigDecimal;
import java.net.URL;

public record PaymentDto(
        Long id,
        Payment.Status status,
        Payment.Type type,
        Long rentalId,
        URL sessionUrl,
        String sessionId,
        BigDecimal amountToPay
) {
}
