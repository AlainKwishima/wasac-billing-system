package com.wasac.billing.repository;

import com.wasac.billing.entity.PenaltyConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PenaltyConfigRepository extends JpaRepository<PenaltyConfig, Long> {
    List<PenaltyConfig> findAllByOrderByVersionDesc();

    @Query("""
            SELECT p FROM PenaltyConfig p
            WHERE p.active = true
              AND p.effectiveFrom <= :periodDate
              AND (p.effectiveTo IS NULL OR p.effectiveTo >= :periodDate)
            ORDER BY p.version DESC
            """)
    List<PenaltyConfig> findActiveForPeriod(@Param("periodDate") LocalDate periodDate);
}
