package com.wasac.billing.dto;

import com.wasac.billing.entity.ApprovalStatus;
import com.wasac.billing.entity.BillStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BillDto(
        Long id,
        Long customerId,
        String customerName,
        Long meterId,
        String meterNumber,
        Integer billingMonth,
        Integer billingYear,
        BigDecimal consumption,
        BigDecimal subtotal,
        BigDecimal taxAmount,
        BigDecimal penaltyAmount,
        BigDecimal totalAmount,
        BigDecimal amountPaid,
        BigDecimal outstandingBalance,
        BillStatus status,
        ApprovalStatus approvalStatus,
        Long approvedById,
        LocalDateTime approvedAt,
        String rejectionReason,
        LocalDate dueDate,
        LocalDateTime generatedAt,
        List<BillLineItemDto> lineItems
) {}
