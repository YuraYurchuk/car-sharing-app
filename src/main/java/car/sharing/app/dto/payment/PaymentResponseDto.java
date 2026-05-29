package car.sharing.app.dto.payment;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PaymentResponseDto {
    private String paymentUrl;
    private String sessionId;
    private BigDecimal amount;
}
