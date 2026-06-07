package com.wasac.billing.util;

import com.wasac.billing.dto.*;
import com.wasac.billing.entity.*;

import java.util.List;

public final class BillingMapper {

    private BillingMapper() {}

    public static CustomerDto toCustomerDto(Customer c) {
        return new CustomerDto(
                c.getId(),
                c.getFullName(),
                c.getNationalId(),
                c.getEmail(),
                c.getPhone(),
                c.getAddress(),
                c.getStatus(),
                c.getPortalUser() != null ? c.getPortalUser().getId() : null,
                c.getCreatedAt()
        );
    }

    public static MeterDto toMeterDto(Meter m) {
        return new MeterDto(
                m.getId(),
                m.getMeterNumber(),
                m.getMeterType(),
                m.getInstallationDate(),
                m.getStatus(),
                m.getCustomer().getId(),
                m.getCustomer().getFullName(),
                m.getCreatedAt()
        );
    }

    public static MeterReadingDto toReadingDto(MeterReading r) {
        return new MeterReadingDto(
                r.getId(),
                r.getMeter().getId(),
                r.getMeter().getMeterNumber(),
                r.getPreviousReading(),
                r.getCurrentReading(),
                r.getReadingDate(),
                r.getBillingMonth(),
                r.getBillingYear(),
                r.getCapturedBy() != null ? r.getCapturedBy().getId() : null,
                r.getCreatedAt()
        );
    }

    public static BillDto toBillDto(Bill b) {
        List<BillLineItemDto> items = b.getLineItems().stream()
                .map(li -> new BillLineItemDto(li.getDescription(), li.getAmount()))
                .toList();
        return new BillDto(
                b.getId(),
                b.getCustomer().getId(),
                b.getCustomer().getFullName(),
                b.getMeter().getId(),
                b.getMeter().getMeterNumber(),
                b.getBillingMonth(),
                b.getBillingYear(),
                b.getConsumption(),
                b.getSubtotal(),
                b.getTaxAmount(),
                b.getPenaltyAmount(),
                b.getTotalAmount(),
                b.getAmountPaid(),
                b.getOutstandingBalance(),
                b.getStatus(),
                b.getApprovalStatus(),
                b.getApprovedBy() != null ? b.getApprovedBy().getId() : null,
                b.getApprovedAt(),
                b.getRejectionReason(),
                b.getDueDate(),
                b.getGeneratedAt(),
                items
        );
    }

    public static PaymentDto toPaymentDto(Payment p) {
        return new PaymentDto(
                p.getId(),
                p.getBill().getId(),
                p.getAmount(),
                p.getPaymentDate(),
                p.getPaymentMethod(),
                p.getReference(),
                p.getRecordedBy() != null ? p.getRecordedBy().getId() : null,
                p.getApprovalStatus(),
                p.getApprovedBy() != null ? p.getApprovedBy().getId() : null,
                p.getApprovedAt(),
                p.getRejectionReason()
        );
    }

    public static TariffPlanDto toTariffDto(TariffPlan t) {
        List<TariffTierDto> tiers = t.getTiers().stream()
                .map(tier -> new TariffTierDto(tier.getId(), tier.getMinUnits(), tier.getMaxUnits(), tier.getRatePerUnit()))
                .toList();
        return new TariffPlanDto(
                t.getId(), t.getName(), t.getUtilityType(), t.getPricingModel(), t.getFlatRate(),
                t.getEffectiveFrom(), t.getEffectiveTo(), t.getVersion(), t.isActive(), tiers, t.getCreatedAt()
        );
    }

    public static ChargeConfigDto toServiceChargeDto(ServiceChargeConfig c) {
        return new ChargeConfigDto(
                c.getId(), c.getName(), c.getUtilityType(), c.getAmount(), null, null,
                c.getEffectiveFrom(), c.getEffectiveTo(), c.getVersion(), c.isActive(), c.getCreatedAt()
        );
    }

    public static ChargeConfigDto toTaxDto(TaxConfig c) {
        return new ChargeConfigDto(
                c.getId(), c.getName(), null, null, c.getRatePercent(), null,
                c.getEffectiveFrom(), c.getEffectiveTo(), c.getVersion(), c.isActive(), c.getCreatedAt()
        );
    }

    public static ChargeConfigDto toPenaltyDto(PenaltyConfig c) {
        return new ChargeConfigDto(
                c.getId(), c.getName(), null, null, c.getRatePercent(), c.getGraceDays(),
                c.getEffectiveFrom(), c.getEffectiveTo(), c.getVersion(), c.isActive(), c.getCreatedAt()
        );
    }
}
