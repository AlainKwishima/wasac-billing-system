package com.wasac.billing.repository;

import com.wasac.billing.entity.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    boolean existsByMeterIdAndBillingYearAndBillingMonth(Long meterId, Integer year, Integer month);
    Optional<MeterReading> findByMeterIdAndBillingYearAndBillingMonth(Long meterId, Integer year, Integer month);
    List<MeterReading> findByMeterIdOrderByBillingYearDescBillingMonthDesc(Long meterId);
    Optional<MeterReading> findTopByMeterIdOrderByBillingYearDescBillingMonthDesc(Long meterId);
}
