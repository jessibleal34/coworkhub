
package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.coworkhub.business.service.BookingService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.presentation.dto.BookingMapper;
import com.coworkhub.presentation.dto.BookingResponse;



@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<BookingResponse>> findAll() {

        List<BookingResponse> bookings = bookingService.findAll()
                .stream()
                .map(BookingMapper::toResponse)
                .toList();

        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<BookingResponse> findById(
            @PathVariable Long id) {

        Booking booking = bookingService.findById(id);

        return ResponseEntity.ok(
                BookingMapper.toResponse(booking)
        );
    }

@PatchMapping("/{id}/confirm")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
public BookingResponse confirm(@PathVariable Long id) {
    return BookingMapper.toResponse(bookingService.confirm(id));
}

@PatchMapping("/{id}/complete")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
public BookingResponse complete(@PathVariable Long id) {
    return BookingMapper.toResponse(bookingService.complete(id));
}

@PatchMapping("/{id}/cancel")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public BookingResponse cancel(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails) {

    return BookingMapper.toResponse(
            bookingService.cancel(id, userDetails.getUsername())
    );
}
@PostMapping("/{id}/services")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public BookingResponse addService(
        @PathVariable Long id,
        @RequestParam Long serviceId,
        @RequestParam Integer quantity) {

    return BookingMapper.toResponse(
            bookingService.addService(id, serviceId, quantity)
    );
}

@DeleteMapping("/{id}/services/{itemId}")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public BookingResponse removeService(
        @PathVariable Long id,
        @PathVariable Long itemId) {

    return BookingMapper.toResponse(
            bookingService.removeService(id, itemId)
    );
}
@GetMapping("/mis-reservas")
@PreAuthorize("hasRole('MEMBER')")
public List<BookingResponse> myBookings(
        @AuthenticationPrincipal UserDetails userDetails) {

    return bookingService.findAll().stream()
            .filter(booking ->
                    booking.getMember().getUserAccount() != null &&
                    booking.getMember().getUserAccount()
                            .getUsername()
                            .equals(userDetails.getUsername()))
            .map(BookingMapper::toResponse)
            .toList();
}

}

