package com.wasac.billing.mapper;

import com.wasac.billing.dto.RoleDto;
import com.wasac.billing.entity.Role;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleDto toDto(Role role);
}
