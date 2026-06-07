package com.wasac.billing.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GenerateBillRequest(
        @NotNull Long meterId,
        @NotNull @Min(1) @Max(12) Integer billingMonth,
        @NotNull @Min(2000) Integer billingYear,
        @Min(1) @Max(31) Integer dueInDays
) {}
