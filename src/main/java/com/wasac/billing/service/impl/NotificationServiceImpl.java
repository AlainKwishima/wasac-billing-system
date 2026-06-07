package com.wasac.billing.service.impl;

import com.wasac.billing.dto.NotificationDto;
import com.wasac.billing.entity.Notification;
import com.wasac.billing.entity.NotificationType;
import com.wasac.billing.entity.User;
import com.wasac.billing.exception.ResourceNotFoundException;
import com.wasac.billing.repository.NotificationRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.security.CurrentUserService;
import com.wasac.billing.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public NotificationDto notifyUser(
            User user, String title, String message, NotificationType type) {
        return notifyUser(user, title, message, type, null, null);
    }

    @Override
    @Transactional
    public NotificationDto notifyUser(
            User user,
            String title,
            String message,
            NotificationType type,
            String referenceType,
            Long referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .read(false)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .build();
        return toDto(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void notifyAdmins(String title, String message, NotificationType type) {
        userRepository.findAll().stream()
                .filter(u -> u.getRole() != null && "ADMIN".equals(u.getRole().getName()))
                .forEach(admin -> notifyUser(admin, title, message, type));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getMyNotifications() {
        User current = currentUserService.getCurrentUser();
        return notificationRepository.findByUserOrderByCreatedAtDesc(current).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countByUserAndReadFalse(currentUserService.getCurrentUser());
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(Long id) {
        User current = currentUserService.getCurrentUser();
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(current.getId())) {
            throw new ResourceNotFoundException("Notification not found");
        }
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
        }
        return toDto(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User current = currentUserService.getCurrentUser();
        List<Notification> unread = notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(current);
        LocalDateTime now = LocalDateTime.now();
        unread.forEach(n -> {
            n.setRead(true);
            n.setReadAt(now);
        });
        notificationRepository.saveAll(unread);
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getTitle(),
                n.getMessage(),
                n.getType(),
                n.isRead(),
                n.getReferenceType(),
                n.getReferenceId(),
                n.getCreatedAt(),
                n.getReadAt()
        );
    }
}
