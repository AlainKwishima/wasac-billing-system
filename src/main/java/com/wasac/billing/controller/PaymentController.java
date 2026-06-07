package com.wasac.billing.controller;

import com.wasac.billing.dto.ApprovalActionRequest;
import com.wasac.billing.dto.CreatePaymentRequest;
import com.wasac.billing.dto.PaymentDto;
import com.wasac.billing.service.PaymentService;
import com.wasac.billing.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Bill payment recording, finance approval, and history")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/bills/{billId}/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Record a payment (pending finance approval)")
    public ResponseEntity<ApiResponse<PaymentDto>> recordPayment(
            @PathVariable Long billId,
            @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", paymentService.recordPayment(billId, request)));
    }

    @GetMapping("/payments/pending-approval")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List payments awaiting finance approval")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getPendingApproval() {
        return ResponseEntity.ok(ApiResponse.success("Pending payments fetched successfully", paymentService.getPendingApproval()));
    }

    @PostMapping("/payments/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Approve a payment (finance)")
    public ResponseEntity<ApiResponse<PaymentDto>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payment approved successfully", paymentService.approvePayment(id)));
    }

    @PostMapping("/payments/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Reject a payment (finance)")
    public ResponseEntity<ApiResponse<PaymentDto>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) ApprovalActionRequest request) {
        String reason = request != null ? request.reason() : null;
        return ResponseEntity.ok(ApiResponse.success("Payment rejected", paymentService.rejectPayment(id, reason)));
    }

    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched successfully", paymentService.getAll()));
    }

    @GetMapping("/payments/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getMyPayments() {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched successfully", paymentService.getMyPayments()));
    }

    @GetMapping("/bills/{billId}/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getByBill(@PathVariable Long billId) {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched successfully", paymentService.getByBillId(billId)));
    }
}
