package car.sharing.app.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import car.sharing.app.model.Payment;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

class PaymentRepositoryTest extends AbstractRepositoryTest {

    private static final String ADD_USER = "classpath:database/add-user-data.sql";
    private static final String ADD_CAR = "classpath:database/add-car-data.sql";
    private static final String ADD_PAYMENT = "classpath:database/add-payment-data.sql";
    private static final String DELETE_ALL = "classpath:database/delete-all-table.sql";
    private final Pageable pageable = PageRequest.of(0, 10);
    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    @DisplayName("findAllByUserId: Success - returns page of payments for specific user")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_PAYMENT},
             executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllByUserId_ExistingUserId_ReturnsPageOfPayments() {
        Page<Payment> result = paymentRepository.findAllByUserId(2L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("sess_12345", result.getContent().get(0).getSessionId());
    }

    @Test
    @DisplayName("findAllByUserId: Empty - returns empty page for user without payments")
    void findAllByUserId_NonExistingUserId_ReturnsEmptyPage() {
        Page<Payment> result = paymentRepository.findAllByUserId(99L, pageable);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("existsByRentalIdAndTypeAndStatus: Success - returns true when payment exists")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_PAYMENT},
             executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByRentalIdAndTypeAndStatus_MatchingParameters_ReturnsTrue() {
        boolean exists = paymentRepository.existsByRentalIdAndTypeAndStatus(
                2L, Payment.Type.PAYMENT, Payment.Status.PENDING
        );

        assertTrue(exists);
    }

    @Test
    @DisplayName("existsByRentalIdAndTypeAndStatus: Failure - returns false when status mismatch")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_PAYMENT},
             executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByRentalIdAndTypeAndStatus_NonMatchingStatus_ReturnsFalse() {
        boolean exists = paymentRepository.existsByRentalIdAndTypeAndStatus(
                2L, Payment.Type.PAYMENT, Payment.Status.PAID
        );

        assertFalse(exists);
    }

    @Test
    @DisplayName("findBySessionId: Success - returns optional with payment")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_PAYMENT},
             executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findBySessionId_ExistingSessionId_ReturnsPayment() {
        Optional<Payment> result = paymentRepository.findBySessionId("sess_12345");

        assertTrue(result.isPresent());
        assertEquals(2L, result.get().getRentalId());
    }

    @Test
    @DisplayName("findBySessionId: Failure - returns empty optional")
    void findBySessionId_NonExistingSessionId_ReturnsEmptyOptional() {
        Optional<Payment> result = paymentRepository.findBySessionId("non_existing");

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("findAllByStatus: Success - returns list of payments with matching status")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_PAYMENT},
             executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllByStatus_ExistingStatus_ReturnsMatchingPayments() {
        List<Payment> result = paymentRepository.findAllByStatus(Payment.Status.PENDING);

        assertEquals(1, result.size());
        assertEquals(Payment.Status.PENDING, result.get(0).getStatus());
    }
}
