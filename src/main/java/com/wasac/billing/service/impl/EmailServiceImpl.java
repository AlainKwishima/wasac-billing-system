package com.wasac.billing.service.impl;

import com.wasac.billing.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendWelcomeEmail(String toEmail, String firstName) {
        String subject = "Welcome to IMS!";
        String htmlContent = "<h1>Welcome, " + firstName + "!</h1><p>Your email is verified. Thank you for joining our Institution Management System.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
    }

    @Override
    public void sendVerificationCodeEmail(String toEmail, String firstName, String code, int expirationMinutes) {
        String subject = "Verify your IMS account";
        String htmlContent = "<h1>Hello, " + firstName + "</h1>"
                + "<p>Your verification code is:</p>"
                + "<p style=\"font-size:28px;font-weight:bold;letter-spacing:4px;\">" + code + "</p>"
                + "<p>This code expires in " + expirationMinutes + " minutes.</p>"
                + "<p>If you did not register, please ignore this email.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
        log.info("Verification code for {}: {} (expires in {} min)", toEmail, code, expirationMinutes);
    }

    @Override
    public void sendAccountStatusEmail(String toEmail, String firstName, boolean active) {
        String subject = active ? "Your IMS account is active" : "Your IMS account has been deactivated";
        String htmlContent = "<h1>Hello, " + firstName + "</h1><p>Your account status is now: <strong>"
                + (active ? "Active" : "Inactive") + "</strong>.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
    }

    @Override
    public void sendRoleChangeEmail(String toEmail, String firstName, String newRole) {
        String subject = "Your IMS role has been updated";
        String htmlContent = "<h1>Hello, " + firstName + "</h1><p>Your role is now: <strong>" + newRole + "</strong>.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String firstName, String token, int expirationMinutes) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        String subject = "Reset your IMS password";
        String htmlContent = "<h1>Hello, " + firstName + "</h1>"
                + "<p>We received a request to reset your password.</p>"
                + "<p><a href=\"" + resetLink + "\" style=\"font-weight:bold;\">Reset your password</a></p>"
                + "<p>This link expires in " + expirationMinutes + " minutes.</p>"
                + "<p>If you did not request this, you can ignore this email.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
        log.info("Password reset link for {}: {}", toEmail, resetLink);
    }

    @Override
    public void sendTransactionConfirmationEmail(String toEmail, String firstName, String resourceName, String status) {
        String subject = "Transaction Update: " + resourceName;
        String htmlContent = "<h1>Hello, " + firstName + "</h1><p>The status of your transaction for <strong>" + resourceName + "</strong> is now: <strong>" + status + "</strong>.</p>";
        sendEmail(toEmail, firstName, subject, htmlContent);
    }

    @Override
    public void sendBillGeneratedEmail(String toEmail, String customerName, String billPeriod, BigDecimal totalAmount, LocalDate dueDate) {
        String subject = "Your " + billPeriod + " utility bill is ready";
        String formattedAmount = totalAmount != null ? totalAmount.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
        String htmlContent = "<h1>Hello, " + customerName + "</h1>"
                + "<p>Your utility bill for <strong>" + billPeriod + "</strong> has been generated and approved.</p>"
                + "<p>Amount due: <strong>" + formattedAmount + " FRW</strong></p>"
                + "<p>Due date: <strong>" + dueDate + "</strong></p>"
                + "<p>Please sign in to the portal to review the full bill details and make a payment.</p>";
        sendEmail(toEmail, customerName, subject, htmlContent);
    }

    @Override
    public void sendBillPaymentConfirmationEmail(String toEmail, String customerName, String billPeriod, BigDecimal amount) {
        String subject = "Your utility bill has been processed";
        String formattedAmount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
        String htmlContent = "<h1>Hello, " + customerName + "</h1>"
                + "<p>Your " + billPeriod + " utility bill of <strong>" + formattedAmount + " FRW</strong> has been successfully processed.</p>"
                + "<p>You can sign in to the portal to review the bill details and payment history.</p>";
        sendEmail(toEmail, customerName, subject, htmlContent);
    }

    private void sendEmail(String toEmail, String toName, String subject, String htmlContent) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            Map<String, Object> requestBody = new HashMap<>();
            
            Map<String, String> sender = new HashMap<>();
            sender.put("name", senderName);
            sender.put("email", senderEmail);
            requestBody.put("sender", sender);

            Map<String, String> to = new HashMap<>();
            to.put("email", toEmail);
            to.put("name", toName);
            requestBody.put("to", List.of(to));

            requestBody.put("subject", subject);
            requestBody.put("htmlContent", htmlContent);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Log instead of failing if API key is not set
            if (apiKey == null || apiKey.isBlank()
                    || "YOUR_BREVO_API_KEY_HERE".equals(apiKey)
                    || apiKey.startsWith("xkeysib-test")) {
                log.info("Mock Email Send to {}: Subject: {}", toEmail, subject);
                return;
            }

            ResponseEntity<String> response = restTemplate.postForEntity(BREVO_API_URL, request, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Email sent successfully to: {}", toEmail);
            } else {
                log.error("Failed to send email. Status code: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Error occurred while sending email to {}: {}", toEmail, e.getMessage());
        }
    }
}
