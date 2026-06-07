package com.wasac.billing.dto;

import com.wasac.billing.entity.ApprovalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        Long id,
        Long billId,
        BigDecimal amount,
        LocalDateTime paymentDate,
        String paymentMethod,
        String reference,
        Long recordedById,
        ApprovalStatus approvalStatus,
        Long approvedById,
        LocalDateTime approvedAt,
        String rejectionReason
) {}
