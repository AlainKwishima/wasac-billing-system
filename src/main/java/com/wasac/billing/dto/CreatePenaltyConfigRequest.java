package com.wasac.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePenaltyConfigRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotNull @Min(0) Integer graceDays,
        @NotNull @DecimalMin("0.0") BigDecimal ratePercent,
        @NotNull LocalDate effectiveFrom
) {}
