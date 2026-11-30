package com.coworkhub.persistence.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
boolean existsByRoom_Id(Long roomId);

@Query("""
    SELECT COUNT(b) > 0
    FROM Booking b
    WHERE b.room.id = :roomId
      AND b.status IN :statuses
      AND b.startTime < :endTime
      AND b.endTime > :startTime
    """)
boolean existsOverlappingBooking(
        @Param("roomId") Long roomId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("statuses") List<BookingStatus> statuses
);
long countByMember_IdAndStatusInAndStartTimeAfter(
        Long memberId,
        List<BookingStatus> statuses,
        LocalDateTime dateTime
);
List<Booking> findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatusIn(
        Long memberId,
        LocalDateTime start,
        LocalDateTime end,
        List<BookingStatus> statuses
);
List<Booking> findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatus(
        Long memberId,
        LocalDateTime start,
        LocalDateTime end,
        BookingStatus status
);
Optional<Booking> findById(Long id);
}
