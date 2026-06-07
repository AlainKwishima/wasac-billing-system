package com.wasac.billing.service;

import com.wasac.billing.dto.CreateMeterRequest;
import com.wasac.billing.dto.MeterDto;
import com.wasac.billing.entity.MeterStatus;

import java.util.List;

public interface MeterService {
    MeterDto create(Long customerId, CreateMeterRequest request);
    MeterDto updateStatus(Long id, MeterStatus status);
    MeterDto getById(Long id);
    List<MeterDto> getByCustomerId(Long customerId);
    List<MeterDto> getAll();
}
