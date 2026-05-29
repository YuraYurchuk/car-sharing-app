package car.sharing.app.service.user;

import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.dto.user.UserRoleUpdateDto;
import car.sharing.app.exception.EntityNotFoundException;
import car.sharing.app.exception.RegistrationException;
import car.sharing.app.mapper.user.UserMapper;
import car.sharing.app.model.Role;
import car.sharing.app.model.User;
import car.sharing.app.repository.RoleRepository;
import car.sharing.app.repository.UserRepository;
import car.sharing.app.security.AuthenticationService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationService authenticationService;

    @Override
    public UserResponseDto register(UserRegistrationRequestDto requestDto)
            throws RegistrationException {
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new RegistrationException("Can't register user, because user with email "
                    + requestDto.getEmail() + " is already exist");
        }
        User user = userMapper.toModel(requestDto);
        Role role = roleRepository.findByRole(Role.RoleName.ROLE_CUSTOMER).orElseThrow(()
                -> new RegistrationException("Can't find role " + Role.RoleName.ROLE_CUSTOMER));
        user.setRoles(Set.of(role));
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserResponseDto updateUserRole(Long userId, UserRoleUpdateDto roleUpdateDto) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new EntityNotFoundException("Can't find user by id " + userId));
        Role newRole = roleRepository.findByRole(Role.RoleName.valueOf(
                "ROLE_" + roleUpdateDto.getRole())).orElseThrow(
                    () -> new EntityNotFoundException("Can't find role " + roleUpdateDto.getRole())
        );
        user.getRoles().clear();
        user.getRoles().add(newRole);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserResponseDto getUserInfo() {
        User user = authenticationService.getAuthenticatedUser();
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto updateUserInfo(UserRegistrationRequestDto requestDto) {
        User user = authenticationService.getAuthenticatedUser();
        userMapper.updateUser(user, requestDto);
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        return userMapper.toDto(userRepository.save(user));
    }
}
