
package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Set;

import com.coworkhub.persistence.entity.RoomType;

public record RoomResponse(

        Long id,
        String name,
        RoomType type,
        Integer capacity,
        BigDecimal hourlyRate,
        Boolean active,
        Long locationId,
        String locationName,
        Set<Long> equipmentIds,
        Set<String> equipmentNames

) {}

