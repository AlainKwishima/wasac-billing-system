package com.wasac.billing.util;

import com.wasac.billing.entity.PricingModel;
import com.wasac.billing.entity.TariffPlan;
import com.wasac.billing.entity.TariffTier;
import com.wasac.billing.exception.AppValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;

public final class TariffCalculator {

    private TariffCalculator() {}

    public static BigDecimal calculateConsumptionCharge(TariffPlan plan, BigDecimal consumption) {
        if (plan.getPricingModel() == PricingModel.FLAT) {
            if (plan.getFlatRate() == null) {
                throw new AppValidationException("Flat tariff plan is missing flat rate");
            }
            return consumption.multiply(plan.getFlatRate()).setScale(2, RoundingMode.HALF_UP);
        }

        if (plan.getTiers().isEmpty()) {
            throw new AppValidationException("Tiered tariff plan has no tiers configured");
        }

        BigDecimal remaining = consumption;
        BigDecimal total = BigDecimal.ZERO;
        for (TariffTier tier : plan.getTiers().stream()
                .sorted(Comparator.comparing(TariffTier::getMinUnits))
                .toList()) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal bandWidth = tier.getMaxUnits() != null
                    ? tier.getMaxUnits().subtract(tier.getMinUnits())
                    : remaining;
            if (bandWidth.compareTo(BigDecimal.ZERO) < 0) {
                continue;
            }
            BigDecimal unitsInBand = remaining.min(bandWidth);
            total = total.add(unitsInBand.multiply(tier.getRatePerUnit()));
            remaining = remaining.subtract(unitsInBand);
        }
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            TariffTier last = plan.getTiers().stream()
                    .max(Comparator.comparing(TariffTier::getMinUnits))
                    .orElseThrow();
            total = total.add(remaining.multiply(last.getRatePerUnit()));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
