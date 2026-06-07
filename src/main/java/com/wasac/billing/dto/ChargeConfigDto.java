package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ChargeConfigDto(
        Long id,
        String name,
        MeterType utilityType,
        BigDecimal amount,
        BigDecimal ratePercent,
        Integer graceDays,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        Integer version,
        boolean active,
        LocalDateTime createdAt
) {}
