package com.wasac.billing.repository;

import com.wasac.billing.entity.MeterType;
import com.wasac.billing.entity.ServiceChargeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ServiceChargeConfigRepository extends JpaRepository<ServiceChargeConfig, Long> {
    List<ServiceChargeConfig> findByUtilityTypeOrderByVersionDesc(MeterType utilityType);

    @Query("""
            SELECT s FROM ServiceChargeConfig s
            WHERE s.utilityType = :utilityType
              AND s.active = true
              AND s.effectiveFrom <= :periodDate
              AND (s.effectiveTo IS NULL OR s.effectiveTo >= :periodDate)
            ORDER BY s.version DESC
            """)
    List<ServiceChargeConfig> findActiveForPeriod(
            @Param("utilityType") MeterType utilityType,
            @Param("periodDate") LocalDate periodDate
    );
}
