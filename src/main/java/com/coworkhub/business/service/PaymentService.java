package com.coworkhub.business.service;

import com.coworkhub.persistence.entity.PaymentMethod;
import com.coworkhub.presentation.dto.PaymentResponse;
import com.coworkhub.presentation.dto.PaymentSummaryResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse payBooking(
        Long bookingId,
        PaymentMethod method,
        String username
    );

    List<PaymentResponse> getMemberPayments(
    Long memberId,
    String username,
    boolean isMember
);

PaymentSummaryResponse getMemberPaymentSummary(
    Long memberId,
    String username,
    boolean isMember
);
}
