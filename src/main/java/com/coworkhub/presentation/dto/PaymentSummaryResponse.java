package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

public record PaymentSummaryResponse(
    Long miembroId,
    Long cantidad,
    BigDecimal totalPagado
) {
}
