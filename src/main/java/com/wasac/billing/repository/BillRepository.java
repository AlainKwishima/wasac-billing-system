package com.wasac.billing.repository;

import com.wasac.billing.entity.ApprovalStatus;
import com.wasac.billing.entity.Bill;
import com.wasac.billing.entity.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByMeterIdAndBillingYearAndBillingMonth(Long meterId, Integer year, Integer month);
    Optional<Bill> findByMeterIdAndBillingYearAndBillingMonth(Long meterId, Integer year, Integer month);
    List<Bill> findByCustomerIdOrderByBillingYearDescBillingMonthDesc(Long customerId);

    List<Bill> findByCustomerIdAndApprovalStatusOrderByBillingYearDescBillingMonthDesc(
            Long customerId, ApprovalStatus approvalStatus);

    List<Bill> findByApprovalStatusOrderByGeneratedAtDesc(ApprovalStatus approvalStatus);

    long countByStatus(BillStatus status);

    long countByApprovalStatus(ApprovalStatus approvalStatus);

    @Query("SELECT COALESCE(SUM(b.amountPaid), 0) FROM Bill b WHERE b.billingYear = :year AND b.billingMonth = :month")
    BigDecimal sumAmountPaidForPeriod(@Param("year") int year, @Param("month") int month);

    @Query("""
            SELECT b FROM Bill b
            WHERE b.customer.id = :customerId
              AND b.dueDate < CURRENT_DATE
              AND b.approvalStatus = 'APPROVED'
              AND b.status IN ('PENDING', 'PARTIAL')
            ORDER BY b.dueDate ASC
            """)
    List<Bill> findOverdueByCustomerId(@Param("customerId") Long customerId);
}
