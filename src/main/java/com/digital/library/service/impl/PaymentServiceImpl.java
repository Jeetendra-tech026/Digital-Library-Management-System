package com.digital.library.service.impl;

import com.digital.library.dto.request.PaymentRequestDto;
import com.digital.library.dto.response.PaymentResponseDto;
import com.digital.library.dto.response.PaymentSummaryResponseDto;
import com.digital.library.entity.Membership;
import com.digital.library.entity.Payment;
import com.digital.library.enums.FeeStatus;
import com.digital.library.enums.PaymentStatus;
import com.digital.library.repository.MembershipRepository;
import com.digital.library.repository.PaymentRepository;
import com.digital.library.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final MembershipRepository membershipRepository;

    @Override
    @Transactional
    public PaymentResponseDto recordPayment(PaymentRequestDto requestDto) {

        //1. Lock and fetch membership
        Membership membership = membershipRepository
                .findByIdForUpdate(requestDto.getMembershipId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Membership not found ID: " + requestDto.getMembershipId()
                        ));


        //2. Get total successful payments
        BigDecimal totalPaid = paymentRepository.getTotalPaidAmount(
                membership.getId(),
                PaymentStatus.SUCCESS
        );

        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }


        //3. Calculate pending balance
        BigDecimal pendingBalance =
                membership.getTotalFee().subtract(totalPaid);

        if (pendingBalance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Membership fee is already fully paid");
        }


        //4. Validate Payment amount
        if (requestDto.getAmount().compareTo(pendingBalance) > 0) {
            throw new IllegalArgumentException("Payment amount cannot pending balance :"
                    + pendingBalance);
        }


        //5. create payment transaction
        Payment payment = new Payment();

        payment.setMembership(membership);
        payment.setAmount(requestDto.getAmount());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentMethod(requestDto.getPaymentMethod());


        //for this version, we record only confirm successful payments.
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        Payment savedPayment = paymentRepository.save(payment);

        //6. Calculate updated balance
        BigDecimal updatedTotalPaid = totalPaid.add(
                savedPayment.getAmount()
        );

        BigDecimal updatedPendingBalance =
                membership.getTotalFee().subtract(updatedTotalPaid);

        //7. updat memberShip fee status
        if (updatedPendingBalance.compareTo(BigDecimal.ZERO) == 0) {

            membership.setFeeStatus(FeeStatus.PAID);
        } else {
            membership.setFeeStatus(FeeStatus.PENDING);
        }

        membershipRepository.save(membership);

        //8. Return payment response
        return mapToResponseDto(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentHistory(Long membershipId) {

        if (!membershipRepository.existsById(membershipId)) {
            throw new IllegalArgumentException(
                    "Membership not found with ID: " + membershipId
            );
        }

        return paymentRepository
                .findByMembership_IdOrderByPaymentDateDesc(membershipId)
                .stream().map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentSummaryResponseDto getPaymentSummary(Long membershipId) {

        Membership membership = membershipRepository
                .findById(membershipId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Membership not found with ID: " + membershipId));

        BigDecimal totalPaid = paymentRepository.getTotalPaidAmount(
                membershipId, PaymentStatus.SUCCESS
        );

        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        BigDecimal pendingBalance = membership.getTotalFee().subtract(totalPaid);


        PaymentSummaryResponseDto response = new PaymentSummaryResponseDto();

        response.setMembershipId(membershipId);
        response.setTotalFee(membership.getTotalFee());
        response.setTotalPaid(totalPaid);
        response.setPendingBalance(pendingBalance);
        response.setFeeStatus(membership.getFeeStatus());


        return response;
    }


    //Entity to Response DTO conversion
    private PaymentResponseDto mapToResponseDto(Payment payment) {

        PaymentResponseDto response= new PaymentResponseDto();

        response.setId(payment.getId());
        response.setMembershipId(payment.getMembership().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentDate(payment.getPaymentDate());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());


        return response;

    }

}
