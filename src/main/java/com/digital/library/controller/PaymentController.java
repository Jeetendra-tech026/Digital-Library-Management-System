package com.digital.library.controller;


import com.digital.library.dto.request.PaymentRequestDto;
import com.digital.library.dto.response.PaymentResponseDto;
import com.digital.library.dto.response.PaymentSummaryResponseDto;
import com.digital.library.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "Payment Management",
        description = "API's for recordPayment and managing payment")
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    //Record Payment
    @PostMapping
    @Operation(
            summary= "payment record",
            description = "Creates a new recordPayment record in the library"
    )
    public ResponseEntity<PaymentResponseDto> recordPayment(
            @Valid @RequestBody PaymentRequestDto paymentRequestDto) {

        PaymentResponseDto paymentResponseDto = paymentService.recordPayment(paymentRequestDto);
        return new ResponseEntity<>(paymentResponseDto, HttpStatus.CREATED);
    }

    //Get payment history for a MemberShip
    @GetMapping("/membership/{membershipId}/history")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentHistory(
            @PathVariable Long membershipId) {

        List<PaymentResponseDto> response = paymentService.getPaymentHistory(membershipId);

        return ResponseEntity.ok(response);
    }

    //Get payment summary and Pending Balance
    @GetMapping("/membership/{membershipId}/summary")
    public ResponseEntity<PaymentSummaryResponseDto> getPaymentSummary(
            @PathVariable Long membershipId) {

        PaymentSummaryResponseDto response = paymentService.getPaymentSummary(membershipId);

        return ResponseEntity.ok(response);
    }
}
