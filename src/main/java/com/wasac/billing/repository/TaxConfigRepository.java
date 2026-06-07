package com.wasac.billing.repository;

import com.wasac.billing.entity.TaxConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaxConfigRepository extends JpaRepository<TaxConfig, Long> {
    List<TaxConfig> findAllByOrderByVersionDesc();

    @Query("""
            SELECT t FROM TaxConfig t
            WHERE t.active = true
              AND t.effectiveFrom <= :periodDate
              AND (t.effectiveTo IS NULL OR t.effectiveTo >= :periodDate)
            ORDER BY t.version DESC
            """)
    List<TaxConfig> findActiveForPeriod(@Param("periodDate") LocalDate periodDate);
}
