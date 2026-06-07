package com.wasac.billing.service.impl;

import com.wasac.billing.dto.CreateMeterRequest;
import com.wasac.billing.dto.MeterDto;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.CustomerStatus;
import com.wasac.billing.entity.Meter;
import com.wasac.billing.entity.MeterStatus;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.MeterRepository;
import com.wasac.billing.service.MeterService;
import com.wasac.billing.util.BillingMapper;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterServiceImpl implements MeterService {

    private final MeterRepository meterRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public MeterDto create(Long customerId, CreateMeterRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customer.getStatus() == CustomerStatus.INACTIVE) {
            throw new AppValidationException("Cannot add meters to an inactive customer");
        }
        String meterNumber = request.meterNumber().trim().toUpperCase();
        if (meterRepository.existsByMeterNumber(meterNumber)) {
            throw new AppValidationException("Meter number already exists");
        }

        Meter meter = Meter.builder()
                .meterNumber(meterNumber)
                .meterType(request.meterType())
                .installationDate(request.installationDate())
                .status(MeterStatus.ACTIVE)
                .customer(customer)
                .build();
        return BillingMapper.toMeterDto(meterRepository.save(meter));
    }

    @Override
    @Transactional
    public MeterDto updateStatus(Long id, MeterStatus status) {
        Meter meter = findMeter(id);
        meter.setStatus(status);
        return BillingMapper.toMeterDto(meterRepository.save(meter));
    }

    @Override
    @Transactional(readOnly = true)
    public MeterDto getById(Long id) {
        return BillingMapper.toMeterDto(findMeter(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeterDto> getByCustomerId(Long customerId) {
        return meterRepository.findByCustomerId(customerId).stream().map(BillingMapper::toMeterDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeterDto> getAll() {
        return meterRepository.findAll().stream().map(BillingMapper::toMeterDto).toList();
    }

    private Meter findMeter(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found"));
    }
}
