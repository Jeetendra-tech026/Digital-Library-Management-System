package com.digital.library.dto.response;

import com.digital.library.enums.FeeStatus;
import com.digital.library.enums.MembershipPlan;
import com.digital.library.enums.MembershipStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;


@Setter
@Getter
public class MembershipResponseDto {

    private Long id;
    private Long studentId;
    private String studentName;
    private Integer seatNumber;
    private MembershipPlan membershipPlan;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private FeeStatus feeStatus;
    private MembershipStatus membershipStatus;

    private BigDecimal totalFee;
}
