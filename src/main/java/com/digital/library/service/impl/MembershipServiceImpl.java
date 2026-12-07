package com.digital.library.service.impl;

import com.digital.library.dto.request.MembershipRequestDto;
import com.digital.library.dto.response.MembershipResponseDto;
import com.digital.library.entity.Membership;
import com.digital.library.entity.Seat;
import com.digital.library.entity.Student;
import com.digital.library.enums.FeeStatus;
import com.digital.library.enums.MembershipPlan;
import com.digital.library.enums.MembershipStatus;
import com.digital.library.enums.SeatStatus;
import com.digital.library.repository.MembershipRepository;
import com.digital.library.repository.SeatRepository;
import com.digital.library.repository.StudentRepository;
import com.digital.library.service.MembershipService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class MembershipServiceImpl implements MembershipService {

    private final MembershipRepository membershipRepository;
    private final StudentRepository studentRepository;
    private final SeatRepository seatRepository;

    @Override
    @Transactional
    public MembershipResponseDto createMembership(MembershipRequestDto membershipRequestDto) {

        //1. Find Student
        Student student = studentRepository.findById(
                        membershipRequestDto.getStudentId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found with id: " + membershipRequestDto.getStudentId())
                );

        //2. Lock and find Seat
        Seat seat = seatRepository.findByIdForUpdate(
                        membershipRequestDto.getSeatId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Seat not found with id: " + membershipRequestDto.getSeatId()));


        //3. Check if Seat is Available
        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new IllegalArgumentException("Seat is not available for reservation. Current status: " + seat.getStatus());
        }

        //4. Check existing active membership for the student
        boolean alreadyAssigned =
                membershipRepository
                        .existsBySeat_IdAndMembershipStatus(
                                seat.getId(), MembershipStatus.ACTIVE
                        );

        if (alreadyAssigned) {
            throw new IllegalArgumentException("Seat already assigned to another student. Seat ID: " + seat.getId());
        }

        //5. calculate membership end date based on duration
        LocalDate startDate = LocalDate.now();

        LocalDate expirationDate = calculateExpirationDate(startDate, membershipRequestDto.getMembershipPlan());

        //6. Create Membership entity
        Membership membership = new Membership();

        membership.setStudent(student);
        membership.setSeat(seat);
        membership.setMembershipPlan(membershipRequestDto.getMembershipPlan());
        membership.setTotalFee(calculatedTotalFee(membershipRequestDto.getMembershipPlan()));
        membership.setStartDate(startDate);
        membership.setExpiryDate(expirationDate);

        membership.setFeeStatus(FeeStatus.PENDING);
        membership.setMembershipStatus(MembershipStatus.ACTIVE);

        //7. save membership
        Membership savedMembership = membershipRepository.save(membership);

        //8. Update Seat status to OCCUPIED
        seat.setStatus(SeatStatus.OCCUPIED);

        seatRepository.save(seat);

        return mapToResponseDto(savedMembership);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipResponseDto getMembershipById(Long membershipId) {

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Membership not found with id: " + membershipId));

        return mapToResponseDto(membership);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipResponseDto> getAllMemberships() {

        return membershipRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipResponseDto> getMembershipsByStudentId(Long studentId) {

        if(! studentRepository.existsById(studentId)) {
            throw  new IllegalArgumentException(("Student not found with id: " + studentId));
        }

        return membershipRepository
                .findByStudent_IdOrderByStartDateDesc(studentId)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    //calculate expiration date based on membership plan
    private LocalDate calculateExpirationDate(
            LocalDate startDate, MembershipPlan membershipPlan){

        return switch (membershipPlan) {

            case MONTHLY -> startDate.plusMonths(1);

            case QUARTERLY -> startDate.plusMonths(3);

            case YEARLY -> startDate.plusYears(1);
        };
    }

    //Entity to Response DTO conversion
    private MembershipResponseDto mapToResponseDto(Membership membership) {

        MembershipResponseDto responseDto = new MembershipResponseDto();

        responseDto.setId(membership.getId());
        responseDto.setStudentId(membership.getStudent().getId());
        responseDto.setStudentName(membership.getStudent().getName());
        responseDto.setSeatNumber(membership.getSeat().getSeatNumber());
        responseDto.setMembershipPlan(membership.getMembershipPlan());
        responseDto.setStartDate(membership.getStartDate());
        responseDto.setExpiryDate(membership.getExpiryDate());
        responseDto.setFeeStatus(membership.getFeeStatus());
        responseDto.setMembershipStatus(membership.getMembershipStatus());
        responseDto.setTotalFee(membership.getTotalFee());
        return responseDto;
    }

    private BigDecimal calculatedTotalFee(
            MembershipPlan membershipPlan) {

        return switch (membershipPlan) {
            case MONTHLY -> new BigDecimal("500.00");
            case QUARTERLY -> new BigDecimal("1300.00");
            case YEARLY -> new BigDecimal("4200.00");
        };

    }
}
