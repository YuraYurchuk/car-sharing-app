package car.sharing.app.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRoleUpdateDto {
    @NotBlank(message = "role is required")
    private String role;
}
