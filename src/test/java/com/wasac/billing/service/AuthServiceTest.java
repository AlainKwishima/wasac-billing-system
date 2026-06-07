package com.wasac.billing.service;

import com.wasac.billing.dto.RegisterRequest;
import com.wasac.billing.dto.RegisterResponse;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.Role;
import com.wasac.billing.entity.User;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.RoleRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private com.wasac.billing.mapper.UserMapper userMapper;

    @Mock
    private com.wasac.billing.security.JwtService jwtService;

    @Mock
    private EmailService emailService;

    @Mock
    private VerificationService verificationService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private com.wasac.billing.service.PasswordResetService passwordResetService;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private Role role;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "John",
                "Doe",
                "john@example.com",
                "1199887766554433",
                "+250788123456",
                "Kigali, Rwanda",
                "password123"
        );
        role = Role.builder().id(1L).name("CUSTOMER").build();
    }

    @Test
    void testRegister_Success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.existsByNationalId(anyString())).thenReturn(false);
        when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertTrue(response.requiresVerification());
        assertEquals("john@example.com", response.email());
        verify(userRepository, times(1)).save(any(User.class));
        verify(customerRepository, times(1)).save(any(Customer.class));
        verify(verificationService, times(1)).sendVerificationCode(any(User.class));
        verify(emailService, never()).sendWelcomeEmail(anyString(), anyString());
    }

    @Test
    void testRegister_EmailExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(AppValidationException.class, () -> authService.register(registerRequest));

        verify(userRepository, never()).save(any(User.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
