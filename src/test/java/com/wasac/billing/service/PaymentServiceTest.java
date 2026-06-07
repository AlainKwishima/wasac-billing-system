package com.wasac.billing.service;

import com.wasac.billing.dto.PaymentDto;
import com.wasac.billing.entity.*;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.PaymentRepository;
import com.wasac.billing.security.CurrentCustomerService;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BillRepository billRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private CurrentCustomerService currentCustomerService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Bill bill;
    private Payment payment;
    private User approver;

    @BeforeEach
    void setUp() {
        Role role = Role.builder().id(1L).name("FINANCE").build();
        approver = User.builder()
                .id(9L)
                .firstName("Grace")
                .lastName("Finance")
                .email("finance@wasac.rw")
                .phone("+250788000003")
                .password("encoded")
                .role(role)
                .emailVerified(true)
                .active(true)
                .build();

        Customer customer = Customer.builder()
                .id(5L)
                .fullName("Alice Mukamana")
                .nationalId("1199887766554433")
                .email("customer@example.com")
                .phone("+250788123456")
                .address("Kigali, Rwanda")
                .status(CustomerStatus.ACTIVE)
                .build();

        Meter meter = Meter.builder()
                .id(7L)
                .meterNumber("WTR-KGL-001")
                .meterType(MeterType.WATER)
                .installationDate(LocalDate.of(2024, 1, 1))
                .status(MeterStatus.ACTIVE)
                .customer(customer)
                .build();

        bill = Bill.builder()
                .id(1L)
                .customer(customer)
                .meter(meter)
                .billingMonth(6)
                .billingYear(2026)
                .consumption(new BigDecimal("14.700"))
                .subtotal(new BigDecimal("6000.00"))
                .taxAmount(new BigDecimal("661.10"))
                .penaltyAmount(BigDecimal.ZERO)
                .totalAmount(new BigDecimal("6661.10"))
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(new BigDecimal("6661.10"))
                .status(BillStatus.PENDING)
                .approvalStatus(ApprovalStatus.APPROVED)
                .dueDate(LocalDate.of(2026, 6, 30))
                .build();

        payment = Payment.builder()
                .id(11L)
                .bill(bill)
                .amount(new BigDecimal("6661.10"))
                .paymentDate(LocalDateTime.now())
                .paymentMethod("MOBILE_MONEY")
                .reference("TEST-11")
                .approvalStatus(ApprovalStatus.PENDING_APPROVAL)
                .build();
    }

    @Test
    void approvePayment_sendsBillPaidEmailWhenBillBecomesPaid() {
        when(paymentRepository.findById(11L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(billRepository.save(any(Bill.class))).thenAnswer(inv -> inv.getArgument(0));
        when(currentUserService.getCurrentUser()).thenReturn(approver);

        PaymentDto dto = paymentService.approvePayment(11L);

        assertNotNull(dto);
        assertEquals(ApprovalStatus.APPROVED, dto.approvalStatus());
        assertEquals(BillStatus.PAID, bill.getStatus());
        verify(emailService, times(1)).sendBillPaymentConfirmationEmail(
                eq("customer@example.com"),
                eq("Alice Mukamana"),
                eq("June 2026"),
                eq(new BigDecimal("6661.10"))
        );
    }
}
