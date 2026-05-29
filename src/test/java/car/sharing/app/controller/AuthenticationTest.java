package car.sharing.app.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import car.sharing.app.dto.user.UserLoginRequestDto;
import car.sharing.app.dto.user.UserRegistrationRequestDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

class AuthenticationTest extends AbstractControllerTest {

    private static final String DELETE_USER = "classpath:database/delete-user-from-auth.sql";

    @Test
    @DisplayName("register: Success - registers a new user")
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void register_ValidRequestDto_ReturnsCreatedUser() throws Exception {
        UserRegistrationRequestDto requestDto = new UserRegistrationRequestDto();
        requestDto.setEmail("new.user@example.com");
        requestDto.setFirstName("Bob");
        requestDto.setLastName("Marley");
        requestDto.setPassword("securePassword123");
        requestDto.setRepeatPassword("securePassword123");

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/auth/registration")
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new.user@example.com"))
                .andExpect(jsonPath("$.firstName").value("Bob"))
                .andExpect(jsonPath("$.lastName").value("Marley"));
    }

    @Test
    @DisplayName("login: Success - authenticates user and returns JWT token")
    @Sql(scripts = DELETE_USER, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void login_ValidCredentials_ReturnsLoginResponseDtoWithToken() throws Exception {
        UserRegistrationRequestDto registrationRequest = new UserRegistrationRequestDto();
        registrationRequest.setEmail("login.user@example.com");
        registrationRequest.setFirstName("Alice");
        registrationRequest.setLastName("Smith");
        registrationRequest.setPassword("password123");
        registrationRequest.setRepeatPassword("password123");

        mockMvc.perform(post("/auth/registration")
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(registrationRequest))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        UserLoginRequestDto loginRequest = new UserLoginRequestDto();
        loginRequest.setEmail("login.user@example.com");
        loginRequest.setPassword("password123");

        String jsonRequest = objectMapper.writeValueAsString(loginRequest);

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}
