
package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.coworkhub.persistence.entity.BookingStatus;

public record BookingResponse(

        Long id,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer attendees,
        BookingStatus status,
        BigDecimal roomCost,
        BigDecimal servicesCost,
        BigDecimal totalCost,
        BigDecimal cancellationFee,
        Long roomId,
        String roomName,
        Long memberId,
        String memberName

) {}

