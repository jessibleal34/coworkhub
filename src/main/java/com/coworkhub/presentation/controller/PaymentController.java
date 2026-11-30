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
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Registrar un pago de una reserva
    @PostMapping("/reservas/{id}/pago")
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

    // Consultar los pagos de un miembro
    @GetMapping("/miembros/{id}/pagos")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<List<PaymentResponse>> getMemberPayments(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isMember = isMember(authentication);

        List<PaymentResponse> payments =
                paymentService.getMemberPayments(
                        id,
                        authentication.getName(),
                        isMember
                );

        return ResponseEntity.ok(payments);
    }

    // Consultar resumen de pagos de un miembro
    @GetMapping("/miembros/{id}/pagos/resumen")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<PaymentSummaryResponse> getMemberPaymentSummary(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isMember = isMember(authentication);

        PaymentSummaryResponse summary =
                paymentService.getMemberPaymentSummary(
                        id,
                        authentication.getName(),
                        isMember
                );

        return ResponseEntity.ok(summary);
    }

    // Verificar si el usuario autenticado tiene rol MEMBER
    private boolean isMember(Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_MEMBER"));
    }
}