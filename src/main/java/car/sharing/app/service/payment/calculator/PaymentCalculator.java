package car.sharing.app.service.payment.calculator;

import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import java.math.BigDecimal;

public interface PaymentCalculator {
    BigDecimal calculate(Rental rental, Car car);

    Payment.Type getType();
}
