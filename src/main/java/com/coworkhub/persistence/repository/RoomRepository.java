package com.coworkhub.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
boolean existsByNameAndLocation_Id(String name, Long locationId);

boolean existsByNameAndLocation_IdAndIdNot(
        String name, Long locationId, Long id);
        boolean existsByLocation_Id(Long locationId);
        boolean existsByEquipment_Id(Long equipmentId);
}
