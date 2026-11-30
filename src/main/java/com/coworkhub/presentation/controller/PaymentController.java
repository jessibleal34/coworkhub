package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.PaymentService;
import com.coworkhub.presentation.dto.PaymentRequest;
import com.coworkhub.presentation.dto.PaymentResponse;
import com.coworkhub.presentation.dto.PaymentSummaryResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/reservas/{id}/pago")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<PaymentResponse> payBooking(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {

        PaymentResponse response = paymentService.payBooking(
            id,
            request.medioPago(),
            authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/miembros/{id}/pagos")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<List<PaymentResponse>> getMemberPayments(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
            paymentService.getMemberPayments(id, authentication.getName())
        );
    }

    @GetMapping("/api/miembros/{id}/pagos/resumen")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<PaymentSummaryResponse> getMemberPaymentSummary(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
            paymentService.getMemberPaymentSummary(id, authentication.getName())
        );
    }
}
