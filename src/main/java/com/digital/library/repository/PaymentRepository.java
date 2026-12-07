package com.digital.library.repository;

import com.digital.library.entity.Payment;
import com.digital.library.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByMembership_Id(Long membershipId); //Get all payment transactions for a membership.

    List<Payment>findByPaymentStatus(PaymentStatus paymentStatus); //Find successful, pending, or failed payments.

    List<Payment>findByMembership_IdOrderByPaymentDateDesc(Long membershipId); //Get payment history, newest first.


    @Query("SELECT COALESCE(SUM(p.amount),0) FROM Payment p WHERE p.membership.id =:membershipId AND p.paymentStatus =:paymentStatus")
    BigDecimal getTotalPaidAmount(
            @Param("membershipId")Long membershipId,
            @Param("paymentStatus") PaymentStatus paymentStatus
    );

    @Query("""
SELECT COALESCE(SUM(p.amount),0)
FROM Payment p
WHERE p.paymentStatus = :paymentStatus""")
    BigDecimal getTotalCollectedAmount(
            @Param("paymentStatus")PaymentStatus paymentStatus
    );
}
