package car.sharing.app.service.payment.calculator;

import static org.assertj.core.api.Assertions.assertThat;

import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RegularPaymentCalculatorTest {

    private static RegularPaymentCalculator calculator;
    private Car car;
    private Rental rental;

    @BeforeAll
    static void beforeAll() {
        calculator = new RegularPaymentCalculator();
    }

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setDailyFee(BigDecimal.valueOf(50.00));

        rental = new Rental();
        rental.setRentalDate(LocalDateTime.of(2026, 5, 1, 12, 0));
    }

    @Test
    @DisplayName("Calculate payment for 3 days rental - Success")
    void calculate_threeDaysRental_shouldReturnCorrectAmount() {
        rental.setReturnDate(LocalDateTime.of(2026, 5, 4, 12, 0));
        BigDecimal expected = BigDecimal.valueOf(150.0);
        BigDecimal actual = calculator.calculate(rental, car);
        Assertions.assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Calculate payment for same day rental - Should count as 1 day")
    void calculate_sameDayRental_shouldReturnAmountForOneDay() {
        car.setDailyFee(BigDecimal.valueOf(75.0));
        rental.setReturnDate(LocalDateTime.of(2026, 5, 1, 12, 0));
        BigDecimal expected = BigDecimal.valueOf(75.0);
        BigDecimal actual = calculator.calculate(rental, car);
        Assertions.assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Verify calculator type - Should return REGULAR")
    void getType_shouldReturnPaymentType() {
        assertThat(calculator.getType()).isEqualTo(Payment.Type.PAYMENT);
    }
}
