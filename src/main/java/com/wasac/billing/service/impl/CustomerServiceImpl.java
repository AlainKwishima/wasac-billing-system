package com.wasac.billing.service.impl;

import com.wasac.billing.dto.*;
import com.wasac.billing.entity.*;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.RoleRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.security.CurrentCustomerService;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.CustomerService;
import com.wasac.billing.util.BillingMapper;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final CurrentCustomerService currentCustomerService;

    @Override
    @Transactional
    public CustomerDto create(CreateCustomerRequest request) {
        String nationalId = request.nationalId().trim();
        String email = ValidationSupport.normalizeEmail(request.email());

        if (customerRepository.existsByNationalId(nationalId)) {
            throw new AppValidationException("A customer with this national ID already exists");
        }
        if (customerRepository.existsByEmail(email)) {
            throw new AppValidationException("A customer with this email already exists");
        }

        Customer customer = Customer.builder()
                .fullName(ValidationSupport.requireTrimmed(request.fullName(), "Full name"))
                .nationalId(nationalId)
                .email(email)
                .phone(ValidationSupport.requireTrimmed(request.phone(), "Phone"))
                .address(ValidationSupport.requireTrimmed(request.address(), "Address"))
                .status(CustomerStatus.ACTIVE)
                .build();

        if (Boolean.TRUE.equals(request.linkPortalAccount())) {
            customer.setPortalUser(createPortalUser(customer, request.portalPassword()));
        }

        return BillingMapper.toCustomerDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerDto update(Long id, UpdateCustomerRequest request) {
        Customer customer = findCustomer(id);
        String email = ValidationSupport.normalizeEmail(request.email());
        if (!email.equalsIgnoreCase(customer.getEmail()) && customerRepository.existsByEmail(email)) {
            throw new AppValidationException("A customer with this email already exists");
        }
        customer.setFullName(ValidationSupport.requireTrimmed(request.fullName(), "Full name"));
        customer.setEmail(email);
        customer.setPhone(ValidationSupport.requireTrimmed(request.phone(), "Phone"));
        customer.setAddress(ValidationSupport.requireTrimmed(request.address(), "Address"));
        return BillingMapper.toCustomerDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerDto updateStatus(Long id, CustomerStatus status) {
        Customer customer = findCustomer(id);
        customer.setStatus(status);
        return BillingMapper.toCustomerDto(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getById(Long id) {
        return BillingMapper.toCustomerDto(findCustomer(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getMyProfile() {
        return BillingMapper.toCustomerDto(currentCustomerService.getCurrentCustomer());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAll() {
        return customerRepository.findAll().stream().map(BillingMapper::toCustomerDto).toList();
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private User createPortalUser(Customer customer, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new AppValidationException("Portal password must be at least 6 characters when linking an account");
        }
        if (userRepository.existsByEmail(customer.getEmail())) {
            throw new AppValidationException("A user account already exists for this email");
        }
        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: CUSTOMER"));

        String[] nameParts = customer.getFullName().trim().split("\\s+", 2);
        User user = User.builder()
                .firstName(nameParts[0])
                .lastName(nameParts.length > 1 ? nameParts[1] : "Customer")
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .password(passwordEncoder.encode(rawPassword))
                .role(customerRole)
                .emailVerified(true)
                .active(true)
                .build();
        return userRepository.save(user);
    }
}
