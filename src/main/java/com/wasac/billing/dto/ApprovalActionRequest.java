package com.wasac.billing.dto;

import jakarta.validation.constraints.Size;

public record ApprovalActionRequest(
        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason
) {}
