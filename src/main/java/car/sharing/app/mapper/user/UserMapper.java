package car.sharing.app.mapper.user;

import car.sharing.app.config.MapperConfig;
import car.sharing.app.dto.user.UserRegistrationRequestDto;
import car.sharing.app.dto.user.UserResponseDto;
import car.sharing.app.model.Role;
import car.sharing.app.model.User;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(config = MapperConfig.class)
public interface UserMapper {
    User toModel(UserRegistrationRequestDto requestDto);

    @Mapping(target = "roleName", source = "roles", qualifiedByName = "rolesToNames")
    UserResponseDto toDto(User user);

    void updateUser(@MappingTarget User user, UserRegistrationRequestDto requestDto);

    @Named("rolesToNames")
    default Set<String> rolesToNames(Set<Role> roles) {
        return roles.stream()
                .map(role -> role.getRole().name())
                .collect(Collectors.toSet());
    }
}
