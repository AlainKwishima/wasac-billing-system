package com.wasac.billing.service.impl;

import com.wasac.billing.dto.CreateTariffPlanRequest;
import com.wasac.billing.dto.CreateTariffTierRequest;
import com.wasac.billing.dto.TariffPlanDto;
import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.PricingModel;
import com.wasac.billing.entity.TariffPlan;
import com.wasac.billing.entity.TariffTier;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.TariffPlanRepository;
import com.wasac.billing.service.TariffService;
import com.wasac.billing.util.BillingMapper;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TariffServiceImpl implements TariffService {

    private final TariffPlanRepository tariffPlanRepository;

    @Override
    @Transactional
    public TariffPlanDto create(CreateTariffPlanRequest request) {
        if (request.pricingModel() == PricingModel.FLAT && request.flatRate() == null) {
            throw new AppValidationException("Flat rate is required for FLAT pricing model");
        }
        if (request.pricingModel() == PricingModel.TIERED
                && (request.tiers() == null || request.tiers().isEmpty())) {
            throw new AppValidationException("At least one tier is required for TIERED pricing model");
        }

        int nextVersion = tariffPlanRepository.findTopByUtilityTypeOrderByVersionDesc(request.utilityType())
                .map(t -> t.getVersion() + 1)
                .orElse(1);

        tariffPlanRepository.findActiveForPeriod(request.utilityType(), request.effectiveFrom())
                .forEach(existing -> {
                    existing.setEffectiveTo(request.effectiveFrom().minusDays(1));
                    existing.setActive(false);
                    tariffPlanRepository.save(existing);
                });

        TariffPlan plan = TariffPlan.builder()
                .name(ValidationSupport.requireTrimmed(request.name(), "Tariff name"))
                .utilityType(request.utilityType())
                .pricingModel(request.pricingModel())
                .flatRate(request.flatRate())
                .effectiveFrom(request.effectiveFrom())
                .version(nextVersion)
                .active(true)
                .build();

        if (request.tiers() != null) {
            for (CreateTariffTierRequest tierReq : request.tiers()) {
                TariffTier tier = TariffTier.builder()
                        .tariffPlan(plan)
                        .minUnits(tierReq.minUnits())
                        .maxUnits(tierReq.maxUnits())
                        .ratePerUnit(tierReq.ratePerUnit())
                        .build();
                plan.getTiers().add(tier);
            }
        }

        return BillingMapper.toTariffDto(tariffPlanRepository.save(plan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TariffPlanDto> getAll(MeterType utilityType) {
        List<TariffPlan> plans = utilityType != null
                ? tariffPlanRepository.findByUtilityTypeOrderByVersionDesc(utilityType)
                : tariffPlanRepository.findAll();
        return plans.stream().map(BillingMapper::toTariffDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TariffPlanDto getActive(MeterType utilityType, LocalDate periodDate) {
        LocalDate date = periodDate != null ? periodDate : LocalDate.now();
        return tariffPlanRepository.findActiveForPeriod(utilityType, date).stream()
                .findFirst()
                .map(BillingMapper::toTariffDto)
                .orElseThrow(() -> new ResourceNotFoundException("No active tariff found for period"));
    }
}
