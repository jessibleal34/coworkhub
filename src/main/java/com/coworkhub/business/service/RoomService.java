
package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.Room;

public interface RoomService {

    List<Room> findAll();

    Room findById(Long id);

    Room save(Room room);

    void delete(Long id);
}

