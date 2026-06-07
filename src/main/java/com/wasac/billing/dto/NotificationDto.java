package com.wasac.billing.dto;

import com.wasac.billing.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String title,
        String message,
        NotificationType type,
        boolean read,
        String referenceType,
        Long referenceId,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {}
