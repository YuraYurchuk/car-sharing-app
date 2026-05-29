package car.sharing.app.service.payment.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import car.sharing.app.model.Car;
import car.sharing.app.model.Payment;
import car.sharing.app.model.Rental;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FinePaymentCalculatorTest {
    private static FinePaymentCalculator calculator;
    private Car car;
    private Rental rental;

    @BeforeAll
    static void beforeAll() {
        calculator = new FinePaymentCalculator();
    }

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setDailyFee(BigDecimal.valueOf(50.00));

        rental = new Rental();
        rental.setReturnDate(LocalDateTime.of(2025, 1, 10, 12, 0));
    }

    @Test
    @DisplayName("Calculate fine for 3 overdue days")
    void calculate_ThreeOverdueDays_ReturnsCorrectFine() {
        rental.setActualReturnDate(LocalDateTime.of(2025, 1, 13, 12, 0));

        BigDecimal result = calculator.calculate(rental, car);

        assertEquals(0, BigDecimal.valueOf(300.00).compareTo(result));
    }

    @Test
    @DisplayName("Calculate fine for 1 overdue day")
    void calculate_OneOverdueDay_ReturnsCorrectFine() {
        rental.setActualReturnDate(LocalDateTime.of(2025, 1, 11, 12, 0));

        BigDecimal result = calculator.calculate(rental, car);

        assertEquals(0, BigDecimal.valueOf(100.00).compareTo(result));
    }

    @Test
    @DisplayName("Calculate fine when returned on exact due date — treated as 1 overdue day")
    void calculate_ReturnedOnDueDate_TreatsAsOneDayFine() {
        rental.setActualReturnDate(LocalDateTime.of(2025, 1, 10, 12, 0));

        BigDecimal result = calculator.calculate(rental, car);

        assertEquals(0, BigDecimal.valueOf(100.00).compareTo(result));
    }

    @Test
    @DisplayName("getType returns FINE")
    void getType_ReturnsFine() {
        assertEquals(Payment.Type.FINE, calculator.getType());
    }
}
