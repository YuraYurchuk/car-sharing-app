package car.sharing.app.service.payment.calculator;

import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class RegularPaymentCalculator implements PaymentCalculator {
    @Override
    public BigDecimal calculate(Rental rental, Car car) {
        long rentalDays = ChronoUnit.DAYS.between(rental.getRentalDate(), rental.getReturnDate());
        long daysToPay = Math.max(1, rentalDays);
        return car.getDailyFee().multiply(BigDecimal.valueOf(daysToPay));
    }

    @Override
    public Payment.Type getType() {
        return Payment.Type.PAYMENT;
    }
}
