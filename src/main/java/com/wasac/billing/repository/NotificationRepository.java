package com.wasac.billing.repository;

import com.wasac.billing.entity.Notification;
import com.wasac.billing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    long countByUserAndReadFalse(User user);

    List<Notification> findByUserAndReadFalseOrderByCreatedAtDesc(User user);
}
