package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyEmailRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = ValidationConstants.EMAIL_MAX, message = "Email is too long")
        String email,

        @NotBlank(message = "Verification code is required")
        @Size(min = ValidationConstants.VERIFICATION_CODE_MIN,
                max = ValidationConstants.VERIFICATION_CODE_MAX,
                message = "Verification code must be 4–10 digits")
        @Pattern(regexp = ValidationConstants.VERIFICATION_CODE_PATTERN,
                message = "Verification code must contain digits only")
        String code
) {}
