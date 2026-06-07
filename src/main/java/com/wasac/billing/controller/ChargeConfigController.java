package com.wasac.billing.controller;

import com.wasac.billing.dto.*;
import com.wasac.billing.entity.MeterType;
import com.wasac.billing.service.ChargeConfigService;
import com.wasac.billing.util.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
@Tag(name = "Billing Configuration", description = "Service charges, taxes, and penalties")
@SecurityRequirement(name = "bearerAuth")
public class ChargeConfigController {

    private final ChargeConfigService chargeConfigService;

    @PostMapping("/service-charges")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ChargeConfigDto>> createServiceCharge(
            @Valid @RequestBody CreateServiceChargeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Service charge created", chargeConfigService.createServiceCharge(request)));
    }

    @GetMapping("/service-charges")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ChargeConfigDto>>> getServiceCharges(
            @RequestParam(required = false) MeterType utilityType) {
        return ResponseEntity.ok(ApiResponse.success("Service charges fetched", chargeConfigService.getServiceCharges(utilityType)));
    }

    @PostMapping("/taxes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ChargeConfigDto>> createTax(@Valid @RequestBody CreateTaxConfigRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Tax config created", chargeConfigService.createTax(request)));
    }

    @GetMapping("/taxes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ChargeConfigDto>>> getTaxes() {
        return ResponseEntity.ok(ApiResponse.success("Tax configs fetched", chargeConfigService.getTaxes()));
    }

    @PostMapping("/penalties")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ChargeConfigDto>> createPenalty(
            @Valid @RequestBody CreatePenaltyConfigRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Penalty config created", chargeConfigService.createPenalty(request)));
    }

    @GetMapping("/penalties")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ChargeConfigDto>>> getPenalties() {
        return ResponseEntity.ok(ApiResponse.success("Penalty configs fetched", chargeConfigService.getPenalties()));
    }
}
