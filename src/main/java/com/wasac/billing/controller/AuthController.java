package com.wasac.billing.controller;

import com.wasac.billing.dto.AuthRequest;
import com.wasac.billing.dto.AuthResponse;
import com.wasac.billing.dto.RegisterRequest;
import com.wasac.billing.dto.RegisterResponse;
import com.wasac.billing.dto.ForgotPasswordRequest;
import com.wasac.billing.dto.ResendVerificationRequest;
import com.wasac.billing.dto.ResetPasswordRequest;
import com.wasac.billing.dto.VerifyEmailRequest;
import com.wasac.billing.service.AuthService;
import com.wasac.billing.util.ApiResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login, verification, and password reset")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user account", description = "Creates a CUSTOMER account; email verification required before login.")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Registration initiated. Please verify your email.", authService.register(request))
        );
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email with OTP code")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Email verified successfully", authService.verifyEmail(request))
        );
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification code")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {
        authService.resendVerification(request);
        return ResponseEntity.ok(ApiResponse.success("Verification code sent", null));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and obtain JWT token", description = "Use the returned token as Bearer authorization for all protected endpoints.")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(request)));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset email")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.success(
                "If an account exists for that email, a password reset link has been sent.",
                null
        ));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using token from email")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully. You can sign in now.", null));
    }
}
