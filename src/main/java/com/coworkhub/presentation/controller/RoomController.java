
package com.coworkhub.presentation.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.service.EquipmentService;
import com.coworkhub.business.service.LocationService;
import com.coworkhub.business.service.RoomService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.presentation.dto.RoomMapper;
import com.coworkhub.presentation.dto.RoomRequest;
import com.coworkhub.presentation.dto.RoomResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final LocationService locationService;
    private final EquipmentService equipmentService;

    public RoomController(
            RoomService roomService,
            LocationService locationService,
            EquipmentService equipmentService) {
        this.roomService = roomService;
        this.locationService = locationService;
        this.equipmentService = equipmentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<List<RoomResponse>> findAll() {

        List<RoomResponse> rooms = roomService.findAll()
                .stream()
                .map(RoomMapper::toResponse)
                .toList();

        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    public ResponseEntity<RoomResponse> findById(@PathVariable Long id) {

        return ResponseEntity.ok(
                RoomMapper.toResponse(roomService.findById(id))
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> create(
            @Valid @RequestBody RoomRequest request) {

        Room room = buildRoom(request);
        Room savedRoom = roomService.save(room);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RoomMapper.toResponse(savedRoom));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {

        Room existingRoom = roomService.findById(id);
        Room room = buildRoom(request);

        room.setId(existingRoom.getId());

        Room updatedRoom = roomService.save(room);

        return ResponseEntity.ok(RoomMapper.toResponse(updatedRoom));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        roomService.delete(id);

        return ResponseEntity.noContent().build();
    }

    private Room buildRoom(RoomRequest request) {

        Room room = new Room();

        room.setName(request.name());
        room.setType(request.type());
        room.setCapacity(request.capacity());
        room.setHourlyRate(request.hourlyRate());
        room.setActive(request.active() != null
                ? request.active() : true);

        Location location = locationService.findById(request.locationId());
        room.setLocation(location);

        Set<Equipment> equipment = request.equipmentIds() == null
                ? Set.of()
                : request.equipmentIds().stream()
                        .map(id -> equipmentService.findById(id))
                        .collect(Collectors.toSet());

        room.setEquipment(equipment);

        return room;
    }
}

