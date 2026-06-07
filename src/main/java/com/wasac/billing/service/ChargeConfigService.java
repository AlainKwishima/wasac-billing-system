package com.wasac.billing.service;

import com.wasac.billing.dto.ChargeConfigDto;
import com.wasac.billing.dto.CreatePenaltyConfigRequest;
import com.wasac.billing.dto.CreateServiceChargeRequest;
import com.wasac.billing.dto.CreateTaxConfigRequest;
import com.wasac.billing.entity.MeterType;

import java.util.List;

public interface ChargeConfigService {
    ChargeConfigDto createServiceCharge(CreateServiceChargeRequest request);
    ChargeConfigDto createTax(CreateTaxConfigRequest request);
    ChargeConfigDto createPenalty(CreatePenaltyConfigRequest request);
    List<ChargeConfigDto> getServiceCharges(MeterType utilityType);
    List<ChargeConfigDto> getTaxes();
    List<ChargeConfigDto> getPenalties();
}
