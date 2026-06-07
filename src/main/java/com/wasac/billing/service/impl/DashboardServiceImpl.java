package com.wasac.billing.service.impl;

import com.wasac.billing.dto.DashboardSummaryDto;
import com.wasac.billing.entity.ApprovalStatus;
import com.wasac.billing.entity.BillStatus;
import com.wasac.billing.entity.CustomerStatus;
import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.User;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.MeterRepository;
import com.wasac.billing.repository.PaymentRepository;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CurrentUserService currentUserService;
    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;
    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        User current = currentUserService.getCurrentUser();
        String role = current.getRole().getName();

        LocalDate now = LocalDate.now();
        BigDecimal revenue = billRepository.sumAmountPaidForPeriod(now.getYear(), now.getMonthValue());

        Map<String, Long> billsByStatus = new HashMap<>();
        for (BillStatus status : BillStatus.values()) {
            billsByStatus.put(status.name(), billRepository.countByStatus(status));
        }

        Map<String, Long> metersByType = new HashMap<>();
        metersByType.put("WATER", meterRepository.countByMeterTypeAndStatus(MeterType.WATER, MeterStatus.ACTIVE));
        metersByType.put("ELECTRICITY", meterRepository.countByMeterTypeAndStatus(MeterType.ELECTRICITY, MeterStatus.ACTIVE));

        return new DashboardSummaryDto(
                role,
                customerRepository.count(),
                customerRepository.countByStatus(CustomerStatus.ACTIVE),
                meterRepository.count(),
                meterRepository.countByStatus(MeterStatus.ACTIVE),
                billRepository.countByStatus(BillStatus.PENDING),
                billRepository.countByStatus(BillStatus.PAID),
                billRepository.countByStatus(BillStatus.OVERDUE),
                billRepository.countByApprovalStatus(ApprovalStatus.PENDING_APPROVAL),
                paymentRepository.countByApprovalStatus(ApprovalStatus.PENDING_APPROVAL),
                revenue,
                billsByStatus,
                metersByType
        );
    }
}
