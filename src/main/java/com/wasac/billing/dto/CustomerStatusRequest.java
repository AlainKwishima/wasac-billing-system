package com.wasac.billing.dto;

import com.wasac.billing.entity.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record CustomerStatusRequest(@NotNull CustomerStatus status) {}
