package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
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

        @NotBlank(message = "National ID is required")
        @Pattern(regexp = "^[0-9]{16}$", message = "National ID must be 16 digits")
        String nationalId,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = "Invalid phone number")
        String phone,

        @NotBlank(message = "Address is required")
        @Size(min = 5, max = 500, message = "Address must be between 5 and 500 characters")
        String address,

        @NotBlank(message = "Password is required")
        @Size(min = ValidationConstants.PASSWORD_MIN, max = ValidationConstants.PASSWORD_MAX,
                message = "Password must be between 6 and 128 characters")
        String password
) {}
