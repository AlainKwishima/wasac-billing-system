package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.entity.MeterType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MeterDto(
        Long id,
        String meterNumber,
        MeterType meterType,
        LocalDate installationDate,
        MeterStatus status,
        Long customerId,
        String customerName,
        LocalDateTime createdAt
) {}
