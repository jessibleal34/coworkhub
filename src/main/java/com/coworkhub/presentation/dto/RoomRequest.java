
package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Set;

import com.coworkhub.persistence.entity.RoomType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoomRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotNull(message = "El tipo de sala es obligatorio")
        RoomType type,

        @NotNull
        @Min(value = 1, message = "La capacidad debe ser al menos 1")
        Integer capacity,

        @NotNull
        @DecimalMin(value = "0.01", message = "La tarifa debe ser mayor que cero")
        BigDecimal hourlyRate,

        Boolean active,

        @NotNull(message = "La sede es obligatoria")
        Long locationId,

        Set<Long> equipmentIds

) {}

