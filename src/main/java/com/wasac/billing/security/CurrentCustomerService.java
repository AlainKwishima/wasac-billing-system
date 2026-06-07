package com.wasac.billing.security;

import com.wasac.billing.entity.Customer;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentCustomerService {

    private final CurrentUserService currentUserService;
    private final CustomerRepository customerRepository;

    public Customer getCurrentCustomer() {
        if (!currentUserService.hasRole("CUSTOMER")) {
            throw new AppValidationException("Customer profile not available for this account");
        }
        return customerRepository.findByPortalUserId(currentUserService.getCurrentUser().getId())
                .orElseThrow(() -> new AppValidationException("No customer profile linked to this account"));
    }

    public boolean isCustomerRole() {
        return currentUserService.hasRole("CUSTOMER");
    }
}
