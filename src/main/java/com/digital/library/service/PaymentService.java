package com.digital.library.service;

import com.digital.library.dto.request.PaymentRequestDto;
import com.digital.library.dto.response.PaymentResponseDto;
import com.digital.library.dto.response.PaymentSummaryResponseDto;

import java.util.List;

public interface PaymentService {

    PaymentResponseDto recordPayment(PaymentRequestDto requestDto);

    List<PaymentResponseDto> getPaymentHistory(Long membershipId);

    PaymentSummaryResponseDto getPaymentSummary(Long membershipId);
}
