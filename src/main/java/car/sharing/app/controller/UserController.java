package car.sharing.app.controller;

import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.dto.user.UserRoleUpdateDto;
import car.sharing.app.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Users Management",
        description = "Endpoints for managing user profiles and administrative role updates"
)
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Update user role",
            description = "Allows a manager to change any user's role. Access: MANAGER only."
    )
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('MANAGER')")
    public UserResponseDto updateUserRole(
            @PathVariable Long userId, @Valid @RequestBody UserRoleUpdateDto roleUpdateDto) {
        return userService.updateUserRole(userId, roleUpdateDto);
    }

    @Operation(
            summary = "Get current user profile info",
            description = "Returns the profile information of the currently authenticated user."
    )
    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public UserResponseDto getUserInfo() {
        return userService.getUserInfo();
    }

    @Operation(
            summary = "Update current user profile",
            description = "Allows the authenticated user to update their personal"
                    + " data (name, email, etc.)."
    )
    @PutMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public UserResponseDto updateUserInfo(
            @Valid @RequestBody UserRegistrationRequestDto requestDto) {
        return userService.updateUserInfo(requestDto);
    }
}
