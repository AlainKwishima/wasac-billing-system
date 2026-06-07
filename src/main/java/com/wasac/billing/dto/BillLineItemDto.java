package com.wasac.billing.dto;

import java.math.BigDecimal;

public record BillLineItemDto(String description, BigDecimal amount) {}
