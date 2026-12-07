package com.digital.library.dto.response;

import com.digital.library.enums.FeeStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentSummaryResponseDto {

    private Long membershipId;

    private BigDecimal totalFee;

    private BigDecimal totalPaid;

    private BigDecimal pendingBalance;

    private FeeStatus feeStatus;
}
