package car.sharing.app.service.user;

import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.dto.user.UserRoleUpdateDto;
import car.sharing.app.exception.EntityNotFoundException;
import car.sharing.app.exception.RegistrationException;

public interface UserService {
    UserResponseDto register(UserRegistrationRequestDto requestDto) throws RegistrationException;

    UserResponseDto updateUserRole(Long userId, UserRoleUpdateDto roleUpdateDto)
            throws EntityNotFoundException;

    UserResponseDto getUserInfo();

    UserResponseDto updateUserInfo(UserRegistrationRequestDto requestDto);
}
