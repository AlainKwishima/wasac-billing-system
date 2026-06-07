package com.wasac.billing.util;

import com.wasac.billing.entity.*;
import com.wasac.billing.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final TariffPlanRepository tariffPlanRepository;
    private final ServiceChargeConfigRepository serviceChargeConfigRepository;
    private final TaxConfigRepository taxConfigRepository;
    private final PenaltyConfigRepository penaltyConfigRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedUser("admin@wasac.rw", "WASAC", "Administrator", "ADMIN", "admin123", "+250788000001");
        User operator = seedUser("operator@wasac.rw", "Jean", "Operator", "OPERATOR", "operator123", "+250788000002");
        seedUser("finance@wasac.rw", "Marie", "Finance", "FINANCE", "finance123", "+250788000003");
        seedUser("customer@wasac.rw", "Alice", "Mukamana", "CUSTOMER", "customer123", "+250788123456");
        backfillMissingUserPhones();

        if (customerRepository.count() == 0) {
            seedBillingDemo(operator);
        }
    }

    private void seedRoles() {
        List<String> roleNames = Arrays.asList("ADMIN", "OPERATOR", "FINANCE", "CUSTOMER");
        for (String roleName : roleNames) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                roleRepository.save(Role.builder().name(roleName).build());
            }
        }
    }

    private User seedUser(String email, String firstName, String lastName, String roleName, String rawPassword, String phone) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        return userRepository.findByEmail(email).map(existing -> {
            if (existing.getPhone() == null || existing.getPhone().isBlank()) {
                existing.setPhone(phone);
                return userRepository.save(existing);
            }
            return existing;
        }).orElseGet(() ->
                userRepository.save(User.builder()
                        .firstName(firstName)
                        .lastName(lastName)
                        .email(email)
                        .phone(phone)
                        .password(passwordEncoder.encode(rawPassword))
                        .role(role)
                        .emailVerified(true)
                        .active(true)
                        .build())
        );
    }

    private void backfillMissingUserPhones() {
        userRepository.findAll().forEach(user -> {
            if (user.getPhone() == null || user.getPhone().isBlank()) {
                user.setPhone("+2507880" + String.format("%05d", user.getId()));
                userRepository.save(user);
            }
        });
    }

    private void seedBillingDemo(User operator) {
        LocalDate effectiveFrom = LocalDate.of(2024, 1, 1);

        if (tariffPlanRepository.findTopByUtilityTypeOrderByVersionDesc(MeterType.WATER).isEmpty()) {
            TariffPlan waterTariff = TariffPlan.builder()
                    .name("Water Standard Flat")
                    .utilityType(MeterType.WATER)
                    .pricingModel(PricingModel.FLAT)
                    .flatRate(new BigDecimal("350.00"))
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build();
            tariffPlanRepository.save(waterTariff);

            TariffPlan electricityTariff = TariffPlan.builder()
                    .name("Electricity Tiered")
                    .utilityType(MeterType.ELECTRICITY)
                    .pricingModel(PricingModel.TIERED)
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build();
            electricityTariff.getTiers().add(TariffTier.builder()
                    .tariffPlan(electricityTariff)
                    .minUnits(BigDecimal.ZERO)
                    .maxUnits(new BigDecimal("100"))
                    .ratePerUnit(new BigDecimal("120.00"))
                    .build());
            electricityTariff.getTiers().add(TariffTier.builder()
                    .tariffPlan(electricityTariff)
                    .minUnits(new BigDecimal("100"))
                    .maxUnits(null)
                    .ratePerUnit(new BigDecimal("150.00"))
                    .build());
            tariffPlanRepository.save(electricityTariff);
        }

        if (serviceChargeConfigRepository.count() == 0) {
            serviceChargeConfigRepository.save(ServiceChargeConfig.builder()
                    .name("Water Service Fee")
                    .utilityType(MeterType.WATER)
                    .amount(new BigDecimal("500.00"))
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build());
            serviceChargeConfigRepository.save(ServiceChargeConfig.builder()
                    .name("Electricity Service Fee")
                    .utilityType(MeterType.ELECTRICITY)
                    .amount(new BigDecimal("800.00"))
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build());
        }

        if (taxConfigRepository.count() == 0) {
            taxConfigRepository.save(TaxConfig.builder()
                    .name("VAT 18%")
                    .ratePercent(new BigDecimal("18.00"))
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build());
        }

        if (penaltyConfigRepository.count() == 0) {
            penaltyConfigRepository.save(PenaltyConfig.builder()
                    .name("Late Payment Penalty")
                    .graceDays(7)
                    .ratePercent(new BigDecimal("5.00"))
                    .effectiveFrom(effectiveFrom)
                    .version(1)
                    .active(true)
                    .build());
        }

        User portalUser = userRepository.findByEmail("customer@wasac.rw").orElseThrow();

        Customer customer = customerRepository.save(Customer.builder()
                .fullName("Alice Mukamana")
                .nationalId("1199887766554433")
                .email("customer@wasac.rw")
                .phone("+250788123456")
                .address("KG 15 Ave, Kigali, Rwanda")
                .status(CustomerStatus.ACTIVE)
                .portalUser(portalUser)
                .build());

        Meter waterMeter = meterRepository.save(Meter.builder()
                .meterNumber("WTR-KGL-001")
                .meterType(MeterType.WATER)
                .installationDate(LocalDate.of(2022, 3, 15))
                .status(MeterStatus.ACTIVE)
                .customer(customer)
                .build());

        Meter electricityMeter = meterRepository.save(Meter.builder()
                .meterNumber("ELC-KGL-001")
                .meterType(MeterType.ELECTRICITY)
                .installationDate(LocalDate.of(2021, 8, 20))
                .status(MeterStatus.ACTIVE)
                .customer(customer)
                .build());

        int month = LocalDate.now().getMonthValue();
        int year = LocalDate.now().getYear();

        meterReadingRepository.save(MeterReading.builder()
                .meter(waterMeter)
                .previousReading(new BigDecimal("120.500"))
                .currentReading(new BigDecimal("135.200"))
                .readingDate(LocalDate.now().minusDays(2))
                .billingMonth(month)
                .billingYear(year)
                .capturedBy(operator)
                .build());

        meterReadingRepository.save(MeterReading.builder()
                .meter(electricityMeter)
                .previousReading(new BigDecimal("4500.000"))
                .currentReading(new BigDecimal("4625.500"))
                .readingDate(LocalDate.now().minusDays(2))
                .billingMonth(month)
                .billingYear(year)
                .capturedBy(operator)
                .build());
    }
}
