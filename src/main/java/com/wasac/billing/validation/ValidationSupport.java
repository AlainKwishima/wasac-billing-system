package com.wasac.billing.validation;

import com.wasac.billing.exception.AppValidationException;

import java.util.Set;

public final class ValidationSupport {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "OPERATOR", "FINANCE", "CUSTOMER");

    private ValidationSupport() {}

    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new AppValidationException("Email is required");
        }
        return email.trim().toLowerCase();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String requireTrimmed(String value, String fieldLabel) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new AppValidationException(fieldLabel + " is required");
        }
        return trimmed;
    }

    public static void validateRoleName(String roleName) {
        String role = requireTrimmed(roleName, "Role");
        if (!ALLOWED_ROLES.contains(role.toUpperCase())) {
            throw new AppValidationException("Role must be one of: ADMIN, OPERATOR, FINANCE, CUSTOMER");
        }
    }

    public static String normalizeRoleName(String roleName) {
        validateRoleName(roleName);
        return roleName.trim().toUpperCase();
    }

    public static void requirePositiveId(Long id, String fieldLabel) {
        if (id == null || id <= 0) {
            throw new AppValidationException(fieldLabel + " must be a positive number");
        }
    }
}
