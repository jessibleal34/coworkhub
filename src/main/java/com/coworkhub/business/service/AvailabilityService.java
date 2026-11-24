
package com.coworkhub.business.service;

import com.coworkhub.persistence.entity.Room;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AvailabilityService {

    List<Room> findAvailableRooms(
            Long locationId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Integer minimumCapacity,
            List<Long> equipmentIds
    );
}

