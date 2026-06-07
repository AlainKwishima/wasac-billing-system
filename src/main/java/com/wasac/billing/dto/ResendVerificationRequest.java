package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResendVerificationRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = ValidationConstants.EMAIL_MAX, message = "Email is too long")
        String email
) {}
