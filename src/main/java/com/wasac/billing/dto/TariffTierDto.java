package com.wasac.billing.dto;

import java.math.BigDecimal;

public record TariffTierDto(
        Long id,
        BigDecimal minUnits,
        BigDecimal maxUnits,
        BigDecimal ratePerUnit
) {}
