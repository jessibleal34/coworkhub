
package com.coworkhub.business.impl;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.BookingService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

import com.coworkhub.presentation.dto.MonthlyConsumptionResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.coworkhub.persistence.entity.MemberStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import com.coworkhub.persistence.entity.BookingItem;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;


@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final AdditionalServiceRepository additionalServiceRepository;
    private final MemberRepository memberRepository;

   public BookingServiceImpl(
        BookingRepository bookingRepository,
        AdditionalServiceRepository additionalServiceRepository,
        MemberRepository memberRepository) {

    this.bookingRepository = bookingRepository;
    this.additionalServiceRepository = additionalServiceRepository;
    this.memberRepository = memberRepository;
}

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id));
    }

    @Override
    public Booking save(Booking booking) {

        // RN-01: validar datos de fecha
        if (booking.getStartTime() == null ||
                booking.getEndTime() == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required");
        }

        // RN-02: validar orden y duración
        if (!booking.getEndTime().isAfter(booking.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        if (!booking.getStartTime().toLocalDate()
                .equals(booking.getEndTime().toLocalDate())) {
            throw new IllegalArgumentException(
                    "Booking must be on the same day");
        }

        long minutes = Duration.between(
                booking.getStartTime(),
                booking.getEndTime()
        ).toMinutes();

        if (minutes < 30 || minutes > 480 || minutes % 30 != 0) {
            throw new IllegalArgumentException(
                    "Booking duration must be between 30 minutes and 8 hours, in 30-minute intervals");
        }

        // RN-03: reservar con mínimo una hora de anticipación
        if (!booking.getStartTime().isAfter(
                LocalDateTime.now().plusHours(1))) {
            throw new IllegalArgumentException(
                    "Bookings must be made at least one hour in advance");
        }

        // RN-03: validar horario de apertura de la sede
        if (booking.getRoom() == null ||
                booking.getRoom().getLocation() == null) {
            throw new IllegalArgumentException(
                    "Room and location are required");
        }

        var location = booking.getRoom().getLocation();

        if (booking.getStartTime().toLocalTime()
                .isBefore(location.getOpeningTime()) ||
                booking.getEndTime().toLocalTime()
                .isAfter(location.getClosingTime())) {
            throw new IllegalArgumentException(
                    "Booking must be within location opening hours");
        }
        // RN-04: validar sala
if (booking.getRoom() == null || !Boolean.TRUE.equals(booking.getRoom().getActive())) {
    throw new IllegalArgumentException("The room is inactive");
}

if (booking.getAttendees() == null ||
        booking.getAttendees() <= 0 ||
        booking.getAttendees() > booking.getRoom().getCapacity()) {
    throw new IllegalArgumentException("Invalid number of attendees");
}

// RN-05: validar miembro activo
if (booking.getMember() == null ||
        booking.getMember().getStatus() != MemberStatus.ACTIVE) {
    throw new IllegalArgumentException("Only active members can book");
}
// RN-06: límite de reservas activas según el plan
if (booking.getMember().getMembershipPlan() == null) {
    throw new IllegalArgumentException(
            "Member must have a membership plan");
}

int maxBookings = booking.getMember()
        .getMembershipPlan()
        .getMaxActiveBookings();

long activeBookings = bookingRepository
        .countByMember_IdAndStatusInAndStartTimeAfter(
                booking.getMember().getId(),
                List.of(
                        BookingStatus.PENDING,
                        BookingStatus.CONFIRMED
                ),
                LocalDateTime.now()
        );

if (activeBookings >= maxBookings) {
    throw new ResourceAlreadyExistsException(
            "Member has reached the maximum number of active bookings");
}
        // RN-01: evitar reservas superpuestas
        boolean overlapping =
                bookingRepository.existsOverlappingBooking(
                        booking.getRoom().getId(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        List.of(
                                BookingStatus.PENDING,
                                BookingStatus.CONFIRMED
                        )
                );

        if (overlapping) {
            throw new ResourceAlreadyExistsException(
                    "The room is already booked for this time slot");
        }
        calculateBookingCosts(booking);

        return bookingRepository.save(booking);
        
    }

    @Override
    public void delete(Long id) {
        Booking booking = findById(id);
        bookingRepository.delete(booking);
    }


private void calculateBookingCosts(Booking booking) {

    LocalDateTime monthStart = booking.getStartTime()
            .withDayOfMonth(1)
            .toLocalDate()
            .atStartOfDay();

    LocalDateTime monthEnd = monthStart.plusMonths(1);

    List<Booking> monthlyBookings =
            bookingRepository
                    .findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatusIn(
                            booking.getMember().getId(),
                            monthStart,
                            monthEnd,
                            List.of(
                                    BookingStatus.PENDING,
                                    BookingStatus.CONFIRMED,
                                    BookingStatus.COMPLETED
                            )
                    );

    long previousMinutes = monthlyBookings.stream()
            .filter(b -> b.getId() == null ||
                    !b.getId().equals(booking.getId()))
            .mapToLong(b -> java.time.Duration.between(
                    b.getStartTime(), b.getEndTime()).toMinutes())
            .sum();

    long currentMinutes = java.time.Duration.between(
            booking.getStartTime(),
            booking.getEndTime()).toMinutes();

    java.math.BigDecimal previousHours =
            java.math.BigDecimal.valueOf(previousMinutes)
                    .divide(java.math.BigDecimal.valueOf(60), 4,
                            java.math.RoundingMode.HALF_UP);

    java.math.BigDecimal currentHours =
            java.math.BigDecimal.valueOf(currentMinutes)
                    .divide(java.math.BigDecimal.valueOf(60), 4,
                            java.math.RoundingMode.HALF_UP);

    java.math.BigDecimal includedHours =
            java.math.BigDecimal.valueOf(
                    booking.getMember().getMembershipPlan()
                            .getIncludedHoursPerMonth());

    java.math.BigDecimal previousExcess =
            previousHours.subtract(includedHours)
                    .max(java.math.BigDecimal.ZERO);

    java.math.BigDecimal totalExcess =
            previousHours.add(currentHours)
                    .subtract(includedHours)
                    .max(java.math.BigDecimal.ZERO);

    java.math.BigDecimal billableHours =
            totalExcess.subtract(previousExcess);

    java.math.BigDecimal discount =
            booking.getMember().getMembershipPlan()
                    .getOverageDiscount();

    java.math.BigDecimal discountFactor =
            java.math.BigDecimal.ONE.subtract(
                    discount.divide(
                            java.math.BigDecimal.valueOf(100),
                            4,
                            java.math.RoundingMode.HALF_UP));

    java.math.BigDecimal roomCost =
            billableHours.multiply(booking.getRoom().getHourlyRate())
                    .multiply(discountFactor);

    java.math.BigDecimal servicesCost =
            java.math.BigDecimal.ZERO;

    for (var item : booking.getItems()) {
        servicesCost = servicesCost.add(
                item.getAppliedUnitPrice().multiply(
                        java.math.BigDecimal.valueOf(item.getQuantity())
                )
        );
    }

    booking.setRoomCost(roomCost);
    booking.setServicesCost(servicesCost);
    booking.setTotalCost(roomCost.add(servicesCost));
}
@Override
public Booking cancel(Long id, String username) {
    Booking booking = findById(id);

    if (booking.getMember().getUserAccount() == null ||
            !booking.getMember().getUserAccount()
                    .getUsername().equals(username)) {

        throw new org.springframework.security.access.AccessDeniedException(
                "You cannot cancel another member's booking");
    }
    if (booking.getStatus() != BookingStatus.PENDING &&
            booking.getStatus() != BookingStatus.CONFIRMED) {
        throw new IllegalArgumentException(
                "Only pending or confirmed bookings can be cancelled");
    }

    LocalDateTime now = LocalDateTime.now();

    if (!booking.getStartTime().isAfter(now)) {
        throw new IllegalArgumentException(
                "Started bookings cannot be cancelled");
    }

    long hoursUntilBooking = Duration.between(
            now, booking.getStartTime()).toHours();

    if (hoursUntilBooking < 2) {
        throw new IllegalArgumentException(
                "Bookings cannot be cancelled less than 2 hours in advance");
    }

    if (hoursUntilBooking >= 24) {
        booking.setCancellationFee(java.math.BigDecimal.ZERO);
    } else {
        booking.setCancellationFee(
                booking.getRoomCost().multiply(
                        new java.math.BigDecimal("0.50")));
    }

    booking.setStatus(BookingStatus.CANCELLED);

    return bookingRepository.save(booking);
}
    // Aquí conserva las validaciones y el cálculo de penalización
    // que ya tienes en tu método cancel.
@Override
public Booking confirm(Long id) {

    Booking booking = findById(id);

    if (booking.getStatus() != BookingStatus.PENDING) {
        throw new IllegalArgumentException(
                "Only pending bookings can be confirmed");
    }

    booking.setStatus(BookingStatus.CONFIRMED);

    return bookingRepository.save(booking);
}

@Override
public Booking complete(Long id) {

    Booking booking = findById(id);

    if (booking.getStatus() != BookingStatus.CONFIRMED) {
        throw new IllegalArgumentException(
                "Only confirmed bookings can be completed");
    }

    if (booking.getEndTime().isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException(
                "Booking cannot be completed before its end time");
    }

    booking.setStatus(BookingStatus.COMPLETED);

    return bookingRepository.save(booking);
}
@Override
public Booking addService(Long bookingId, Long serviceId, Integer quantity) {

    Booking booking = findById(bookingId);

    if (booking.getStatus() != BookingStatus.PENDING) {
        throw new IllegalArgumentException(
                "Services can only be modified in pending bookings");
    }

    if (quantity == null || quantity <= 0) {
        throw new IllegalArgumentException("Quantity must be greater than zero");
    }

    var service = additionalServiceRepository.findById(serviceId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Additional service not found"));

    BookingItem item = new BookingItem();
    item.setBooking(booking);
    item.setAdditionalService(service);
    item.setQuantity(quantity);
    item.setAppliedUnitPrice(service.getUnitPrice());

    booking.getItems().add(item);

    calculateBookingCosts(booking);

    return bookingRepository.save(booking);
}

@Override
public Booking removeService(Long bookingId, Long itemId) {

    Booking booking = findById(bookingId);

    if (booking.getStatus() != BookingStatus.PENDING) {
        throw new IllegalArgumentException(
                "Services can only be modified in pending bookings");
    }

    BookingItem item = booking.getItems().stream()
            .filter(i -> i.getId() != null && i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Booking item not found"));

    booking.getItems().remove(item);

    calculateBookingCosts(booking);

    return bookingRepository.save(booking);
}
@Override
@Transactional(readOnly = true)
public MonthlyConsumptionResponse getMonthlyConsumption(
        Long memberId, YearMonth month) {

    var member = memberRepository.findById(memberId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Member not found"));

    if (member.getMembershipPlan() == null) {
        throw new IllegalArgumentException(
                "Member has no membership plan");
    }

    var bookings = bookingRepository
            .findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatus(
                    memberId,
                    month.atDay(1).atStartOfDay(),
                    month.plusMonths(1).atDay(1).atStartOfDay(),
                    BookingStatus.COMPLETED
            );

    long minutes = bookings.stream()
            .mapToLong(b -> Duration.between(
                    b.getStartTime(), b.getEndTime()).toMinutes())
            .sum();

    BigDecimal used = BigDecimal.valueOf(minutes)
            .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

    BigDecimal included = BigDecimal.valueOf(
            member.getMembershipPlan().getIncludedHoursPerMonth());

    BigDecimal remaining = included.subtract(used)
            .max(BigDecimal.ZERO);

    BigDecimal excess = used.subtract(included)
            .max(BigDecimal.ZERO);

    return new MonthlyConsumptionResponse(
            memberId,
            month.toString(),
            included,
            used,
            remaining,
            excess
    );
}
@Override
public Booking cancel(Long id) {
    Booking booking = findById(id);

    return cancelBooking(booking);
}
private Booking cancelBooking(Booking booking) {

    if (booking.getStatus() != BookingStatus.PENDING &&
            booking.getStatus() != BookingStatus.CONFIRMED) {
        throw new IllegalArgumentException(
                "Only pending or confirmed bookings can be cancelled");
    }

    LocalDateTime now = LocalDateTime.now();

    if (!booking.getStartTime().isAfter(now)) {
        throw new IllegalArgumentException(
                "Started bookings cannot be cancelled");
    }

    long hours = Duration.between(
            now, booking.getStartTime()).toHours();

    if (hours < 2) {
        throw new IllegalArgumentException(
                "Bookings cannot be cancelled less than 2 hours in advance");
    }

    if (hours >= 24) {
        booking.setCancellationFee(java.math.BigDecimal.ZERO);
    } else {
        booking.setCancellationFee(
                booking.getRoomCost().multiply(
                        new java.math.BigDecimal("0.50")));
    }

    booking.setStatus(BookingStatus.CANCELLED);

    return bookingRepository.save(booking);
}
}



