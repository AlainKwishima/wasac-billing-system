package com.wasac.billing.service.impl;

import com.wasac.billing.dto.*;
import com.wasac.billing.entity.*;
import com.wasac.billing.repository.PenaltyConfigRepository;
import com.wasac.billing.repository.ServiceChargeConfigRepository;
import com.wasac.billing.repository.TaxConfigRepository;
import com.wasac.billing.service.ChargeConfigService;
import com.wasac.billing.util.BillingMapper;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChargeConfigServiceImpl implements ChargeConfigService {

    private final ServiceChargeConfigRepository serviceChargeConfigRepository;
    private final TaxConfigRepository taxConfigRepository;
    private final PenaltyConfigRepository penaltyConfigRepository;

    @Override
    @Transactional
    public ChargeConfigDto createServiceCharge(CreateServiceChargeRequest request) {
        int version = serviceChargeConfigRepository.findByUtilityTypeOrderByVersionDesc(request.utilityType())
                .stream().findFirst().map(c -> c.getVersion() + 1).orElse(1);

        serviceChargeConfigRepository.findActiveForPeriod(request.utilityType(), request.effectiveFrom())
                .forEach(existing -> {
                    existing.setEffectiveTo(request.effectiveFrom().minusDays(1));
                    existing.setActive(false);
                    serviceChargeConfigRepository.save(existing);
                });

        ServiceChargeConfig config = ServiceChargeConfig.builder()
                .name(ValidationSupport.requireTrimmed(request.name(), "Name"))
                .utilityType(request.utilityType())
                .amount(request.amount())
                .effectiveFrom(request.effectiveFrom())
                .version(version)
                .active(true)
                .build();
        return BillingMapper.toServiceChargeDto(serviceChargeConfigRepository.save(config));
    }

    @Override
    @Transactional
    public ChargeConfigDto createTax(CreateTaxConfigRequest request) {
        int version = taxConfigRepository.findAllByOrderByVersionDesc().stream()
                .findFirst().map(c -> c.getVersion() + 1).orElse(1);

        taxConfigRepository.findActiveForPeriod(request.effectiveFrom())
                .forEach(existing -> {
                    existing.setEffectiveTo(request.effectiveFrom().minusDays(1));
                    existing.setActive(false);
                    taxConfigRepository.save(existing);
                });

        TaxConfig config = TaxConfig.builder()
                .name(ValidationSupport.requireTrimmed(request.name(), "Name"))
                .ratePercent(request.ratePercent())
                .effectiveFrom(request.effectiveFrom())
                .version(version)
                .active(true)
                .build();
        return BillingMapper.toTaxDto(taxConfigRepository.save(config));
    }

    @Override
    @Transactional
    public ChargeConfigDto createPenalty(CreatePenaltyConfigRequest request) {
        int version = penaltyConfigRepository.findAllByOrderByVersionDesc().stream()
                .findFirst().map(c -> c.getVersion() + 1).orElse(1);

        penaltyConfigRepository.findActiveForPeriod(request.effectiveFrom())
                .forEach(existing -> {
                    existing.setEffectiveTo(request.effectiveFrom().minusDays(1));
                    existing.setActive(false);
                    penaltyConfigRepository.save(existing);
                });

        PenaltyConfig config = PenaltyConfig.builder()
                .name(ValidationSupport.requireTrimmed(request.name(), "Name"))
                .graceDays(request.graceDays())
                .ratePercent(request.ratePercent())
                .effectiveFrom(request.effectiveFrom())
                .version(version)
                .active(true)
                .build();
        return BillingMapper.toPenaltyDto(penaltyConfigRepository.save(config));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargeConfigDto> getServiceCharges(MeterType utilityType) {
        List<ServiceChargeConfig> configs = utilityType != null
                ? serviceChargeConfigRepository.findByUtilityTypeOrderByVersionDesc(utilityType)
                : serviceChargeConfigRepository.findAll();
        return configs.stream().map(BillingMapper::toServiceChargeDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargeConfigDto> getTaxes() {
        return taxConfigRepository.findAllByOrderByVersionDesc().stream()
                .map(BillingMapper::toTaxDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargeConfigDto> getPenalties() {
        return penaltyConfigRepository.findAllByOrderByVersionDesc().stream()
                .map(BillingMapper::toPenaltyDto).toList();
    }
}
