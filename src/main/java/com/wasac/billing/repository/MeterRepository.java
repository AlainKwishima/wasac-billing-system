package com.wasac.billing.repository;

import com.wasac.billing.entity.Meter;
import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.entity.MeterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeterRepository extends JpaRepository<Meter, Long> {
    boolean existsByMeterNumber(String meterNumber);
    Optional<Meter> findByMeterNumber(String meterNumber);
    List<Meter> findByCustomerId(Long customerId);
    long countByStatus(MeterStatus status);
    long countByMeterTypeAndStatus(MeterType meterType, MeterStatus status);
}
