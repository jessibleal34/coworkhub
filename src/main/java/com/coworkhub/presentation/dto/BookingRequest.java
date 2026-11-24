
package com.coworkhub.presentation.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookingRequest(

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDateTime startTime,

        @NotNull(message = "La fecha de finalización es obligatoria")
        LocalDateTime endTime,

        @NotNull(message = "El número de asistentes es obligatorio")
        @Min(value = 1, message = "Debe haber al menos un asistente")
        Integer attendees,

        @NotNull(message = "El ID de la sala es obligatorio")
        Long roomId,

        @NotNull(message = "El ID del miembro es obligatorio")
        Long memberId

) {}

