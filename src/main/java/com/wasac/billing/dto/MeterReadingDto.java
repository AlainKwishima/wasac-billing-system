package com.wasac.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MeterReadingDto(
        Long id,
        Long meterId,
        String meterNumber,
        BigDecimal previousReading,
        BigDecimal currentReading,
        LocalDate readingDate,
        Integer billingMonth,
        Integer billingYear,
        Long capturedById,
        LocalDateTime createdAt
) {}
