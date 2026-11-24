
package com.coworkhub.business.impl;

import com.coworkhub.business.service.AvailabilityService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AvailabilityServiceImpl implements AvailabilityService {

    private final RoomRepository roomRepository;

    public AvailabilityServiceImpl(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public List<Room> findAvailableRooms(
            Long locationId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Integer minimumCapacity,
            List<Long> equipmentIds) {

        if (locationId == null || date == null ||
                startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Location, date and times are required");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        LocalDateTime startDateTime =
                LocalDateTime.of(date, startTime);

        LocalDateTime endDateTime =
                LocalDateTime.of(date, endTime);

        if (!startDateTime.isAfter(LocalDateTime.now().plusHours(1))) {
            throw new IllegalArgumentException(
                    "Bookings require at least one hour advance");
        }

        List<Long> filters = equipmentIds == null ||
                equipmentIds.isEmpty()
                ? List.of(-1L)
                : equipmentIds;

        boolean filterEquipment =
                equipmentIds != null && !equipmentIds.isEmpty();

        return roomRepository.findAvailableRooms(
                locationId,
                minimumCapacity == null ? 1 : minimumCapacity,
                startTime,
                endTime,
                startDateTime,
                endDateTime,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED),
                filterEquipment,
                filters,
                filterEquipment ? filters.size() : 0
        );
    }
}