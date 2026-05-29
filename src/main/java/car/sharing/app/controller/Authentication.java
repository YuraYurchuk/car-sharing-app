package car.sharing.app.controller;

import car.sharing.app.dto.user.UserLoginRequestDto;
import car.sharing.app.dto.user.UserLoginResponseDto;
import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.exception.RegistrationException;
import car.sharing.app.security.AuthenticationService;
import car.sharing.app.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "authentication", description = "Operation related to register and login users")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class Authentication {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    @Operation(
            summary = "register new users",
            description = "Creates and saves a new user in the database"
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/registration")
    public UserResponseDto register(@RequestBody @Valid UserRegistrationRequestDto requestDto)
            throws RegistrationException {
        return userService.register(requestDto);
    }

    @Operation(
            summary = "Login for registered users",
            description = "Authenticates a user by verifying email and password. "
                    + "Returns a JWT token if credentials are valid."
    )
    @PostMapping("/login")
    public UserLoginResponseDto login(@RequestBody @Valid UserLoginRequestDto request) {
        return authenticationService.authenticate(request);
    }
}
