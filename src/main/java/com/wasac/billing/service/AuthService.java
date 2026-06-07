package com.wasac.billing.service;

import com.wasac.billing.dto.AuthRequest;
import com.wasac.billing.dto.AuthResponse;
import com.wasac.billing.dto.RegisterRequest;
import com.wasac.billing.dto.RegisterResponse;
import com.wasac.billing.dto.ForgotPasswordRequest;
import com.wasac.billing.dto.ResendVerificationRequest;
import com.wasac.billing.dto.ResetPasswordRequest;
import com.wasac.billing.dto.VerifyEmailRequest;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
    AuthResponse verifyEmail(VerifyEmailRequest request);
    void resendVerification(ResendVerificationRequest request);
    AuthResponse login(AuthRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
