package com.wasac.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMeterReadingRequest(
        @NotNull Long meterId,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal previousReading,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal currentReading,
        @NotNull LocalDate readingDate,
        @NotNull @Min(1) @Max(12) Integer billingMonth,
        @NotNull @Min(2000) Integer billingYear
) {}
