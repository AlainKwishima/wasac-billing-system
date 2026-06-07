package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.PricingModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TariffPlanDto(
        Long id,
        String name,
        MeterType utilityType,
        PricingModel pricingModel,
        BigDecimal flatRate,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        Integer version,
        boolean active,
        List<TariffTierDto> tiers,
        LocalDateTime createdAt
) {}
