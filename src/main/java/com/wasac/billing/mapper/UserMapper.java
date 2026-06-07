package com.wasac.billing.mapper;

import com.wasac.billing.dto.UserDto;
import com.wasac.billing.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "role.name", target = "roleName")
    UserDto toDto(User user);
}
