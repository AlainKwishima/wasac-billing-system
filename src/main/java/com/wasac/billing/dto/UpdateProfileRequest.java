package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "First name is required")
        @Size(min = ValidationConstants.NAME_MIN, max = ValidationConstants.NAME_MAX,
                message = "First name must be between 2 and 80 characters")
        @Pattern(regexp = ValidationConstants.NAME_PATTERN,
                message = "First name contains invalid characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = ValidationConstants.NAME_MIN, max = ValidationConstants.NAME_MAX,
                message = "Last name must be between 2 and 80 characters")
        @Pattern(regexp = ValidationConstants.NAME_PATTERN,
                message = "Last name contains invalid characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = ValidationConstants.EMAIL_MAX, message = "Email is too long")
        String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = "Invalid phone number")
        String phone
) {}
