package com.wasac.billing.service;

import com.wasac.billing.entity.User;

public interface VerificationService {
    void sendVerificationCode(User user);
    void verifyCode(User user, String code);
}
