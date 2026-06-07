package com.wasac.billing.service;

import com.wasac.billing.dto.CreateTariffPlanRequest;
import com.wasac.billing.dto.TariffPlanDto;
import com.wasac.billing.entity.MeterType;

import java.time.LocalDate;
import java.util.List;

public interface TariffService {
    TariffPlanDto create(CreateTariffPlanRequest request);
    List<TariffPlanDto> getAll(MeterType utilityType);
    TariffPlanDto getActive(MeterType utilityType, LocalDate periodDate);
}
