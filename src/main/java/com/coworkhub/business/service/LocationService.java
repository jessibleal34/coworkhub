package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.Location;

public interface LocationService {

    List<Location> findAll();

    Location findById(Long id);

    Location save(Location location);

    void delete(Long id);
}
