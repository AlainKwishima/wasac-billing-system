package com.wasac.billing.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardSummaryDto(
        String role,
        long totalCustomers,
        long activeCustomers,
        long totalMeters,
        long activeMeters,
        long pendingBills,
        long paidBills,
        long overdueBills,
        long pendingBillApprovals,
        long pendingPaymentApprovals,
        BigDecimal revenueThisMonth,
        Map<String, Long> billsByStatus,
        Map<String, Long> metersByType
) {}
