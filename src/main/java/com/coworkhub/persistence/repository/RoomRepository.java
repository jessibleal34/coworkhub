package com.coworkhub.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

}
