package com.wasac.billing.service;

import com.wasac.billing.dto.CreatePaymentRequest;
import com.wasac.billing.dto.PaymentDto;

import java.util.List;

public interface PaymentService {
    PaymentDto recordPayment(Long billId, CreatePaymentRequest request);
    List<PaymentDto> getByBillId(Long billId);
    List<PaymentDto> getAll();
    List<PaymentDto> getMyPayments();
    List<PaymentDto> getPendingApproval();
    PaymentDto approvePayment(Long id);
    PaymentDto rejectPayment(Long id, String reason);
}
