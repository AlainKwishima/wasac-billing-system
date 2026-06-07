package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = ValidationConstants.NAME_MIN, max = ValidationConstants.NAME_MAX,
                message = "First name must be between 2 and 80 characters")
        @Pattern(regexp = ValidationConstants.NAME_PATTERN,
                message = "First name contains invalid characters")
        String firstName,

        @Size(min = ValidationConstants.NAME_MIN, max = ValidationConstants.NAME_MAX,
                message = "Last name must be between 2 and 80 characters")
        @Pattern(regexp = ValidationConstants.NAME_PATTERN,
                message = "Last name contains invalid characters")
        String lastName,

        @Email(message = "Invalid email format")
        @Size(max = ValidationConstants.EMAIL_MAX, message = "Email is too long")
        String email,

        @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = "Invalid phone number")
        String phone,

        @Size(min = ValidationConstants.PASSWORD_MIN, max = ValidationConstants.PASSWORD_MAX,
                message = "Password must be between 6 and 128 characters")
        String password,

        @Pattern(regexp = ValidationConstants.ROLE_PATTERN,
                message = "Role must be ADMIN, OPERATOR, FINANCE, or CUSTOMER")
        String roleName,

        Boolean emailVerified,
        Boolean active
) {}
