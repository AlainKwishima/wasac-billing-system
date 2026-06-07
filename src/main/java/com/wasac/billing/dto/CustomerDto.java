package com.wasac.billing.dto;

import com.wasac.billing.entity.CustomerStatus;

import java.time.LocalDateTime;

public record CustomerDto(
        Long id,
        String fullName,
        String nationalId,
        String email,
        String phone,
        String address,
        CustomerStatus status,
        Long portalUserId,
        LocalDateTime createdAt
) {}
