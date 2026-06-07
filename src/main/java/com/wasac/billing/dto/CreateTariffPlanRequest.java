package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.PricingModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateTariffPlanRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotNull MeterType utilityType,
        @NotNull PricingModel pricingModel,
        BigDecimal flatRate,
        @NotNull LocalDate effectiveFrom,
        @Valid List<CreateTariffTierRequest> tiers
) {}
