package com.wasac.billing.controller;

import com.wasac.billing.dto.ApprovalActionRequest;
import com.wasac.billing.dto.BillDto;
import com.wasac.billing.dto.GenerateBillRequest;
import com.wasac.billing.service.BillingService;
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
@RequestMapping("/api/v1/bills")
@RequiredArgsConstructor
@Tag(name = "Bills", description = "Bill generation, finance approval, and inquiry")
@SecurityRequirement(name = "bearerAuth")
public class BillController {

    private final BillingService billingService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Generate a monthly bill from meter reading (pending finance approval)")
    public ResponseEntity<ApiResponse<BillDto>> generate(@Valid @RequestBody GenerateBillRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Bill generated successfully", billingService.generateBill(request)));
    }

    @GetMapping("/pending-approval")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List bills awaiting finance approval")
    public ResponseEntity<ApiResponse<List<BillDto>>> getPendingApproval() {
        return ResponseEntity.ok(ApiResponse.success("Pending bills fetched successfully", billingService.getPendingApproval()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Approve a bill (finance)")
    public ResponseEntity<ApiResponse<BillDto>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Bill approved successfully", billingService.approveBill(id)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Reject a bill (finance)")
    public ResponseEntity<ApiResponse<BillDto>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) ApprovalActionRequest request) {
        String reason = request != null ? request.reason() : null;
        return ResponseEntity.ok(ApiResponse.success("Bill rejected", billingService.rejectBill(id, reason)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    public ResponseEntity<ApiResponse<List<BillDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Bills fetched successfully", billingService.getAll()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<BillDto>>> getMyBills() {
        return ResponseEntity.ok(ApiResponse.success("Bills fetched successfully", billingService.getMyBills()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<BillDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Bill fetched successfully", billingService.getById(id)));
    }
}
