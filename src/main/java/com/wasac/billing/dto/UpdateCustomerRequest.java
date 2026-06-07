package com.wasac.billing.dto;

import com.wasac.billing.validation.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(
        @NotBlank @Size(min = 2, max = 120) String fullName,
        @NotBlank @Email @Size(max = ValidationConstants.EMAIL_MAX) String email,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$") String phone,
        @NotBlank @Size(min = 5, max = 500) String address
) {}
