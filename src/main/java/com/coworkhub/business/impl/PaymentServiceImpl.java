package com.coworkhub.business.impl;

import com.coworkhub.business.service.PaymentService;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;

import com.coworkhub.presentation.dto.PaymentResponse;
import com.coworkhub.presentation.dto.PaymentSummaryResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final MemberRepository memberRepository;
    private final Clock clock;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            MemberRepository memberRepository,
            Clock clock) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.memberRepository = memberRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PaymentResponse payBooking(
            Long bookingId,
            PaymentMethod method,
            String username) {

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                new IllegalArgumentException("Reserva no encontrada")
            );

        // Verificar que la reserva pertenece al usuario autenticado.
        verifyOwnership(booking.getMember().getId(), username);

        // EX-01: solo reservas completadas.
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalStateException(
                "EX-01: Solo se pueden pagar reservas COMPLETED"
            );
        }

        // EX-02: una reserva solo puede pagarse una vez.
        if (paymentRepository.existsByBooking_Id(bookingId)) {
            throw new IllegalStateException(
                "EX-02: La reserva ya tiene un pago registrado"
            );
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(method);
        payment.setAmount(booking.getTotalCost());
        payment.setCreatedAt(LocalDateTime.now(clock));

        Payment saved = paymentRepository.save(payment);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMemberPayments(
            Long memberId,
            String username) {

        memberRepository.findById(memberId)
            .orElseThrow(() ->
                new IllegalArgumentException("Miembro no encontrado")
            );

        verifyOwnership(memberId, username);

        return paymentRepository.findAllByMemberId(memberId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentSummaryResponse getMemberPaymentSummary(
            Long memberId,
            String username) {

        memberRepository.findById(memberId)
            .orElseThrow(() ->
                new IllegalArgumentException("Miembro no encontrado")
            );

        verifyOwnership(memberId, username);

        Long quantity =
            paymentRepository.countPaymentsByMemberId(memberId);

        BigDecimal total =
            paymentRepository.sumPaymentsByMemberId(memberId);

        return new PaymentSummaryResponse(
            memberId,
            quantity,
            total
        );
    }

    private void verifyOwnership(Long memberId, String username) {

        Member member = memberRepository
            .findByUserAccount_Username(username)
            .orElseThrow(() ->
                new AccessDeniedException("El usuario no tiene un miembro asociado")
            );

        if (!member.getId().equals(memberId)) {
            throw new AccessDeniedException(
                "No tienes permiso para consultar este recurso"
            );
        }
    }

    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
            payment.getId(),
            payment.getBooking().getId(),
            payment.getMethod(),
            payment.getAmount(),
            payment.getCreatedAt(),
            payment.setCreatedAt(LocalDateTime.now(clock));
        )
    }
}
