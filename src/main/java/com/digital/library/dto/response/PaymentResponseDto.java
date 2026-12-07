package com.digital.library.dto.response;

import com.digital.library.enums.PaymentMethod;
import com.digital.library.enums.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
public class PaymentResponseDto {

    private Long id;
    private Long membershipId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
}
