package com.wasac.billing.service.impl;

import com.wasac.billing.dto.BillDto;
import com.wasac.billing.dto.GenerateBillRequest;
import com.wasac.billing.entity.*;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.*;
import com.wasac.billing.security.CurrentCustomerService;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.BillingService;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.util.BillingMapper;
import com.wasac.billing.util.TariffCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final BillRepository billRepository;
    private final MeterRepository meterRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final TariffPlanRepository tariffPlanRepository;
    private final ServiceChargeConfigRepository serviceChargeConfigRepository;
    private final TaxConfigRepository taxConfigRepository;
    private final PenaltyConfigRepository penaltyConfigRepository;
    private final CurrentCustomerService currentCustomerService;
    private final CurrentUserService currentUserService;
    private final EmailService emailService;

    @Override
    @Transactional
    public BillDto generateBill(GenerateBillRequest request) {
        Meter meter = meterRepository.findById(request.meterId())
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found"));

        Customer customer = meter.getCustomer();
        if (customer.getStatus() == CustomerStatus.INACTIVE) {
            throw new AppValidationException("Inactive customers cannot receive bills");
        }
        if (meter.getStatus() != MeterStatus.ACTIVE) {
            throw new AppValidationException("Bills can only be generated for active meters");
        }
        if (billRepository.existsByMeterIdAndBillingYearAndBillingMonth(
                request.meterId(), request.billingYear(), request.billingMonth())) {
            throw new AppValidationException("A bill already exists for this meter and billing period");
        }

        MeterReading reading = meterReadingRepository
                .findByMeterIdAndBillingYearAndBillingMonth(request.meterId(), request.billingYear(), request.billingMonth())
                .orElseThrow(() -> new AppValidationException("No meter reading found for the billing period"));

        LocalDate periodDate = LocalDate.of(request.billingYear(), request.billingMonth(), 1);
        TariffPlan tariff = tariffPlanRepository.findActiveForPeriod(meter.getMeterType(), periodDate).stream()
                .findFirst()
                .orElseThrow(() -> new AppValidationException("No active tariff configured for this utility type and period"));

        BigDecimal consumption = reading.getCurrentReading().subtract(reading.getPreviousReading());
        BigDecimal consumptionCharge = TariffCalculator.calculateConsumptionCharge(tariff, consumption);

        BigDecimal serviceCharge = serviceChargeConfigRepository
                .findActiveForPeriod(meter.getMeterType(), periodDate).stream()
                .findFirst()
                .map(ServiceChargeConfig::getAmount)
                .orElse(BigDecimal.ZERO);

        BigDecimal penalty = calculatePenalty(customer, periodDate);

        BigDecimal subtotal = consumptionCharge.add(serviceCharge).add(penalty);
        BigDecimal taxAmount = taxConfigRepository.findActiveForPeriod(periodDate).stream()
                .findFirst()
                .map(tax -> subtotal.multiply(tax.getRatePercent())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);

        BigDecimal total = subtotal.add(taxAmount);
        int dueDays = request.dueInDays() != null ? request.dueInDays() : 15;

        Bill bill = Bill.builder()
                .customer(customer)
                .meter(meter)
                .billingMonth(request.billingMonth())
                .billingYear(request.billingYear())
                .consumption(consumption)
                .subtotal(subtotal)
                .taxAmount(taxAmount)
                .penaltyAmount(penalty)
                .totalAmount(total)
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(total)
                .status(BillStatus.PENDING)
                .approvalStatus(ApprovalStatus.PENDING_APPROVAL)
                .tariffPlan(tariff)
                .dueDate(periodDate.plusDays(dueDays))
                .build();

        bill.getLineItems().add(lineItem(bill, "Consumption charge", consumptionCharge));
        if (serviceCharge.compareTo(BigDecimal.ZERO) > 0) {
            bill.getLineItems().add(lineItem(bill, "Fixed service charge", serviceCharge));
        }
        if (penalty.compareTo(BigDecimal.ZERO) > 0) {
            bill.getLineItems().add(lineItem(bill, "Late payment penalty", penalty));
        }
        if (taxAmount.compareTo(BigDecimal.ZERO) > 0) {
            bill.getLineItems().add(lineItem(bill, "VAT / tax", taxAmount));
        }

        return BillingMapper.toBillDto(billRepository.save(bill));
    }

    @Override
    @Transactional
    public BillDto approveBill(Long id) {
        Bill bill = findBill(id);
        if (bill.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new AppValidationException("Only bills pending finance approval can be approved");
        }
        User approver = currentUserService.getCurrentUser();
        bill.setApprovalStatus(ApprovalStatus.APPROVED);
        bill.setApprovedBy(approver);
        bill.setApprovedAt(LocalDateTime.now());
        bill.setRejectionReason(null);
        Bill saved = billRepository.save(bill);

        // notify the customer by email now that the bill is finance-approved
        Customer customer = saved.getCustomer();
        if (customer.getEmail() != null) {
            String billPeriod = LocalDate.of(saved.getBillingYear(), saved.getBillingMonth(), 1)
                    .format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
            emailService.sendBillGeneratedEmail(
                    customer.getEmail(),
                    customer.getFullName(),
                    billPeriod,
                    saved.getTotalAmount(),
                    saved.getDueDate()
            );
        }

        return BillingMapper.toBillDto(saved);
    }

    @Override
    @Transactional
    public BillDto rejectBill(Long id, String reason) {
        Bill bill = findBill(id);
        if (bill.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new AppValidationException("Only bills pending finance approval can be rejected");
        }
        bill.setApprovalStatus(ApprovalStatus.REJECTED);
        bill.setApprovedBy(currentUserService.getCurrentUser());
        bill.setApprovedAt(LocalDateTime.now());
        bill.setRejectionReason(reason != null ? reason.trim() : null);
        return BillingMapper.toBillDto(billRepository.save(bill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillDto> getPendingApproval() {
        return billRepository.findByApprovalStatusOrderByGeneratedAtDesc(ApprovalStatus.PENDING_APPROVAL)
                .stream().map(BillingMapper::toBillDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BillDto getById(Long id) {
        Bill bill = findBill(id);
        if (currentCustomerService.isCustomerRole()
                && bill.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new ResourceNotFoundException("Bill not found");
        }
        return BillingMapper.toBillDto(bill);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillDto> getAll() {
        return billRepository.findAll().stream().map(BillingMapper::toBillDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillDto> getMyBills() {
        Long customerId = currentCustomerService.getCurrentCustomer().getId();
        return billRepository
                .findByCustomerIdAndApprovalStatusOrderByBillingYearDescBillingMonthDesc(
                        customerId, ApprovalStatus.APPROVED)
                .stream().map(BillingMapper::toBillDto).toList();
    }

    private Bill findBill(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found"));
    }

    private BillLineItem lineItem(Bill bill, String description, BigDecimal amount) {
        return BillLineItem.builder().bill(bill).description(description).amount(amount).build();
    }

    private BigDecimal calculatePenalty(Customer customer, LocalDate periodDate) {
        List<Bill> overdue = billRepository.findOverdueByCustomerId(customer.getId());
        if (overdue.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return penaltyConfigRepository.findActiveForPeriod(periodDate).stream()
                .findFirst()
                .map(penalty -> {
                    BigDecimal overdueTotal = overdue.stream()
                            .map(Bill::getOutstandingBalance)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return overdueTotal.multiply(penalty.getRatePercent())
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                })
                .orElse(BigDecimal.ZERO);
    }
}
