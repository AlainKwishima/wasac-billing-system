package com.wasac.billing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tariff_tiers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tariff_plan_id", nullable = false)
    private TariffPlan tariffPlan;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal minUnits;

    @Column(precision = 14, scale = 3)
    private BigDecimal maxUnits;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal ratePerUnit;
}
