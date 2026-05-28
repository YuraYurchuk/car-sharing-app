package car.sharing.app.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import car.sharing.app.model.Rental;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

class RentalRepositoryTest extends AbstractRepositoryTest {

    private static final String ADD_USER = "classpath:database/add-user-data.sql";
    private static final String ADD_CAR = "classpath:database/add-car-data.sql";
    private static final String ADD_RENTAL = "classpath:database/add-rental-data.sql";
    private static final String DELETE_ALL = "classpath:database/delete-rental-test-data.sql";

    private final Pageable pageable = PageRequest.of(0, 10);

    @Autowired
    private RentalRepository rentalRepository;

    @Test
    @DisplayName("findByUserIdAndActualReturnDateIsNull: "
            + "Success - returns active rentals for specific user")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByUserIdAndActualReturnDateIsNull_ActiveRentalsExist_ReturnsPage() {
        Page<Rental> result = rentalRepository.findByUserIdAndActualReturnDateIsNull(2L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(2L, result.getContent().get(0).getId());
        assertNull(result.getContent().get(0).getActualReturnDate());
    }

    @Test
    @DisplayName("findByUserIdAndActualReturnDateIsNotNull: "
            + "Success - returns history of completed rentals for specific user")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByUserIdAndActualReturnDateIsNotNull_CompletedRentalsExist_ReturnsPage() {
        Page<Rental> result = rentalRepository
                .findByUserIdAndActualReturnDateIsNotNull(2L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(3L, result.getContent().get(0).getId());
        assertNotNull(result.getContent().get(0).getActualReturnDate());
    }

    @Test
    @DisplayName("findByUserId: Success - returns all rentals for specific user")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByUserId_RentalsExist_ReturnsPageWithAllRentals() {
        Page<Rental> result = rentalRepository.findByUserId(2L, pageable);

        assertEquals(2, result.getTotalElements());
    }

    @Test
    @DisplayName("findByActualReturnDateIsNull: "
            + "Success - returns all active rentals in the system")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByActualReturnDateIsNull_ActiveRentalsInSystem_ReturnsPage() {
        Page<Rental> result = rentalRepository.findByActualReturnDateIsNull(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(2L, result.getContent().get(0).getId());
    }

    @Test
    @DisplayName("findAllByReturnDateBeforeAndActualReturnDateIsNull: "
            + "Success - returns overdue rentals")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllByReturnDateBeforeAndActualReturnDateIsNull_OverdueRentalsExist_ReturnsList() {
        LocalDateTime checkDateTime = LocalDateTime.of(2026, 5, 25, 0, 0);
        List<Rental> result = rentalRepository
                .findAllByReturnDateBeforeAndActualReturnDateIsNull(checkDateTime);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getId());
    }

    @Test
    @DisplayName("existsByUserIdAndActualReturnDateIsNull: "
            + "Success - returns true when user has active rental")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByUserIdAndActiveRental_ReturnsTrue() {
        boolean exists = rentalRepository.existsByUserIdAndActualReturnDateIsNull(2L);

        assertTrue(exists);
    }

    @Test
    @DisplayName("existsByUserIdAndActualReturnDateIsNull: "
            + "Failure - returns false when user has no active rentals")
    @Sql(scripts = {ADD_USER, ADD_CAR, ADD_RENTAL},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_ALL, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByUserIdAndNoActiveRental_ReturnsFalse() {
        boolean exists = rentalRepository.existsByUserIdAndActualReturnDateIsNull(99L);

        assertFalse(exists);
    }
}
