package com.digital.library.repository;

import com.digital.library.entity.Membership;
import com.digital.library.enums.MembershipStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByStudentId(Long studentId);

    List<Membership> findBySeatId(Long seatId);

    List<Membership> findByMembershipStatus(MembershipStatus membershipStatus);

    boolean existsBySeat_IdAndMembershipStatus(
            Long seatId, MembershipStatus membershipStatus);

    List<Membership> findByMembershipStatusAndExpiryDateBefore(
            MembershipStatus membershipStatus, java.time.LocalDate date);

    List<Membership> findByStudent_IdOrderByStartDateDesc(Long studentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Membership m WHERE m.id = :membershipId")
    Optional<Membership> findByIdForUpdate(
            @Param("membershipId") Long membershipId
    );

    //This will count active memberships.
    long countByMembershipStatus(
            MembershipStatus membershipStatus);


    //this query to calculate outstanding fees:
    //This query calculates the pending balance for every membership in one database query.
    @Query(value = """
       SELECT COALESCE(
              SUM(m.total_fee - COALESCE(p.total_paid,0)),0
       )
              FROM memberships m
                     LEFT JOIN(
                            SELECT membership_id,SUM(amount) AS total_paid
                                   FROM payments
                            WHERE payment_status ='SUCCESS'
                                   GROUP BY membership_id
                            ) p ON p.membership_id= m.id""",
            nativeQuery = true)
    BigDecimal getTotalPendingFees();
}
