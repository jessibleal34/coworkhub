
package com.coworkhub.business.service;

import java.time.YearMonth;
import java.util.List;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.presentation.dto.MonthlyConsumptionResponse;

public interface BookingService {

    List<Booking> findAll();

    Booking findById(Long id);

    Booking save(Booking booking);

    void delete(Long id);
    Booking cancel(Long id);
    Booking confirm(Long id);

Booking complete(Long id);
Booking addService(Long bookingId, Long serviceId, Integer quantity);

Booking removeService(Long bookingId, Long itemId);
Booking cancel(Long id, String username);
MonthlyConsumptionResponse getMonthlyConsumption(
        Long memberId, YearMonth month);
}