package com.wasac.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTariffTierRequest(
        @NotNull @DecimalMin("0.0") BigDecimal minUnits,
        BigDecimal maxUnits,
        @NotNull @DecimalMin("0.0") BigDecimal ratePerUnit
) {}
