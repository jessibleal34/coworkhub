
package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.BookingService;
import com.coworkhub.business.service.MemberService;
import com.coworkhub.business.service.RoomService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.BookingMapper;
import com.coworkhub.presentation.dto.BookingRequest;
import com.coworkhub.presentation.dto.BookingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(
    name = "Reservas",
    description = "Gestión de reservas, confirmaciones, cancelaciones, servicios y consultas de reservas de CoWorkHub"
)
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RoomService roomService;
    private final MemberService memberService;
public BookingController(
        BookingService bookingService,
        RoomService roomService,
        MemberService memberService) {

    this.bookingService = bookingService;
    this.roomService = roomService;
    this.memberService = memberService;
}


@Operation(
    summary = "Consultar todas las reservas",
    description = "Obtiene todas las reservas registradas. Disponible para ADMIN y RECEPTIONIST."
)

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<BookingResponse>> findAll() {

        List<BookingResponse> bookings = bookingService.findAll()
                .stream()
                .map(BookingMapper::toResponse)
                .toList();

        return ResponseEntity.ok(bookings);
    }

    @Operation(
    summary = "Consultar reserva por ID",
    description = "Busca una reserva específica mediante su identificador."
)

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<BookingResponse> findById(
            @PathVariable Long id) {

        Booking booking = bookingService.findById(id);

        return ResponseEntity.ok(
                BookingMapper.toResponse(booking)
        );
    }


    @Operation(
    summary = "Confirmar reserva",
    description = "Cambia el estado de una reserva pendiente a confirmada."
)


@PatchMapping("/{id}/confirm")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
public BookingResponse confirm(@PathVariable Long id) {
    return BookingMapper.toResponse(bookingService.confirm(id));
}

@Operation(
    summary = "Completar reserva",
    description = "Cambia el estado de una reserva confirmada a completada."
)

@PatchMapping("/{id}/complete")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
public BookingResponse complete(@PathVariable Long id) {
    return BookingMapper.toResponse(bookingService.complete(id));
}


@Operation(
    summary = "Cancelar reserva",
    description = "Cancela una reserva aplicando las reglas de anticipación y penalización correspondientes. Los miembros solo pueden cancelar sus propias reservas."
)
@PatchMapping("/{id}/cancel")
public ResponseEntity<BookingResponse> cancel(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails) {

    boolean isMember = userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER"));

    Booking booking;

    if (isMember) {
        booking = bookingService.cancel(id, userDetails.getUsername());
    } else {
        booking = bookingService.cancel(id);
    }

    return ResponseEntity.ok(BookingMapper.toResponse(booking));
}


@Operation(
    summary = "Agregar servicio a una reserva",
    description = "Agrega un servicio adicional a una reserva pendiente indicando el identificador del servicio y la cantidad."
)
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


@Operation(
    summary = "Eliminar servicio de una reserva",
    description = "Elimina un servicio adicional previamente agregado a una reserva pendiente."
)
@DeleteMapping("/{id}/services/{itemId}")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public BookingResponse removeService(
        @PathVariable Long id,
        @PathVariable Long itemId) {

    return BookingMapper.toResponse(
            bookingService.removeService(id, itemId)
    );
}


@Operation(
    summary = "Consultar mis reservas",
    description = "Obtiene todas las reservas asociadas al miembro autenticado."
)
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

@Operation(
    summary = "Crear reserva",
    description = "Registra una nueva reserva indicando sala, miembro, fecha de inicio, fecha de finalización y número de asistentes."
)
@PostMapping
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public ResponseEntity<BookingResponse> create(
        @RequestBody BookingRequest request,
        @AuthenticationPrincipal UserDetails userDetails) {

    var room = roomService.findById(request.roomId());
    var member = memberService.findById(request.memberId());

    boolean isMember = userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER"));

    if (isMember && (member.getUserAccount() == null ||
            !member.getUserAccount().getUsername()
                    .equals(userDetails.getUsername()))) {
        throw new AccessDeniedException(
                "You can only create bookings for yourself");
    }

    Booking booking = new Booking();
    booking.setRoom(room);
    booking.setMember(member);
    booking.setStartTime(request.startTime());
    booking.setEndTime(request.endTime());
    booking.setAttendees(request.attendees());
    booking.setStatus(BookingStatus.PENDING);

    Booking saved = bookingService.save(booking);

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(BookingMapper.toResponse(saved));
}
}

