package com.wasac.billing.service.impl;

import com.wasac.billing.dto.CreateMeterReadingRequest;
import com.wasac.billing.dto.MeterReadingDto;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.entity.MeterReading;
import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.exception.AppValidationException;
import java.time.LocalDate;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.MeterReadingRepository;
import com.wasac.billing.repository.MeterRepository;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.MeterReadingService;
import com.wasac.billing.util.BillingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterReadingServiceImpl implements MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final MeterRepository meterRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public MeterReadingDto capture(CreateMeterReadingRequest request) {
        Meter meter = meterRepository.findById(request.meterId())
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found"));

        if (meter.getStatus() != MeterStatus.ACTIVE) {
            throw new AppValidationException("Readings can only be captured for active meters");
        }

        // Reading date must not be before the meter's installation date
        if (request.readingDate().isBefore(meter.getInstallationDate())) {
            throw new AppValidationException(
                    "Reading date cannot be before the meter installation date (" + meter.getInstallationDate() + ")"
            );
        }

        // Billing period must not be before the meter's installation month
        LocalDate billingPeriod = LocalDate.of(request.billingYear(), request.billingMonth(), 1);
        LocalDate installationMonth = meter.getInstallationDate().withDayOfMonth(1);
        if (billingPeriod.isBefore(installationMonth)) {
            throw new AppValidationException(
                    "Billing period cannot be before the meter installation month (" +
                    meter.getInstallationDate().getMonth() + " " + meter.getInstallationDate().getYear() + ")"
            );
        }

        if (request.currentReading().compareTo(request.previousReading()) <= 0) {
            throw new AppValidationException("Current reading must be greater than previous reading");
        }
        if (meterReadingRepository.existsByMeterIdAndBillingYearAndBillingMonth(
                request.meterId(), request.billingYear(), request.billingMonth())) {
            throw new AppValidationException("A reading already exists for this meter in the selected month/year");
        }

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .previousReading(request.previousReading())
                .currentReading(request.currentReading())
                .readingDate(request.readingDate())
                .billingMonth(request.billingMonth())
                .billingYear(request.billingYear())
                .capturedBy(currentUserService.getCurrentUser())
                .build();

        return BillingMapper.toReadingDto(meterReadingRepository.save(reading));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeterReadingDto> getByMeterId(Long meterId) {
        return meterReadingRepository.findByMeterIdOrderByBillingYearDescBillingMonthDesc(meterId)
                .stream().map(BillingMapper::toReadingDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MeterReadingDto getForPeriod(Long meterId, Integer month, Integer year) {
        return meterReadingRepository.findByMeterIdAndBillingYearAndBillingMonth(meterId, year, month)
                .map(BillingMapper::toReadingDto)
                .orElseThrow(() -> new ResourceNotFoundException("Meter reading not found for period"));
    }
}
