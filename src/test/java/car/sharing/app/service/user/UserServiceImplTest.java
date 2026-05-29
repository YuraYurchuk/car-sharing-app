package car.sharing.app.service.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private Role customerRole;
    private Role managerRole;
    private UserRegistrationRequestDto registrationRequestDto;
    private UserResponseDto userResponseDto;
    private UserRoleUpdateDto roleUpdateDto;

    @BeforeEach
    void setUp() {
        customerRole = new Role();
        customerRole.setId(1L);
        customerRole.setRole(Role.RoleName.ROLE_CUSTOMER);

        managerRole = new Role();
        managerRole.setId(2L);
        managerRole.setRole(Role.RoleName.ROLE_MANAGER);

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("rawPassword");
        user.setRoles(new HashSet<>(Set.of(customerRole)));

        registrationRequestDto = new UserRegistrationRequestDto();
        registrationRequestDto.setEmail("test@example.com");
        registrationRequestDto.setPassword("newPassword");

        userResponseDto = new UserResponseDto(
                1L,
                "test@example.com",
                "FirstName",
                "LastName",
                Set.of("ROLE_CUSTOMER")
        );

        roleUpdateDto = new UserRoleUpdateDto();
        roleUpdateDto.setRole("MANAGER");
    }

    @Test
    @DisplayName("register: Success - user registered with encoded password and customer role")
    void register_ValidRequest_ReturnsUserResponseDto() throws RegistrationException {
        when(userRepository.existsByEmail(registrationRequestDto.getEmail())).thenReturn(false);
        when(userMapper.toModel(registrationRequestDto)).thenReturn(user);
        when(roleRepository.findByRole(Role.RoleName.ROLE_CUSTOMER))
                .thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode(registrationRequestDto.getPassword()))
                .thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(userResponseDto);

        UserResponseDto actual = userService.register(registrationRequestDto);

        assertNotNull(actual);
        assertEquals(userResponseDto, actual);
        verify(userRepository).save(user);
        verify(passwordEncoder).encode("newPassword");
    }

    @Test
    @DisplayName("register: Failure - email already exists")
    void register_EmailExists_ThrowsRegistrationException() {
        when(userRepository.existsByEmail(registrationRequestDto.getEmail())).thenReturn(true);

        RegistrationException ex = assertThrows(RegistrationException.class,
                () -> userService.register(registrationRequestDto));

        assertEquals("Can't register user, because user with email "
                + "test@example.com is already exist", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register: Failure - default customer role not found")
    void register_RoleNotFound_ThrowsRegistrationException() {
        when(userRepository.existsByEmail(registrationRequestDto.getEmail())).thenReturn(false);
        when(userMapper.toModel(registrationRequestDto)).thenReturn(user);
        when(roleRepository.findByRole(Role.RoleName.ROLE_CUSTOMER)).thenReturn(Optional.empty());

        RegistrationException ex = assertThrows(RegistrationException.class,
                () -> userService.register(registrationRequestDto));

        assertEquals("Can't find role ROLE_CUSTOMER", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateUserRole: Success - changes user role to manager")
    void updateUserRole_ValidIdAndRole_ReturnsUserResponseDto() {
        Long userId = 1L;
        UserResponseDto expectedDto = new UserResponseDto(
                1L,
                "test@example.com",
                "FirstName",
                "LastName",
                Set.of("ROLE_MANAGER")
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByRole(Role.RoleName.ROLE_MANAGER))
                .thenReturn(Optional.of(managerRole));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expectedDto);

        UserResponseDto actual = userService.updateUserRole(userId, roleUpdateDto);

        assertEquals(expectedDto, actual);
        verify(userRepository).findById(userId);
        verify(roleRepository).findByRole(Role.RoleName.ROLE_MANAGER);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("updateUserRole: Failure - user not found")
    void updateUserRole_UserNotFound_ThrowsEntityNotFoundException() {
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> userService.updateUserRole(userId, roleUpdateDto));

        assertEquals("Can't find user by id 1", ex.getMessage());
        verify(roleRepository, never()).findByRole(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateUserRole: Failure - role not found")
    void updateUserRole_RoleNotFound_ThrowsEntityNotFoundException() {
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByRole(Role.RoleName.ROLE_MANAGER)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> userService.updateUserRole(userId, roleUpdateDto));

        assertEquals("Can't find role MANAGER", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("getUserInfo: Success - returns authenticated user info")
    void getUserInfo_ValidUser_ReturnsUserResponseDto() {
        when(authenticationService.getAuthenticatedUser()).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(userResponseDto);

        UserResponseDto actual = userService.getUserInfo();

        assertNotNull(actual);
        assertEquals(userResponseDto, actual);
        verify(authenticationService).getAuthenticatedUser();
        verify(userMapper).toDto(user);
    }

    @Test
    @DisplayName("updateUserInfo: Success - updates user profile and encodes password")
    void updateUserInfo_ValidRequest_ReturnsUserResponseDto() {
        UserResponseDto expectedDto = new UserResponseDto(
                1L,
                "test@example.com",
                "FirstName",
                "LastName",
                Set.of("ROLE_CUSTOMER")
        );

        when(authenticationService.getAuthenticatedUser()).thenReturn(user);
        when(passwordEncoder.encode(registrationRequestDto.getPassword()))
                .thenReturn("encodedNewPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expectedDto);

        UserResponseDto actual = userService.updateUserInfo(registrationRequestDto);

        assertEquals(expectedDto, actual);
        verify(authenticationService).getAuthenticatedUser();
        verify(userMapper).updateUser(user, registrationRequestDto);
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(user);
    }
}
