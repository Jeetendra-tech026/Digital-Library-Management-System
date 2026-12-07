package com.digital.library.service.impl;

import com.digital.library.dto.response.DashboardResponseDto;
import com.digital.library.entity.Payment;
import com.digital.library.enums.MembershipStatus;
import com.digital.library.enums.PaymentStatus;
import com.digital.library.enums.SeatStatus;
import com.digital.library.repository.MembershipRepository;
import com.digital.library.repository.PaymentRepository;
import com.digital.library.repository.SeatRepository;
import com.digital.library.repository.StudentRepository;
import com.digital.library.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {


    private final SeatRepository seatRepository;
    private final StudentRepository studentRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;

    @Override
    public DashboardResponseDto getDashboardSummary() {

        DashboardResponseDto response = new DashboardResponseDto();

        //Total seats
        response.setTotalSeats(seatRepository.count());

        //Occupied seats
        response.setOccupiedSeats(
                seatRepository.countByStatus(SeatStatus.OCCUPIED)
        );


        //Available seats
        response.setAvailableSeats(
                seatRepository.countByStatus(SeatStatus.AVAILABLE)
        );

        //Maintenance seats
        response.setMaintenanceSeats(
                seatRepository.countByStatus(SeatStatus.MAINTENANCE)
        );

        //Total registered students
        response.setTotalStudents(studentRepository.count());

        //Active memberships
        response.setActiveMemberships(
                membershipRepository.countByMembershipStatus(
                        MembershipStatus.ACTIVE
                )
        );

        //Total successful payments
        response.setTotalFeesCollected(
                paymentRepository.getTotalCollectedAmount(
                        PaymentStatus.SUCCESS
                )
        );

        //Total pending fees
        response.setPendingFees(
                membershipRepository.getTotalPendingFees()
        );
        return response;
    }
}
