package com.wasac.billing.controller;

import com.wasac.billing.dto.CreateMeterRequest;
import com.wasac.billing.dto.MeterDto;
import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.service.MeterService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Meters", description = "Utility meter management")
@SecurityRequirement(name = "bearerAuth")
public class MeterController {

    private final MeterService meterService;

    @PostMapping("/customers/{customerId}/meters")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Attach a meter to a customer")
    public ResponseEntity<ApiResponse<MeterDto>> create(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateMeterRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Meter created successfully", meterService.create(customerId, request)));
    }

    @GetMapping("/meters")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<List<MeterDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Meters fetched successfully", meterService.getAll()));
    }

    @GetMapping("/customers/{customerId}/meters")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<List<MeterDto>>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success("Meters fetched successfully", meterService.getByCustomerId(customerId)));
    }

    @GetMapping("/meters/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<MeterDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Meter fetched successfully", meterService.getById(id)));
    }

    @PatchMapping("/meters/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<MeterDto>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, MeterStatus> body) {
        return ResponseEntity.ok(ApiResponse.success("Meter status updated", meterService.updateStatus(id, body.get("status"))));
    }
}
