package com.wasac.billing.repository;

import com.wasac.billing.entity.EmailVerification;
import com.wasac.billing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    Optional<EmailVerification> findTopByUserAndCodeAndUsedFalseOrderByCreatedAtDesc(
            User user, String code);

    @Modifying
    @Query("UPDATE EmailVerification v SET v.used = true WHERE v.user = :user AND v.used = false")
    void invalidateAllForUser(@Param("user") User user);

    Optional<EmailVerification> findTopByUserOrderByCreatedAtDesc(User user);

    long countByUserAndCreatedAtAfter(User user, LocalDateTime after);
}
