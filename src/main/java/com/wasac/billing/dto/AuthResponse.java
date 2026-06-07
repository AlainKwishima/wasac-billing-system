package com.wasac.billing.dto;

public record AuthResponse(
        String token,
        UserDto user
) {}
