package com.wasac.billing.service;

import com.wasac.billing.dto.CreateMeterReadingRequest;
import com.wasac.billing.dto.MeterReadingDto;

import java.util.List;

public interface MeterReadingService {
    MeterReadingDto capture(CreateMeterReadingRequest request);
    List<MeterReadingDto> getByMeterId(Long meterId);
    MeterReadingDto getForPeriod(Long meterId, Integer month, Integer year);
}
