package com.wasac.billing.repository;

import com.wasac.billing.entity.ApprovalStatus;
import com.wasac.billing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBillIdOrderByPaymentDateDesc(Long billId);

    List<Payment> findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus approvalStatus);

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM Payment p
            WHERE p.bill.id = :billId AND p.approvalStatus = 'PENDING_APPROVAL'
            """)
    BigDecimal sumPendingApprovalAmountByBillId(@Param("billId") Long billId);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.bill.customer.id = :customerId
              AND p.approvalStatus = :approvalStatus
            ORDER BY p.paymentDate DESC
            """)
    List<Payment> findByCustomerIdAndApprovalStatus(
            @Param("customerId") Long customerId,
            @Param("approvalStatus") ApprovalStatus approvalStatus);

    long countByApprovalStatus(ApprovalStatus approvalStatus);
}
