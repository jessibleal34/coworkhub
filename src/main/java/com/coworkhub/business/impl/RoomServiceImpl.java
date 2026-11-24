
package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.RoomService;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.RoomRepository;

@Service
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public RoomServiceImpl(
            RoomRepository roomRepository,
            BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Room not found with id: " + id
                    )
                );
    }

    @Override
    public Room save(Room room) {

        Long locationId = room.getLocation().getId();

        boolean duplicate;

        if (room.getId() == null) {
            duplicate = roomRepository.existsByNameAndLocation_Id(
                    room.getName(), locationId);
        } else {
            duplicate = roomRepository.existsByNameAndLocation_IdAndIdNot(
                    room.getName(), locationId, room.getId());
        }

        if (duplicate) {
            throw new ResourceAlreadyExistsException(
                    "A room with this name already exists in this location");
        }

        return roomRepository.save(room);
    }

    @Override
    public void delete(Long id) {

        Room room = findById(id);

        if (bookingRepository.existsByRoom_Id(id)) {
            throw new ResourceAlreadyExistsException(
                    "Cannot delete a room that has bookings");
        }

        roomRepository.delete(room);
    }
}


