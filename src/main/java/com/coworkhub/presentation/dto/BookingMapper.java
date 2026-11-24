
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Booking;

public class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponse toResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getAttendees(),
                booking.getStatus(),
                booking.getRoomCost(),
                booking.getServicesCost(),
                booking.getTotalCost(),
                booking.getCancellationFee(),
                booking.getRoom().getId(),
                booking.getRoom().getName(),
                booking.getMember().getId(),
                booking.getMember().getFullName()
        );
    }
}
