package com.wasac.billing.controller;

import com.wasac.billing.dto.CreateMeterReadingRequest;
import com.wasac.billing.dto.MeterReadingDto;
import com.wasac.billing.service.MeterReadingService;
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
@RequestMapping("/api/v1/meter-readings")
@RequiredArgsConstructor
@Tag(name = "Meter Readings", description = "Capture and view meter readings")
@SecurityRequirement(name = "bearerAuth")
public class MeterReadingController {

    private final MeterReadingService meterReadingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<MeterReadingDto>> capture(@Valid @RequestBody CreateMeterReadingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Meter reading captured successfully", meterReadingService.capture(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<List<MeterReadingDto>>> getByMeter(@RequestParam Long meterId) {
        return ResponseEntity.ok(ApiResponse.success("Readings fetched successfully", meterReadingService.getByMeterId(meterId)));
    }

    @GetMapping("/period")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<MeterReadingDto>> getForPeriod(
            @RequestParam Long meterId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(ApiResponse.success("Reading fetched successfully",
                meterReadingService.getForPeriod(meterId, month, year)));
    }
}
