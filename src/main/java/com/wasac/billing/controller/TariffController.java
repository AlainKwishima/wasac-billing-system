package com.wasac.billing.controller;

import com.wasac.billing.dto.CreateTariffPlanRequest;
import com.wasac.billing.dto.TariffPlanDto;
import com.wasac.billing.entity.MeterType;
import com.wasac.billing.service.TariffService;
import com.wasac.billing.util.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tariffs")
@RequiredArgsConstructor
@Tag(name = "Tariffs", description = "Versioned consumption tariff configuration")
@SecurityRequirement(name = "bearerAuth")
public class TariffController {

    private final TariffService tariffService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TariffPlanDto>> create(@Valid @RequestBody CreateTariffPlanRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Tariff plan created successfully", tariffService.create(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<List<TariffPlanDto>>> getAll(@RequestParam(required = false) MeterType utilityType) {
        return ResponseEntity.ok(ApiResponse.success("Tariffs fetched successfully", tariffService.getAll(utilityType)));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<TariffPlanDto>> getActive(
            @RequestParam MeterType utilityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success("Active tariff fetched successfully", tariffService.getActive(utilityType, date)));
    }
}
