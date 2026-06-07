package com.wasac.billing.service.impl;

import com.wasac.billing.entity.EmailVerification;
import com.wasac.billing.entity.User;
import com.wasac.billing.exception.AppValidationException;
import com.wasac.billing.repository.EmailVerificationRepository;
import com.wasac.billing.service.EmailService;
import com.wasac.billing.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

    private final EmailVerificationRepository verificationRepository;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${billing.verification.code-length:6}")
    private int codeLength;

    @Value("${billing.verification.expiration-minutes:15}")
    private int expirationMinutes;

    @Value("${billing.verification.resend-cooldown-seconds:60}")
    private int resendCooldownSeconds;

    @Override
    @Transactional
    public void sendVerificationCode(User user) {
        if (user.isEmailVerified()) {
            throw new AppValidationException("Email is already verified");
        }

        LocalDateTime cooldownSince = LocalDateTime.now().minusSeconds(resendCooldownSeconds);
        if (verificationRepository.countByUserAndCreatedAtAfter(user, cooldownSince) > 0) {
            throw new AppValidationException(
                    "Please wait " + resendCooldownSeconds + " seconds before requesting a new code"
            );
        }

        verificationRepository.invalidateAllForUser(user);

        String code = generateNumericCode(codeLength);
        EmailVerification verification = EmailVerification.builder()
                .user(user)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
                .used(false)
                .build();
        verificationRepository.save(verification);

        emailService.sendVerificationCodeEmail(
                user.getEmail(),
                user.getFirstName(),
                code,
                expirationMinutes
        );
    }

    @Override
    @Transactional
    public void verifyCode(User user, String code) {
        if (user.isEmailVerified()) {
            throw new AppValidationException("Email is already verified");
        }

        String normalized = code.trim();
        EmailVerification verification = verificationRepository
                .findTopByUserAndCodeAndUsedFalseOrderByCreatedAtDesc(user, normalized)
                .orElseThrow(() -> new AppValidationException("Invalid verification code"));

        if (verification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AppValidationException("Verification code has expired. Please request a new one.");
        }

        verification.setUsed(true);
        verificationRepository.save(verification);
        verificationRepository.invalidateAllForUser(user);

        user.setEmailVerified(true);
    }

    private String generateNumericCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(secureRandom.nextInt(10));
        }
        return sb.toString();
    }
}
