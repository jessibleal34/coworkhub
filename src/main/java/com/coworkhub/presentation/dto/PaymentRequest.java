package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(

    @NotNull(message = "El medio de pago es obligatorio")
    PaymentMethod medioPago

) {
}
