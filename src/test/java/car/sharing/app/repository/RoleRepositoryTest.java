package car.sharing.app.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import car.sharing.app.model.Role;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class RoleRepositoryTest extends AbstractRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("findByRole: Success - returns role when it exists in the database")
    void findByRole_ExistingRole_ReturnsOptionalWithRole() {
        Optional<Role> result = roleRepository.findByRole(Role.RoleName.ROLE_MANAGER);

        assertTrue(result.isPresent());
        assertEquals(Role.RoleName.ROLE_MANAGER, result.get().getRole());
    }

    @Test
    @DisplayName("findByRole: Success - returns customer role when it exists in the database")
    void findByRole_ExistingCustomerRole_ReturnsOptionalWithRole() {
        Optional<Role> result = roleRepository.findByRole(Role.RoleName.ROLE_CUSTOMER);

        assertTrue(result.isPresent());
        assertEquals(Role.RoleName.ROLE_CUSTOMER, result.get().getRole());
    }
}
