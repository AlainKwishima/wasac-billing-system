package com.wasac.billing.service.impl;

import com.wasac.billing.dto.AuthRequest;
import com.wasac.billing.dto.AuthResponse;
import com.wasac.billing.dto.RegisterRequest;
import com.wasac.billing.dto.RegisterResponse;
import com.wasac.billing.dto.ForgotPasswordRequest;
import com.wasac.billing.dto.ResendVerificationRequest;
import com.wasac.billing.dto.ResetPasswordRequest;
import com.wasac.billing.dto.VerifyEmailRequest;
import com.wasac.billing.service.PasswordResetService;
import com.wasac.billing.entity.Role;
import com.wasac.billing.entity.User;
import com.wasac.billing.entity.Customer;
import com.wasac.billing.entity.CustomerStatus;
import com.wasac.billing.entity.NotificationType;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.mapper.UserMapper;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.RoleRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.security.JwtService;
import com.wasac.billing.service.AuthService;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.service.NotificationService;
import com.wasac.billing.service.VerificationService;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final VerificationService verificationService;
    private final NotificationService notificationService;
    private final PasswordResetService passwordResetService;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = ValidationSupport.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new AppValidationException("Email already exists");
        }
        if (customerRepository.existsByEmail(email)) {
            throw new AppValidationException("A customer with this email already exists");
        }
        String nationalId = request.nationalId().trim();
        if (customerRepository.existsByNationalId(nationalId)) {
            throw new AppValidationException("A customer with this national ID already exists");
        }

        Role role = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: CUSTOMER"));

        User user = User.builder()
                .firstName(ValidationSupport.requireTrimmed(request.firstName(), "First name"))
                .lastName(ValidationSupport.requireTrimmed(request.lastName(), "Last name"))
                .email(email)
                .phone(ValidationSupport.requireTrimmed(request.phone(), "Phone number"))
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .emailVerified(false)
                .active(true)
                .build();

        user = userRepository.save(user);

        Customer customer = Customer.builder()
                .fullName(ValidationSupport.requireTrimmed(request.firstName(), "First name") + " "
                        + ValidationSupport.requireTrimmed(request.lastName(), "Last name"))
                .nationalId(nationalId)
                .email(email)
                .phone(ValidationSupport.requireTrimmed(request.phone(), "Phone number"))
                .address(ValidationSupport.requireTrimmed(request.address(), "Address"))
                .status(CustomerStatus.ACTIVE)
                .portalUser(user)
                .build();
        customerRepository.save(customer);

        verificationService.sendVerificationCode(user);

        return new RegisterResponse(
                user.getEmail(),
                "Registration successful. Your customer profile has been created. Enter the verification code sent to your email.",
                true
        );
    }

    @Override
    @Transactional
    public AuthResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new AppValidationException("No account found for this email"));

        verificationService.verifyCode(user, request.code());
        userRepository.save(user);

        emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());
        notificationService.notifyUser(
                user,
                "Account verified",
                "Your email has been verified. You now have full access to IMS.",
                NotificationType.ACCOUNT_VERIFICATION
        );

        String jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken, userMapper.toDto(user));
    }

    @Override
    @Transactional
    public void resendVerification(ResendVerificationRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new AppValidationException("No account found for this email"));

        if (user.isEmailVerified()) {
            throw new AppValidationException("Email is already verified. You can sign in.");
        }

        verificationService.sendVerificationCode(user);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        String email = request.email().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (DisabledException e) {
            throw new AppValidationException("Your account is deactivated. Contact an administrator.");
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isEmailVerified()) {
            throw new AppValidationException(
                    "Please verify your email before signing in. Check your inbox for the verification code."
            );
        }

        String jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken, userMapper.toDto(user));
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        passwordResetService.requestPasswordReset(request.email());
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
    }
}
