package com.wasac.billing.dto;

import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String roleName,
        boolean emailVerified,
        boolean active,
        LocalDateTime createdAt
) {}

