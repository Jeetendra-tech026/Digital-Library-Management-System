package com.digital.library.dto.request;

import com.digital.library.enums.MembershipPlan;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MembershipRequestDto {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Seat ID is required")
    private Long seatId;

    @NotNull(message = "Membership plan is required")
    private MembershipPlan membershipPlan;

}
