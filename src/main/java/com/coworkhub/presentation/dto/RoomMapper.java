

package com.coworkhub.presentation.dto;

import java.util.stream.Collectors;

import com.coworkhub.persistence.entity.Room;

public class RoomMapper {

    private RoomMapper() {
    }

    public static RoomResponse toResponse(Room room) {

        return new RoomResponse(
                room.getId(),
                room.getName(),
                room.getType(),
                room.getCapacity(),
                room.getHourlyRate(),
                room.getActive(),
                room.getLocation().getId(),
                room.getLocation().getName(),
                room.getEquipment().stream()
                        .map(equipment -> equipment.getId())
                        .collect(Collectors.toSet()),
                room.getEquipment().stream()
                        .map(equipment -> equipment.getName())
                        .collect(Collectors.toSet())
        );
    }
}
