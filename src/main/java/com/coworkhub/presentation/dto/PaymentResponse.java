package com.coworkhub.presentation.dto;



import com.coworkhub.persistence.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long id,
    Long reservaId,
    PaymentMethod medioPago,
    BigDecimal valor,
    LocalDateTime fecha
) {
}
