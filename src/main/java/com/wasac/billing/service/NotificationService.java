package com.wasac.billing.service;

import com.wasac.billing.dto.NotificationDto;
import com.wasac.billing.entity.NotificationType;
import com.wasac.billing.entity.User;

import java.util.List;

public interface NotificationService {
    NotificationDto notifyUser(User user, String title, String message, NotificationType type);
    NotificationDto notifyUser(User user, String title, String message, NotificationType type, String referenceType, Long referenceId);
    void notifyAdmins(String title, String message, NotificationType type);
    List<NotificationDto> getMyNotifications();
    long getUnreadCount();
    NotificationDto markAsRead(Long id);
    void markAllAsRead();
}
