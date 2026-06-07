package com.wasac.billing.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface EmailService {
    void sendWelcomeEmail(String toEmail, String firstName);
    void sendVerificationCodeEmail(String toEmail, String firstName, String code, int expirationMinutes);
    void sendTransactionConfirmationEmail(String toEmail, String firstName, String resourceName, String status);
    void sendBillPaymentConfirmationEmail(String toEmail, String customerName, String billPeriod, BigDecimal amount);
    void sendBillGeneratedEmail(String toEmail, String customerName, String billPeriod, BigDecimal totalAmount, LocalDate dueDate);
    void sendAccountStatusEmail(String toEmail, String firstName, boolean active);
    void sendRoleChangeEmail(String toEmail, String firstName, String newRole);
    void sendPasswordResetEmail(String toEmail, String firstName, String token, int expirationMinutes);
}
