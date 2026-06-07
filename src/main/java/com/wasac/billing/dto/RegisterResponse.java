package com.wasac.billing.dto;

public record RegisterResponse(
        String email,
        String message,
        boolean requiresVerification
) {}
