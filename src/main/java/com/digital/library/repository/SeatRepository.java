package com.digital.library.repository;

import com.digital.library.entity.Seat;
import com.digital.library.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    Optional<Seat> findBySeatNumber(Integer seatNumber);

    List<Seat> findByStatus(SeatStatus status);

    boolean existsBySeatNumber(Integer seatNumber);  //Prevent duplicate seat numbers.


    //- Lock a seat while assigning it, so concurrent transactions cannot
    // both proceed with an unlocked read.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select s from Seat s where s.id = :seatId")
    Optional<Seat> findByIdForUpdate(@Param("seatId") Long seatId);

    //This will count seats based on their status.
    long countByStatus(SeatStatus status);
}
