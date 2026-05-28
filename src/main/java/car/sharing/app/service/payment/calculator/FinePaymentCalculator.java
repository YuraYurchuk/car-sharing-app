package car.sharing.app.service.payment.calculator;

import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class FinePaymentCalculator implements PaymentCalculator {
    private static final BigDecimal FINE_MULTIPLIER = BigDecimal.valueOf(2.0);

    @Override
    public BigDecimal calculate(Rental rental, Car car) {
        long overdueDays = ChronoUnit.DAYS.between(
                rental.getReturnDate(), rental.getActualReturnDate()
        );
        long daysToPay = Math.max(1, overdueDays);
        return car.getDailyFee()
                .multiply(FINE_MULTIPLIER)
                .multiply(BigDecimal.valueOf(daysToPay));
    }

    @Override
    public Payment.Type getType() {
        return Payment.Type.FINE;
    }
}
