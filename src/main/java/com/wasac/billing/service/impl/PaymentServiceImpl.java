package com.wasac.billing.service.impl;

import com.wasac.billing.dto.CreatePaymentRequest;
import com.wasac.billing.dto.PaymentDto;
import com.wasac.billing.entity.*;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.PaymentRepository;
import com.wasac.billing.security.CurrentCustomerService;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.service.PaymentService;
import com.wasac.billing.util.BillingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final CurrentUserService currentUserService;
    private final CurrentCustomerService currentCustomerService;
    private final EmailService emailService;

    @Override
    @Transactional
    public PaymentDto recordPayment(Long billId, CreatePaymentRequest request) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found"));

        if (bill.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new AppValidationException("Payments can only be recorded against finance-approved bills");
        }
        if (bill.getStatus() == BillStatus.PAID) {
            throw new AppValidationException("Bill is already fully paid");
        }

        BigDecimal pendingTotal = paymentRepository.sumPendingApprovalAmountByBillId(billId);
        BigDecimal totalAfterPayment = pendingTotal.add(request.amount());
        if (totalAfterPayment.compareTo(bill.getOutstandingBalance()) > 0) {
            throw new AppValidationException("Payment amount exceeds outstanding balance (including pending approvals)");
        }

        Payment payment = Payment.builder()
                .bill(bill)
                .amount(request.amount())
                .paymentDate(LocalDateTime.now())
                .paymentMethod(request.paymentMethod().trim())
                .reference(request.reference())
                .recordedBy(currentUserService.getCurrentUser())
                .approvalStatus(ApprovalStatus.PENDING_APPROVAL)
                .build();

        return BillingMapper.toPaymentDto(paymentRepository.save(payment));
    }

    @Override
    @Transactional
    public PaymentDto approvePayment(Long id) {
        Payment payment = findPayment(id);
        if (payment.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new AppValidationException("Only payments pending finance approval can be approved");
        }

        Bill bill = payment.getBill();
        if (bill.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new AppValidationException("Cannot approve payment for a bill that is not finance-approved");
        }
        if (payment.getAmount().compareTo(bill.getOutstandingBalance()) > 0) {
            throw new AppValidationException("Payment amount exceeds outstanding balance");
        }

        User approver = currentUserService.getCurrentUser();
        boolean wasPaid = bill.getStatus() == BillStatus.PAID;
        payment.setApprovalStatus(ApprovalStatus.APPROVED);
        payment.setApprovedBy(approver);
        payment.setApprovedAt(LocalDateTime.now());
        payment.setRejectionReason(null);
        paymentRepository.save(payment);

        applyPaymentToBill(bill, payment.getAmount());
        billRepository.save(bill);

        if (!wasPaid && bill.getStatus() == BillStatus.PAID) {
            sendBillPaidEmail(bill);
        }

        return BillingMapper.toPaymentDto(payment);
    }

    @Override
    @Transactional
    public PaymentDto rejectPayment(Long id, String reason) {
        Payment payment = findPayment(id);
        if (payment.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new AppValidationException("Only payments pending finance approval can be rejected");
        }
        payment.setApprovalStatus(ApprovalStatus.REJECTED);
        payment.setApprovedBy(currentUserService.getCurrentUser());
        payment.setApprovedAt(LocalDateTime.now());
        payment.setRejectionReason(reason != null ? reason.trim() : null);
        return BillingMapper.toPaymentDto(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getPendingApproval() {
        return paymentRepository.findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus.PENDING_APPROVAL)
                .stream().map(BillingMapper::toPaymentDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getByBillId(Long billId) {
        return paymentRepository.findByBillIdOrderByPaymentDateDesc(billId)
                .stream()
                .filter(p -> !currentCustomerService.isCustomerRole()
                        || p.getApprovalStatus() == ApprovalStatus.APPROVED)
                .map(BillingMapper::toPaymentDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getAll() {
        return paymentRepository.findAll().stream().map(BillingMapper::toPaymentDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getMyPayments() {
        Long customerId = currentCustomerService.getCurrentCustomer().getId();
        return paymentRepository.findByCustomerIdAndApprovalStatus(customerId, ApprovalStatus.APPROVED)
                .stream().map(BillingMapper::toPaymentDto).toList();
    }

    private Payment findPayment(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
    }

    private void applyPaymentToBill(Bill bill, BigDecimal amount) {
        BigDecimal newPaid = bill.getAmountPaid().add(amount);
        BigDecimal newBalance = bill.getTotalAmount().subtract(newPaid);
        bill.setAmountPaid(newPaid);
        bill.setOutstandingBalance(newBalance.max(BigDecimal.ZERO));

        if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {
            bill.setStatus(BillStatus.PAID);
            bill.setOutstandingBalance(BigDecimal.ZERO);
        } else {
            bill.setStatus(BillStatus.PARTIAL);
        }
    }

    private void sendBillPaidEmail(Bill bill) {
        Customer customer = bill.getCustomer();
        String billPeriod = LocalDate.of(bill.getBillingYear(), bill.getBillingMonth(), 1)
                .format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
        emailService.sendBillPaymentConfirmationEmail(
                customer.getEmail(),
                customer.getFullName(),
                billPeriod,
                bill.getTotalAmount()
        );
    }
}
