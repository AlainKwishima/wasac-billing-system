package com.wasac.billing.service.impl;

import com.wasac.billing.dto.ResetPasswordRequest;
import com.wasac.billing.entity.PasswordResetToken;
import com.wasac.billing.entity.User;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.repository.PasswordResetTokenRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.service.PasswordResetService;
import com.wasac.billing.validation.ValidationSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${billing.password-reset.expiration-minutes:60}")
    private int expirationMinutes;

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        String normalized = ValidationSupport.normalizeEmail(email);
        userRepository.findByEmail(normalized).ifPresent(user -> {
            if (!user.isActive()) {
                return;
            }
            String token = UUID.randomUUID().toString().replace("-", "");
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .token(token)
                    .user(user)
                    .expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
                    .used(false)
                    .build();
            tokenRepository.save(resetToken);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), token, expirationMinutes);
            log.info("Password reset requested for {}", normalized);
        });
        // Always succeed from caller perspective (no email enumeration)
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = tokenRepository
                .findByTokenAndUsedFalse(request.token().trim())
                .orElseThrow(() -> new AppValidationException("Invalid or expired reset link. Request a new one."));

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AppValidationException("Reset link has expired. Request a new password reset.");
        }

        User user = resetToken.getUser();
        if (!user.isActive()) {
            throw new AppValidationException("This account is deactivated.");
        }

        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }
}
