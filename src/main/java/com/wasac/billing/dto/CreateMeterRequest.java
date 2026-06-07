package com.wasac.billing.dto;

import com.wasac.billing.entity.MeterType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateMeterRequest(
        @NotBlank @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Z0-9][A-Z0-9_-]{2,49}$", message = "Invalid meter number format")
        String meterNumber,

        @NotNull MeterType meterType,

        @NotNull LocalDate installationDate
) {}
