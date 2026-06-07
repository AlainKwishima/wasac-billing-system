package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateServiceChargeRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotNull MeterType utilityType,
        @NotNull @DecimalMin("0.0") BigDecimal amount,
        @NotNull LocalDate effectiveFrom
) {}
