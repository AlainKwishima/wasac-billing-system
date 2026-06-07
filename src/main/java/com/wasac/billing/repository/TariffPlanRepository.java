package com.wasac.billing.repository;

import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.TariffPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TariffPlanRepository extends JpaRepository<TariffPlan, Long> {
    List<TariffPlan> findByUtilityTypeOrderByVersionDesc(MeterType utilityType);

    @Query("""
            SELECT t FROM TariffPlan t
            WHERE t.utilityType = :utilityType
              AND t.active = true
              AND t.effectiveFrom <= :periodDate
              AND (t.effectiveTo IS NULL OR t.effectiveTo >= :periodDate)
            ORDER BY t.version DESC
            """)
    List<TariffPlan> findActiveForPeriod(
            @Param("utilityType") MeterType utilityType,
            @Param("periodDate") LocalDate periodDate
    );

    Optional<TariffPlan> findTopByUtilityTypeOrderByVersionDesc(MeterType utilityType);
}
