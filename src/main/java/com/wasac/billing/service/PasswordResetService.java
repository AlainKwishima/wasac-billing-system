package com.wasac.billing.service;

import com.wasac.billing.dto.ResetPasswordRequest;

public interface PasswordResetService {
    void requestPasswordReset(String email);
    void resetPassword(ResetPasswordRequest request);
}
