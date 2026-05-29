package car.sharing.app.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import car.sharing.app.model.Role;
import car.sharing.app.model.User;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

class UserRepositoryTest extends AbstractRepositoryTest {

    private static final String ADD_USER = "classpath:database/add-user-repository-test-data.sql";
    private static final String DELETE_USER =
            "classpath:database/delete-user-repository-test-data.sql";

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("existsByEmail: Success - returns true when email exists")
    @Sql(scripts = ADD_USER, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByEmail_ExistingEmail_ReturnsTrue() {
        boolean exists = userRepository.existsByEmail("john.doe@example.com");

        assertTrue(exists);
    }

    @Test
    @DisplayName("existsByEmail: Failure - returns false when email does not exist")
    @Sql(scripts = ADD_USER, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByEmail_NonExistingEmail_ReturnsFalse() {
        boolean exists = userRepository.existsByEmail("non.existent@example.com");

        assertFalse(exists);
    }

    @Test
    @DisplayName("findByEmail: Success - returns user with fetched roles")
    @Sql(scripts = ADD_USER, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByEmail_ExistingEmail_ReturnsOptionalWithUserAndRoles() {
        Optional<User> result = userRepository.findByEmail("john.doe@example.com");

        assertTrue(result.isPresent());
        assertEquals(2L, result.get().getId());
        assertEquals("John", result.get().getFirstName());
        boolean hasCustomerRole = result.get().getRoles().stream()
                .anyMatch(role -> role.getRole() == Role.RoleName.ROLE_CUSTOMER);

        assertTrue(hasCustomerRole);
    }

    @Test
    @DisplayName("findByEmail: Failure - returns empty optional when email does not exist")
    @Sql(scripts = ADD_USER, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByEmail_NonExistingEmail_ReturnsEmptyOptional() {
        Optional<User> result = userRepository.findByEmail("non.existent@example.com");

        assertTrue(result.isEmpty());
    }
}
