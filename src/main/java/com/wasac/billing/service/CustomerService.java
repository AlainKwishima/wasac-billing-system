package com.wasac.billing.service;

import com.wasac.billing.dto.*;
import com.wasac.billing.entity.CustomerStatus;

import java.util.List;

public interface CustomerService {
    CustomerDto create(CreateCustomerRequest request);
    CustomerDto update(Long id, UpdateCustomerRequest request);
    CustomerDto updateStatus(Long id, CustomerStatus status);
    CustomerDto getById(Long id);
    CustomerDto getMyProfile();
    List<CustomerDto> getAll();
}
