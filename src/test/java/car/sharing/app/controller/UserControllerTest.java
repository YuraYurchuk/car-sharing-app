package car.sharing.app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.dto.user.UserRoleUpdateDto;
import car.sharing.app.service.user.UserService;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

public class UserControllerTest extends AbstractControllerTest {

    @MockitoBean
    private UserService userService;

    @Test
    @DisplayName("updateUserRole: Success - Manager updates user role")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void updateUserRole_AsManager_ReturnsUpdatedUser() throws Exception {
        Long targetUserId = 3L;

        UserRoleUpdateDto roleUpdateDto = new UserRoleUpdateDto();
        roleUpdateDto.setRole("MANAGER");

        UserResponseDto responseDto = new UserResponseDto(
                targetUserId,
                "user@example.com",
                "John",
                "Doe",
                Set.of("MANAGER")
        );

        when(userService.updateUserRole(eq(targetUserId), any(UserRoleUpdateDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(put("/users/{userId}/role", targetUserId)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(roleUpdateDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(targetUserId))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.roleName").isArray())
                .andExpect(jsonPath("$.roleName[0]").value("MANAGER"));
    }

    @Test
    @DisplayName("getUserInfo: Success - Customer retrieves their own profile")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void getUserInfo_AsCustomer_ReturnsUserProfile() throws Exception {
        UserResponseDto responseDto = new UserResponseDto(
                1L,
                "customer@example.com",
                "Alice",
                "Smith",
                Set.of("CUSTOMER")
        );

        when(userService.getUserInfo()).thenReturn(responseDto);

        mockMvc.perform(get("/users/me")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("customer@example.com"))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.roleName").isArray())
                .andExpect(jsonPath("$.roleName[0]").value("CUSTOMER"));
    }

    @Test
    @DisplayName("updateUserInfo: Success - Customer updates their profile")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void updateUserInfo_AsCustomer_ReturnsUpdatedProfile() throws Exception {
        UserRegistrationRequestDto requestDto = new UserRegistrationRequestDto();
        requestDto.setEmail("newemail@example.com");
        requestDto.setFirstName("Jane");
        requestDto.setLastName("Doe");
        requestDto.setPassword("password123");
        requestDto.setRepeatPassword("password123");

        UserResponseDto responseDto = new UserResponseDto(
                1L,
                "newemail@example.com",
                "Jane",
                "Doe",
                Set.of("CUSTOMER")
        );

        when(userService.updateUserInfo(any(UserRegistrationRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(put("/users/me")
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("newemail@example.com"))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.roleName").isArray())
                .andExpect(jsonPath("$.roleName[0]").value("CUSTOMER"));
    }
}
