package com.coworkhub.persistence.repository;

import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Room;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
boolean existsByNameAndLocation_Id(String name, Long locationId);

boolean existsByNameAndLocation_IdAndIdNot(
        String name, Long locationId, Long id);
        boolean existsByLocation_Id(Long locationId);
        boolean existsByEquipment_Id(Long equipmentId);

@Query("""
    SELECT DISTINCT r
    FROM Room r
    JOIN r.location l
    WHERE l.id = :locationId
      AND r.active = true
      AND r.capacity >= :minimumCapacity
      AND l.openingTime <= :startTime
      AND l.closingTime >= :endTime
      AND NOT EXISTS (
          SELECT b.id
          FROM Booking b
          WHERE b.room = r
            AND b.status IN :statuses
            AND b.startTime < :endDateTime
            AND b.endTime > :startDateTime
      )
      AND (
          :filterEquipment = false
          OR (
              SELECT COUNT(DISTINCT e.id)
              FROM Room r2
              JOIN r2.equipment e
              WHERE r2 = r
                AND e.id IN :equipmentIds
          ) = :equipmentCount
      )
    """)
List<Room> findAvailableRooms(
        @Param("locationId") Long locationId,
        @Param("minimumCapacity") Integer minimumCapacity,
        @Param("startTime") LocalTime startTime,
        @Param("endTime") LocalTime endTime,
        @Param("startDateTime") LocalDateTime startDateTime,
        @Param("endDateTime") LocalDateTime endDateTime,
        @Param("statuses") List<BookingStatus> statuses,
        @Param("filterEquipment") boolean filterEquipment,
        @Param("equipmentIds") List<Long> equipmentIds,
        @Param("equipmentCount") long equipmentCount
);

}
